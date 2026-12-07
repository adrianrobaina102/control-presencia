package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.model.Credentials;
import software.ulpgc.controlpresencia.architecture.model.EmployeeSummary;
import software.ulpgc.controlpresencia.architecture.model.User;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;
import software.ulpgc.controlpresencia.architecture.ports.PasswordHasher;
import software.ulpgc.controlpresencia.architecture.ports.UserReader;

import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class LoginOperation implements Operation<Credentials, CompletableFuture<Output<EmployeeSummary>>> {
    private final PasswordHasher passwordHasher;
    private final UserReader userReader;
    private final EmployeeReader employeeReader;

    public LoginOperation(PasswordHasher passwordHasher, UserReader userReader, EmployeeReader employeeReader) {
        this.passwordHasher = passwordHasher;
        this.userReader = userReader;
        this.employeeReader = employeeReader;
    }

    @Override
    public CompletableFuture<Output<EmployeeSummary>> execute(Credentials input) {
        if (input == null || input.id() == null || input.id().isBlank()
                || input.password() == null || input.password().isBlank()) {
            return CompletableFuture.completedFuture(Output.badRequest("Faltan credenciales"));
        }

        try {
            Optional<User> userOpt = userReader.findById(input.id());
            if (userOpt.isEmpty() || !passwordHasher.matches(input.password(), userOpt.get().passwordHash())) {
                return CompletableFuture.completedFuture(Output.unauthorized("Credenciales inválidas"));
            }

            User user = userOpt.get();
            return employeeReader.findById(user.id()).thenApply(empOpt -> {
                if (empOpt.isPresent()) {
                    EmployeeSummary emp = empOpt.get();
                    return Output.ok(new EmployeeSummary(emp.id(), emp.role()));
                }
                if ("ADMIN".equals(user.role())) {
                    return Output.ok(new EmployeeSummary(user.id(), user.role()));
                }
                return Output.unauthorized("El empleado ya no está activo");
            });
        } catch (IOException e) {
            throw new RuntimeException("Error al leer el usuario", e);
        }
    }
}
