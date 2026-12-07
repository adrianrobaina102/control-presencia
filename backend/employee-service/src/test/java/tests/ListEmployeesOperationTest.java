package tests;

import org.junit.jupiter.api.Test;
import software.ulpgc.controlpresencia.architecture.operations.ListEmployeesOperation;
import software.ulpgc.controlpresencia.architecture.operations.Output;
import software.ulpgc.controlpresencia.architecture.model.*;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class ListEmployeesOperationTest {

    @Test
    public void should_return_all_employees() {
        Employee emp1 = createSampleEmployee("emp-01", "Adrián Robaina");
        Employee emp2 = createSampleEmployee("emp-02", "María Comercio");

        EmployeeReader mockReader = new EmployeeReader() {
            @Override
            public Optional<Employee> get(String id) {
                return Optional.empty();
            }

            @Override
            public List<Employee> getAll() {
                return List.of(emp1, emp2);
            }
        };

        ListEmployeesOperation operation = new ListEmployeesOperation(mockReader);
        Output<List<Employee>> output = operation.execute();

        assertThat(output.isSuccess()).isTrue();
        assertThat(output.status()).isEqualTo(200);
        assertThat(output.result()).hasSize(2)
                .extracting(Employee::name)
                .containsExactly("Adrián Robaina", "María Comercio");
    }

    private Employee createSampleEmployee(String id, String name) {
        return Employee.builder()
                .id(id)
                .name(name)
                .contact(new Contact("email@empresa.com", "+34 600 000 000"))
                .role(Role.EMPLOYEE)
                .contract(Contract.builder()
                        .id("CTR-001")
                        .scheduleId("SCH-OFFICE")
                        .startDate(LocalDate.of(2026, 1, 1))
                        .status(ContractStatus.ACTIVE)
                        .build())
                .build();
    }
}
