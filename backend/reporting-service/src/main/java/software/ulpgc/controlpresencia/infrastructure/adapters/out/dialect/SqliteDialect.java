package software.ulpgc.controlpresencia.infrastructure.adapters.out.dialect;

import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlDatamartEventStore;

public class SqliteDialect implements SqlDatamartEventStore.SqlDialect {

    @Override
    public String createTable() {
        return """
                CREATE TABLE IF NOT EXISTS tracking_events (
                    ts TEXT NOT NULL,
                    employee_id TEXT NOT NULL,
                    place TEXT NOT NULL,
                    type TEXT NOT NULL,
                    event_date TEXT NOT NULL,
                    UNIQUE(ts, employee_id, place, type)
                );""";
    }

    @Override
    public String createIndex() {
        return "CREATE INDEX IF NOT EXISTS idx_tracking_emp_date ON tracking_events(employee_id, event_date);";
    }

    @Override
    public String insert() {
        return "INSERT OR IGNORE INTO tracking_events (ts, employee_id, place, type, event_date) VALUES (?, ?, ?, ?, ?)";
    }

    @Override
    public String isEmpty() {
        return "SELECT 1 FROM tracking_events LIMIT 1";
    }

    @Override
    public String selectByEmployeeAndDate() {
        return "SELECT ts, employee_id, place, type FROM tracking_events WHERE employee_id = ? AND event_date = ? ORDER BY ts ASC";
    }
}
