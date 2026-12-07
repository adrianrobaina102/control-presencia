package software.ulpgc.controlpresencia.infrastructure.adapters;

import software.ulpgc.controlpresencia.architecture.model.DayOfWeek;
import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.model.TimeInterval;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleWriter;

import java.sql.*;
import java.util.List;
import java.util.stream.Collectors;

public class SqlScheduleWriter implements ScheduleWriter {
    private final Connection connection;
    private final SqlScheduleWriter.SqlDialect dialect;
    private final Statement statement;
    private final PreparedStatement addSchedule;

    public SqlScheduleWriter(Connection connection, SqlScheduleWriter.SqlDialect dialect) throws SQLException {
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
                save(schedule);
            }
            connection.commit();
        } catch (SQLException e) {
            rollback();
            throw new RuntimeException(e);
        }
    }

    private void save(Schedule schedule) throws SQLException {
        addSchedule.setString(1, schedule.id());
        addSchedule.setString(2, schedule.name());
        addSchedule.setInt(3, schedule.courtesyMinutes());
        addSchedule.setInt(4, schedule.exitMarginMinutes());
        addSchedule.setString(5, formatIntervals(schedule.intervals()));
        addSchedule.setString(6, schedule.type().name());
        addSchedule.setString(7, formatDays(schedule.days()));
        addSchedule.executeUpdate();
    }

    private String formatIntervals(List<TimeInterval> intervals) {
        if (intervals == null || intervals.isEmpty()) return "";
        return intervals.stream()
                .map(i -> i.start() + "-" + i.end())
                .collect(Collectors.joining(","));
    }

    private String formatDays(List<DayOfWeek> days) {
        if (days == null || days.isEmpty()) return "";
        return days.stream()
                .map(DayOfWeek::name)
                .collect(Collectors.joining(","));
    }

    private void rollback() {
        try {
            connection.rollback();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void close() throws Exception {
        try {
            addSchedule.close();
            statement.close();
            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public interface SqlDialect {
        String createTableSchedule();
        String clearSchedule();
        String addSchedule();
    }
}
