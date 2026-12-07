package tests;

import org.junit.jupiter.api.Test;
import software.ulpgc.controlpresencia.architecture.model.Credentials;
import software.ulpgc.controlpresencia.architecture.model.EmployeeSummary;
import software.ulpgc.controlpresencia.architecture.model.User;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;
import software.ulpgc.controlpresencia.architecture.ports.PasswordHasher;
import software.ulpgc.controlpresencia.architecture.ports.UserReader;
import software.ulpgc.controlpresencia.architecture.operations.LoginOperation;
import software.ulpgc.controlpresencia.architecture.operations.Output;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;

public class LoginOperationTest {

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
    public void should_login_with_live_role_from_employee_service() {
        User user = new User("emp-01", "hash:1234", "EMPLOYEE");
        EmployeeReader employeeReader = id -> CompletableFuture.completedFuture(
                Optional.of(new EmployeeSummary("emp-01", "ADMIN"))
        );
        LoginOperation operation = new LoginOperation(plainHasher, readerOf(List.of(user)), employeeReader);

        Output<EmployeeSummary> output = operation.execute(new Credentials("emp-01", "1234")).join();

        assertThat(output.isSuccess()).isTrue();
        assertThat(output.status()).isEqualTo(200);
        assertThat(output.result()).isEqualTo(new EmployeeSummary("emp-01", "ADMIN"));
    }

    @Test
    public void should_return_bad_request_when_credentials_are_missing_or_blank() {
        EmployeeReader emptyEmp = id -> CompletableFuture.completedFuture(Optional.empty());
        LoginOperation operation = new LoginOperation(plainHasher, readerOf(List.of()), emptyEmp);

        assertThat(operation.execute((Credentials) null).join().status()).isEqualTo(400);
        assertThat(operation.execute(new Credentials(" ", "1234")).join().status()).isEqualTo(400);
        assertThat(operation.execute(new Credentials("emp-01", " ")).join().status()).isEqualTo(400);
    }

    @Test
    public void should_return_unauthorized_when_user_not_found_or_wrong_password_or_inactive() {
        User user = new User("emp-01", "hash:1234", "EMPLOYEE");
        EmployeeReader emptyEmp = id -> CompletableFuture.completedFuture(Optional.empty());
        LoginOperation operation = new LoginOperation(plainHasher, readerOf(List.of(user)), emptyEmp);

        assertThat(operation.execute(new Credentials("emp-99", "1234")).join().status()).isEqualTo(401);
        assertThat(operation.execute(new Credentials("emp-01", "wrong")).join().status()).isEqualTo(401);
        assertThat(operation.execute(new Credentials("emp-01", "1234")).join().status()).isEqualTo(401);
    }

    @Test
    public void should_allow_bootstrap_admin_even_if_not_in_employee_service() {
        User admin = new User("admin", "hash:admin", "ADMIN");
        EmployeeReader emptyEmp = id -> CompletableFuture.completedFuture(Optional.empty());
        LoginOperation operation = new LoginOperation(plainHasher, readerOf(List.of(admin)), emptyEmp);

        Output<EmployeeSummary> output = operation.execute(new Credentials("admin", "admin")).join();

        assertThat(output.isSuccess()).isTrue();
        assertThat(output.result()).isEqualTo(new EmployeeSummary("admin", "ADMIN"));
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
