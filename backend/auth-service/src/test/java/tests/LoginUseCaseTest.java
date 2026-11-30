package tests;

import org.junit.jupiter.api.Test;
import software.ulpgc.controlpresencia.architecture.model.Credentials;
import software.ulpgc.controlpresencia.architecture.model.EmployeeSummary;
import software.ulpgc.controlpresencia.architecture.model.User;
import software.ulpgc.controlpresencia.architecture.ports.PasswordHasher;
import software.ulpgc.controlpresencia.architecture.ports.UserReader;
import software.ulpgc.controlpresencia.architecture.usecases.LoginUseCase;
import software.ulpgc.controlpresencia.architecture.usecases.Output;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class LoginUseCaseTest {

    private final PasswordHasher plainHasher = new PasswordHasher() {
        @Override
        public String hash(String rawPassword) {
            return "hash:" + rawPassword;
        }

        @Override
        public boolean matches(String rawPassword, String hashedPassword) {
            return ("hash:" + rawPassword).equals(hashedPassword);
        }
    };

    @Test
    public void should_login_when_credentials_are_valid() {
        User user = new User("emp-01", "hash:1234", "EMPLOYEE");
        LoginUseCase useCase = new LoginUseCase(plainHasher, readerOf(List.of(user)));

        Output<EmployeeSummary> output = useCase.execute(new Credentials("emp-01", "1234"));

        assertThat(output.isSuccess()).isTrue();
        assertThat(output.status()).isEqualTo(200);
        assertThat(output.result()).isEqualTo(new EmployeeSummary("emp-01", "EMPLOYEE"));
    }

    @Test
    public void should_return_bad_request_when_credentials_are_missing_or_blank() {
        LoginUseCase useCase = new LoginUseCase(plainHasher, readerOf(List.of()));

        assertThat(useCase.execute((Credentials) null).status()).isEqualTo(400);
        assertThat(useCase.execute(new Credentials(" ", "1234")).status()).isEqualTo(400);
        assertThat(useCase.execute(new Credentials("emp-01", " ")).status()).isEqualTo(400);
    }

    @Test
    public void should_return_unauthorized_when_user_not_found_or_wrong_password() {
        User user = new User("emp-01", "hash:1234", "EMPLOYEE");
        LoginUseCase useCase = new LoginUseCase(plainHasher, readerOf(List.of(user)));

        Output<EmployeeSummary> unknownUser = useCase.execute(new Credentials("emp-99", "1234"));
        Output<EmployeeSummary> wrongPassword = useCase.execute(new Credentials("emp-01", "wrong"));

        assertThat(unknownUser.status()).isEqualTo(401);
        assertThat(wrongPassword.status()).isEqualTo(401);
    }

    private UserReader readerOf(List<User> users) {
        return new UserReader() {
            @Override
            public Optional<User> findById(String id) {
                return users.stream().filter(u -> u.id().equals(id)).findFirst();
            }

            @Override
            public List<User> findAll() {
                return users;
            }
        };
    }
}
