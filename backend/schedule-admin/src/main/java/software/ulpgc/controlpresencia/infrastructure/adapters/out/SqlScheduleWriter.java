package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleWriter;

import java.sql.*;
import java.util.List;

public class SqlScheduleWriter implements ScheduleWriter {
    private final Connection connection;
    private final SqlDialect dialect;

    public SqlScheduleWriter(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA busy_timeout=5000");
            st.execute("PRAGMA journal_mode=WAL");
            st.execute(dialect.createTableSchedule());
        }
        this.connection.setAutoCommit(false);
    }

    @Override
    public synchronized void write(List<Schedule> schedules) {
        try (Statement st = connection.createStatement();
             PreparedStatement ps = connection.prepareStatement(dialect.addSchedule())) {
            st.execute(dialect.clearSchedule());
            for (Schedule schedule : schedules) {
                ScheduleSqlMapper.bind(ps, schedule);
                ps.executeUpdate();
            }
            connection.commit();
        } catch (SQLException e) {
            rollback();
            throw new RuntimeException(e);
        }
    }

    private void rollback() {
        try { connection.rollback(); } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public void close() throws Exception {
        connection.close();
    }

    public interface SqlDialect {
        String createTableSchedule();
        String clearSchedule();
        String addSchedule();
    }
}
