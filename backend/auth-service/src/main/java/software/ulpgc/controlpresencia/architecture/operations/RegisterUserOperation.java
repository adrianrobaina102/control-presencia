package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.model.Credentials;
import software.ulpgc.controlpresencia.architecture.model.EmployeeSummary;
import software.ulpgc.controlpresencia.architecture.model.User;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;
import software.ulpgc.controlpresencia.architecture.ports.PasswordHasher;
import software.ulpgc.controlpresencia.architecture.ports.UserReader;
import software.ulpgc.controlpresencia.architecture.ports.UserWriter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

public class RegisterUserOperation implements Operation<Credentials, CompletableFuture<Output<EmployeeSummary>>> {
    private final EmployeeReader employeeReader;
    private final UserWriter writer;
    private final PasswordHasher hasher;
    private final UserReader userReader;

    public RegisterUserOperation(EmployeeReader employeeReader, UserWriter writer, PasswordHasher hasher, UserReader userReader) {
        this.employeeReader = employeeReader;
        this.writer = writer;
        this.hasher = hasher;
        this.userReader = userReader;
    }

    @Override
    public CompletableFuture<Output<EmployeeSummary>> execute(Credentials input) {
        if (input == null || input.id() == null || input.id().isBlank()
                || input.password() == null || input.password().isBlank()) {
            return CompletableFuture.completedFuture(Output.badRequest("Faltan credenciales"));
        }

        return employeeReader.findById(input.id()).thenApply(employeeOpt -> {
            try {
                if (userReader.findById(input.id()).isPresent()) {
                    return Output.conflict("El usuario ya existe");
                }

                if (employeeOpt.isEmpty()) {
                    return Output.notFound("No existe ningún empleado con ese ID");
                }

                EmployeeSummary employee = employeeOpt.get();
                String passwordHash = hasher.hash(input.password());

                List<User> users = new ArrayList<>(userReader.findAll());
                users.add(new User(employee.id(), passwordHash, employee.role()));
                writer.write(users);

                return Output.created(new EmployeeSummary(employee.id(), employee.role()));
            } catch (IOException e) {
                throw new CompletionException(e);
            }
        });
    }
}
