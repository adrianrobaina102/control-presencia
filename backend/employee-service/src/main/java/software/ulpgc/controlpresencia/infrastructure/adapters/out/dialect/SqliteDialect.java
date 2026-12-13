package software.ulpgc.controlpresencia.infrastructure.adapters.out.dialect;

import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlEmployeeReader;

public class SqliteDialect implements SqlEmployeeReader.SqlDialect {

    private static final String BASE_QUERY = """
            SELECT e.id, e.name, e.email, e.phone, e.role,
                   c.id, c.schedule_id, c.start_date, c.end_date, c.status
            FROM employees e
            JOIN contracts c ON e.contract_id = c.id
            """;

    private static final String GET_BY_ID = BASE_QUERY + " WHERE e.id = ?";

    @Override
    public String getById() {
        return GET_BY_ID;
    }

    @Override
    public String getAll() {
        return BASE_QUERY;
    }
}
