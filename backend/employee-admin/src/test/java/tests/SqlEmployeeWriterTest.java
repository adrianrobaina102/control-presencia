package tests;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.controlpresencia.architecture.model.*;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlEmployeeReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlEmployeeWriter;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.dialect.SqliteDialect;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class SqlEmployeeWriterTest {

    @TempDir
    Path tempDir;

    @Test
    public void should_write_employees_to_database() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + tempDir.resolve("employees.db").toAbsolutePath())) {
            SqliteDialect dialect = new SqliteDialect();
            try (SqlEmployeeWriter writer = new SqlEmployeeWriter(connection, dialect);
                 SqlEmployeeReader reader = new SqlEmployeeReader(connection, dialect)) {

                Employee employee = sampleEmployee("emp-01", "Adrián Robaina", "CTR-01");
                writer.write(List.of(employee));

                List<Employee> result = reader.getAll();
                assertThat(result).containsExactly(employee);
            }
        }
    }

    @Test
    public void should_replace_existing_employees_on_subsequent_write() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + tempDir.resolve("employees.db").toAbsolutePath())) {
            SqliteDialect dialect = new SqliteDialect();
            try (SqlEmployeeWriter writer = new SqlEmployeeWriter(connection, dialect);
                 SqlEmployeeReader reader = new SqlEmployeeReader(connection, dialect)) {

                Employee first = sampleEmployee("emp-01", "Adrián Robaina", "CTR-01");
                Employee second = sampleEmployee("emp-02", "María Comercio", "CTR-02");
                writer.write(List.of(first, second));

                Employee updated = sampleEmployee("emp-01", "Adrián Actualizado", "CTR-01");
                writer.write(List.of(updated));

                List<Employee> result = reader.getAll();
                assertThat(result).containsExactly(updated);
            }
        }
    }

    private Employee sampleEmployee(String id, String name, String contractId) {
        return Employee.builder()
                .id(id)
                .name(name)
                .contact(new Contact("adrian@empresa.com", "+34 600 111 222"))
                .role(Role.EMPLOYEE)
                .contract(Contract.builder()
                        .id(contractId)
                        .scheduleId("SCH-OFFICE")
                        .startDate(LocalDate.of(2026, 1, 1))
                        .status(ContractStatus.ACTIVE)
                        .build())
                .build();
    }
}
