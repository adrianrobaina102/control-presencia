package software.ulpgc.controlpresencia.architecture.usecases;

import software.ulpgc.controlpresencia.architecture.model.Credentials;
import software.ulpgc.controlpresencia.architecture.model.EmployeeSummary;
import software.ulpgc.controlpresencia.architecture.model.User;
import software.ulpgc.controlpresencia.architecture.ports.PasswordHasher;
import software.ulpgc.controlpresencia.architecture.ports.UserReader;

import java.io.IOException;
import java.util.Optional;

public class LoginUseCase implements UseCase<Credentials, Output<EmployeeSummary>> {
    private final PasswordHasher  passwordHasher;
    private final UserReader  userReader;
    public LoginUseCase(PasswordHasher passwordHasher, UserReader userReader) {
        this.passwordHasher = passwordHasher;
        this.userReader = userReader;
    }

    @Override
    public Output<EmployeeSummary> execute(Credentials input) {
        if (input == null || input.id() == null || input.id().isBlank()
                || input.password() == null || input.password().isBlank()) {
            return Output.badRequest("Faltan credenciales");
        }

        try {
            Optional<User> userOpt = userReader.findById(input.id());

            if (userOpt.isEmpty()) {
                return Output.unauthorized("Credenciales inválidas");
            }

            User user = userOpt.get();

            if (!passwordHasher.matches(input.password(), user.passwordHash())) {
                return Output.unauthorized("Credenciales inválidas");
            }

            return Output.ok(new EmployeeSummary(user.id(), user.role()));

        } catch (IOException e) {
            throw new RuntimeException("Error al leer el usuario", e);
        }
    }
}
