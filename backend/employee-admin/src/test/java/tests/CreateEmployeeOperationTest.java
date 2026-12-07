package tests;

import org.junit.jupiter.api.Test;
import software.ulpgc.controlpresencia.architecture.model.*;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeWriter;
import software.ulpgc.controlpresencia.architecture.operations.CreateEmployeeOperation;
import software.ulpgc.controlpresencia.architecture.operations.Output;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class CreateEmployeeOperationTest {

    @Test
    public void should_create_employee_when_valid_and_not_exists() {
        List<Employee> storage = new ArrayList<>();
        EmployeeReader reader = readerFrom(storage);
        EmployeeWriter writer = employees -> {
            storage.clear();
            storage.addAll(employees);
        };
        CreateEmployeeOperation operation = new CreateEmployeeOperation(writer, reader);

        Employee employee = createSampleEmployee("emp-01", "Adrián Robaina");
        Output<Employee> output = operation.execute(employee);

        assertThat(output.isSuccess()).isTrue();
        assertThat(output.status()).isEqualTo(201);
        assertThat(output.result()).isEqualTo(employee);
        assertThat(storage).containsExactly(employee);
    }

    @Test
    public void should_return_bad_request_when_employee_data_is_invalid() {
        CreateEmployeeOperation operation = new CreateEmployeeOperation(employees -> {}, readerFrom(List.of()));

        Output<Employee> nullOutput = operation.execute(null);
        Output<Employee> blankIdOutput = operation.execute(createSampleEmployee(" ", "Adrián"));

        assertThat(nullOutput.isSuccess()).isFalse();
        assertThat(nullOutput.status()).isEqualTo(400);
        assertThat(blankIdOutput.isSuccess()).isFalse();
        assertThat(blankIdOutput.status()).isEqualTo(400);
    }

    @Test
    public void should_return_conflict_when_employee_already_exists() {
        Employee existing = createSampleEmployee("emp-01", "Adrián Robaina");
        CreateEmployeeOperation operation = new CreateEmployeeOperation(employees -> {}, readerFrom(List.of(existing)));

        Output<Employee> output = operation.execute(existing);

        assertThat(output.isSuccess()).isFalse();
        assertThat(output.status()).isEqualTo(409);
        assertThat(output.error()).isEqualTo("Employee already exists");
    }

    private EmployeeReader readerFrom(List<Employee> list) {
        return new EmployeeReader() {
            @Override
            public Optional<Employee> get(String id) {
                return list.stream().filter(e -> e.id().equals(id)).findFirst();
            }

            @Override
            public List<Employee> getAll() {
                return list;
            }
        };
    }

    private Employee createSampleEmployee(String id, String name) {
        return Employee.builder()
                .id(id)
                .name(name)
                .contact(new Contact("adrian@empresa.com", "+34 600 111 222"))
                .role(Role.EMPLOYEE)
                .contract(Contract.builder()
                        .id("CTR-001")
                        .scheduleId("SCH-OFFICE-CONTINUOUS")
                        .startDate(LocalDate.of(2026, 1, 1))
                        .status(ContractStatus.ACTIVE)
                        .build())
                .build();
    }
}
