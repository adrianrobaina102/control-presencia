package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleWriter;

import java.sql.*;
import java.util.List;

public class SqlScheduleWriter implements ScheduleWriter {
    private final Connection connection;
    private final SqlDialect dialect;
    private final Statement statement;
    private final PreparedStatement addSchedule;

    public SqlScheduleWriter(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        this.statement = connection.createStatement();
        this.statement.execute("PRAGMA busy_timeout=5000");
        this.statement.execute("PRAGMA journal_mode=WAL");
        this.statement.execute(dialect.createTableSchedule());
        this.connection.setAutoCommit(false);
        this.addSchedule = connection.prepareStatement(dialect.addSchedule());
    }

    @Override
    public void write(List<Schedule> schedules) {
        try {
            statement.execute(dialect.clearSchedule());
            for (Schedule schedule : schedules) {
                ScheduleSqlMapper.bind(addSchedule, schedule);
                addSchedule.executeUpdate();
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
        addSchedule.close();
        statement.close();
        connection.close();
    }

    public interface SqlDialect {
        String createTableSchedule();
        String clearSchedule();
        String addSchedule();
    }
}
