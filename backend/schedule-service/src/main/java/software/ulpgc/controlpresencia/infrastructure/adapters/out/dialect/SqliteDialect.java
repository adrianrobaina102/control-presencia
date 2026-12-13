package software.ulpgc.controlpresencia.infrastructure.adapters.out.dialect;

import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlScheduleReader;

public class SqliteDialect implements SqlScheduleReader.SqlDialect {

    private static final String BASE_QUERY = """
            SELECT id, name, courtesy_minutes, exit_margin_minutes, intervals, type, days
            FROM schedules
            """;

    private static final String GET_BY_ID = BASE_QUERY + " WHERE id = ?";

    @Override
    public String getById() {
        return GET_BY_ID;
    }

    @Override
    public String getAll() {
        return BASE_QUERY;
    }

}
