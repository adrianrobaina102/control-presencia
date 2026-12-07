package tests;

import org.junit.jupiter.api.Test;
import software.ulpgc.controlpresencia.architecture.model.Credentials;
import software.ulpgc.controlpresencia.architecture.model.EmployeeSummary;
import software.ulpgc.controlpresencia.architecture.model.User;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;
import software.ulpgc.controlpresencia.architecture.ports.PasswordHasher;
import software.ulpgc.controlpresencia.architecture.ports.UserReader;
import software.ulpgc.controlpresencia.architecture.ports.UserWriter;
import software.ulpgc.controlpresencia.architecture.operations.Output;
import software.ulpgc.controlpresencia.architecture.operations.RegisterUserOperation;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;

public class RegisterUserOperationTest {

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
    public void should_register_user_when_employee_exists_and_not_registered() {
        List<User> storage = new ArrayList<>();
        EmployeeReader employeeReader = id -> CompletableFuture.completedFuture(
                "emp-01".equals(id) ? Optional.of(new EmployeeSummary("emp-01", "EMPLOYEE")) : Optional.empty()
        );
        UserWriter writer = users -> {
            storage.clear();
            storage.addAll(users);
        };
        RegisterUserOperation operation = new RegisterUserOperation(employeeReader, writer, plainHasher, readerOf(storage));

        Output<EmployeeSummary> output = operation.execute(new Credentials("emp-01", "1234")).join();

        assertThat(output.isSuccess()).isTrue();
        assertThat(output.status()).isEqualTo(201);
        assertThat(output.result()).isEqualTo(new EmployeeSummary("emp-01", "EMPLOYEE"));
        assertThat(storage).containsExactly(new User("emp-01", "hash:1234", "EMPLOYEE"));
    }

    @Test
    public void should_return_bad_request_when_credentials_are_invalid() {
        RegisterUserOperation operation = new RegisterUserOperation(
                id -> CompletableFuture.completedFuture(Optional.empty()),
                users -> {},
                plainHasher,
                readerOf(List.of())
        );

        assertThat(operation.execute((Credentials) null).join().status()).isEqualTo(400);
        assertThat(operation.execute(new Credentials(" ", "1234")).join().status()).isEqualTo(400);
        assertThat(operation.execute(new Credentials("emp-01", " ")).join().status()).isEqualTo(400);
    }

    @Test
    public void should_return_conflict_when_user_already_exists() {
        User existing = new User("emp-01", "hash:1234", "EMPLOYEE");
        EmployeeReader employeeReader = id -> CompletableFuture.completedFuture(
                Optional.of(new EmployeeSummary("emp-01", "EMPLOYEE"))
        );
        RegisterUserOperation operation = new RegisterUserOperation(
                employeeReader,
                users -> {},
                plainHasher,
                readerOf(List.of(existing))
        );

        Output<EmployeeSummary> output = operation.execute(new Credentials("emp-01", "1234")).join();

        assertThat(output.isSuccess()).isFalse();
        assertThat(output.status()).isEqualTo(409);
    }

    @Test
    public void should_return_not_found_when_employee_does_not_exist() {
        EmployeeReader employeeReader = id -> CompletableFuture.completedFuture(Optional.empty());
        RegisterUserOperation operation = new RegisterUserOperation(
                employeeReader,
                users -> {},
                plainHasher,
                readerOf(List.of())
        );

        Output<EmployeeSummary> output = operation.execute(new Credentials("emp-99", "1234")).join();

        assertThat(output.isSuccess()).isFalse();
        assertThat(output.status()).isEqualTo(404);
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
