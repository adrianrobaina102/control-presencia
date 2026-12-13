package software.ulpgc.controlpresencia.infrastructure.adapters.out.dialect;

import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlScheduleReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlScheduleWriter;

public class SqliteDialect implements SqlScheduleReader.SqlDialect, SqlScheduleWriter.SqlDialect {

    private static final String BASE_QUERY = """
            SELECT id, name, courtesy_minutes, exit_margin_minutes, intervals, type, days
            FROM schedules
            """;

    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS schedules (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                courtesy_minutes INTEGER NOT NULL,
                exit_margin_minutes INTEGER NOT NULL,
                intervals TEXT NOT NULL,
                type TEXT NOT NULL,
                days TEXT NOT NULL
            )
            """;

    private static final String CLEAR_TABLE = "DELETE FROM schedules";

    private static final String INSERT_SCHEDULE = """
            INSERT INTO schedules (id, name, courtesy_minutes, exit_margin_minutes, intervals, type, days)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

    @Override
    public String getById() {
        return BASE_QUERY + " WHERE id = ?";
    }

    @Override
    public String getAll() {
        return BASE_QUERY;
    }

    @Override
    public String createTableSchedule() {
        return CREATE_TABLE;
    }

    @Override
    public String clearSchedule() {
        return CLEAR_TABLE;
    }

    @Override
    public String addSchedule() {
        return INSERT_SCHEDULE;
    }
}
