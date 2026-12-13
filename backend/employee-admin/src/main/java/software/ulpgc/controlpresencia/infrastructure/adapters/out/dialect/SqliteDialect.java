package software.ulpgc.controlpresencia.infrastructure.adapters.out.dialect;

import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlEmployeeReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlEmployeeWriter;

public class SqliteDialect implements SqlEmployeeReader.SqlDialect, SqlEmployeeWriter.SqlDialect {

    private static final String BASE_QUERY = """
            SELECT e.id, e.name, e.email, e.phone, e.role,
                   c.id, c.schedule_id, c.start_date, c.end_date, c.status
            FROM employees e
            JOIN contracts c ON e.contract_id = c.id
            """;

    private static final String CREATE_TABLES = """
            CREATE TABLE IF NOT EXISTS contracts (
                id TEXT PRIMARY KEY,
                schedule_id TEXT NOT NULL,
                start_date TEXT NOT NULL,
                end_date TEXT,
                status TEXT NOT NULL
            );
            CREATE TABLE IF NOT EXISTS employees (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                email TEXT NOT NULL,
                phone TEXT NOT NULL,
                role TEXT NOT NULL,
                contract_id TEXT NOT NULL,
                FOREIGN KEY (contract_id) REFERENCES contracts(id)
            );
            """;

    private static final String CLEAR_TABLES = """
            DELETE FROM employees;
            DELETE FROM contracts;
            """;

    private static final String INSERT_CONTRACT = """
            INSERT INTO contracts (id, schedule_id, start_date, end_date, status)
            VALUES (?, ?, ?, ?, ?)
            """;

    private static final String INSERT_EMPLOYEE = """
            INSERT INTO employees (id, name, email, phone, role, contract_id)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

    @Override
    public String getById() {
        return BASE_QUERY + " WHERE e.id = ?";
    }

    @Override
    public String getAll() {
        return BASE_QUERY;
    }

    @Override
    public String createTableEmployee() {
        return CREATE_TABLES;
    }

    @Override
    public String clearEmployees() {
        return CLEAR_TABLES;
    }

    @Override
    public String addEmployee() {
        return INSERT_EMPLOYEE;
    }

    @Override
    public String addContract() {
        return INSERT_CONTRACT;
    }
}
