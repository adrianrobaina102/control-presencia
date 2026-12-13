package tests;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.controlpresencia.architecture.model.ContractStatus;
import software.ulpgc.controlpresencia.architecture.model.Employee;
import software.ulpgc.controlpresencia.architecture.model.Role;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlEmployeeReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.dialect.SqliteDialect;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class SqlEmployeeReaderTest {

    @TempDir
    Path tempDir;

    @Test
    public void should_read_employees_from_database() throws Exception {
        try (Connection connection = openDatabaseWithSchema()) {
            insertEmployee(connection, "emp-01", "Adrián Robaina", "adrian@empresa.com", "+34 600 111 222",
                    "EMPLOYEE", "CTR-01", "SCH-OFFICE", "2026-01-01", null, "ACTIVE");

            try (SqlEmployeeReader reader = new SqlEmployeeReader(connection, new SqliteDialect())) {
                List<Employee> employees = reader.getAll();

                assertThat(employees).hasSize(1);
                Employee employee = employees.get(0);
                assertThat(employee.id()).isEqualTo("emp-01");
                assertThat(employee.name()).isEqualTo("Adrián Robaina");
                assertThat(employee.role()).isEqualTo(Role.EMPLOYEE);
                assertThat(employee.contract().id()).isEqualTo("CTR-01");
                assertThat(employee.contract().startDate()).isEqualTo(LocalDate.of(2026, 1, 1));
                assertThat(employee.contract().status()).isEqualTo(ContractStatus.ACTIVE);
            }
        }
    }

    @Test
    public void should_find_employee_by_id() throws Exception {
        try (Connection connection = openDatabaseWithSchema()) {
            insertEmployee(connection, "emp-01", "Adrián Robaina", "adrian@empresa.com", "+34 600 111 222",
                    "EMPLOYEE", "CTR-01", "SCH-OFFICE", "2026-01-01", null, "ACTIVE");
            insertEmployee(connection, "emp-02", "María Comercio", "maria@empresa.com", "+34 600 333 444",
                    "MANAGER", "CTR-02", "SCH-STORE", "2026-02-01", null, "ACTIVE");

            try (SqlEmployeeReader reader = new SqlEmployeeReader(connection, new SqliteDialect())) {
                Optional<Employee> employee = reader.get("emp-02");
                assertThat(employee).isPresent();
                assertThat(employee.get().name()).isEqualTo("María Comercio");
                assertThat(employee.get().role()).isEqualTo(Role.MANAGER);

                Optional<Employee> missing = reader.get("emp-99");
                assertThat(missing).isEmpty();
            }
        }
    }

    private Connection openDatabaseWithSchema() throws Exception {
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + tempDir.resolve("employees.db").toAbsolutePath());
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS contracts (
                        id TEXT PRIMARY KEY,
                        schedule_id TEXT NOT NULL,
                        start_date TEXT NOT NULL,
                        end_date TEXT,
                        status TEXT NOT NULL
                    )
                    """);
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS employees (
                        id TEXT PRIMARY KEY,
                        name TEXT NOT NULL,
                        email TEXT NOT NULL,
                        phone TEXT NOT NULL,
                        role TEXT NOT NULL,
                        contract_id TEXT NOT NULL,
                        FOREIGN KEY (contract_id) REFERENCES contracts(id)
                    )
                    """);
        }
        return connection;
    }

    private void insertEmployee(Connection connection, String id, String name, String email, String phone,
                                String role, String contractId, String scheduleId, String startDate,
                                String endDate, String status) throws Exception {
        try (Statement stmt = connection.createStatement()) {
            String endDateSql = endDate == null ? "NULL" : "'" + endDate + "'";
            stmt.execute(String.format(
                    "INSERT INTO contracts (id, schedule_id, start_date, end_date, status) VALUES ('%s', '%s', '%s', %s, '%s')",
                    contractId, scheduleId, startDate, endDateSql, status));
            stmt.execute(String.format(
                    "INSERT INTO employees (id, name, email, phone, role, contract_id) VALUES ('%s', '%s', '%s', '%s', '%s', '%s')",
                    id, name, email, phone, role, contractId));
        }
    }
}
