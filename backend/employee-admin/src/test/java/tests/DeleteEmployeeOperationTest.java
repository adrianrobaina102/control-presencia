package tests;

import org.junit.jupiter.api.Test;
import software.ulpgc.controlpresencia.architecture.model.*;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeWriter;
import software.ulpgc.controlpresencia.architecture.operations.DeleteEmployeeOperation;
import software.ulpgc.controlpresencia.architecture.operations.Output;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class DeleteEmployeeOperationTest {

    @Test
    public void should_delete_employee_when_exists() {
        Employee emp1 = createSampleEmployee("emp-01", "Adrián");
        Employee emp2 = createSampleEmployee("emp-02", "María");
        List<Employee> storage = new ArrayList<>(List.of(emp1, emp2));
        EmployeeWriter writer = employees -> {
            storage.clear();
            storage.addAll(employees);
        };
        DeleteEmployeeOperation operation = new DeleteEmployeeOperation(writer, readerFrom(storage));

        Output<Employee> output = operation.execute("emp-01");

        assertThat(output.isSuccess()).isTrue();
        assertThat(output.status()).isEqualTo(200);
        assertThat(output.result()).isEqualTo(emp1);
        assertThat(storage).containsExactly(emp2);
    }

    @Test
    public void should_return_bad_request_when_id_is_blank() {
        DeleteEmployeeOperation operation = new DeleteEmployeeOperation(employees -> {}, readerFrom(List.of()));

        Output<Employee> output = operation.execute(" ");

        assertThat(output.isSuccess()).isFalse();
        assertThat(output.status()).isEqualTo(400);
    }

    @Test
    public void should_return_not_found_when_employee_does_not_exist() {
        DeleteEmployeeOperation operation = new DeleteEmployeeOperation(employees -> {}, readerFrom(List.of()));

        Output<Employee> output = operation.execute("emp-99");

        assertThat(output.isSuccess()).isFalse();
        assertThat(output.status()).isEqualTo(404);
        assertThat(output.error()).isEqualTo("Employee not found");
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
