package software.ulpgc.controlpresencia.infrastructure.adapters;

import software.ulpgc.controlpresencia.architecture.model.DayOfWeek;
import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.model.ShiftType;
import software.ulpgc.controlpresencia.architecture.model.TimeInterval;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleReader;

import java.sql.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class SqlScheduleReader implements ScheduleReader {
    private final Connection connection;
    private final SqlDialect dialect;
    private final Statement statement;
    private final PreparedStatement loadByIdStatement;

    public SqlScheduleReader(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        this.statement = connection.createStatement();
        this.statement.execute("PRAGMA busy_timeout=5000");
        this.loadByIdStatement = connection.prepareStatement(dialect.getById());
    }

    @Override
    public Optional<Schedule> get(String id) {
        try {
            loadByIdStatement.setString(1, id);
            try (ResultSet rs = loadByIdStatement.executeQuery()) {
                return rs.next() ? Optional.of(readSchedule(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Schedule> getAll() {
       try (ResultSet resultSet = statement.executeQuery(dialect.getAll())) {
           return load(resultSet);
       } catch (SQLException e) {
           throw new RuntimeException(e);
       }
    }

    private List<Schedule> load(ResultSet resultSet) throws SQLException {
        List<Schedule> schedules = new ArrayList<>();
        while (resultSet.next())
        {
            schedules.add(readSchedule(resultSet));
        }
        return schedules;
    }

    private Schedule readSchedule(ResultSet resultSet) throws SQLException {
        return Schedule.builder()
                .id(resultSet.getString(1))
                .name(resultSet.getString(2))
                .courtesyMinutes(resultSet.getInt(3))
                .exitMarginMinutes(resultSet.getInt(4))
                .intervals(parseIntervals(resultSet.getString(5)))
                .type(ShiftType.valueOf(resultSet.getString(6)))
                .days(parseDays(resultSet.getString(7)))
                .build();
    }

    private List<TimeInterval> parseIntervals(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        return Arrays.stream(raw.split(","))
                .map(part -> part.split("-"))
                .map(times -> new TimeInterval(LocalTime.parse(times[0]), LocalTime.parse(times[1])))
                .toList();
    }

    private List<DayOfWeek> parseDays(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        return Arrays.stream(raw.split(","))
                .map(DayOfWeek::valueOf)
                .toList();
    }

    @Override
    public void close() throws Exception {
        try {
            loadByIdStatement.close();
            statement.close();
            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public interface SqlDialect {
        String getById();
        String getAll();
    }
}
