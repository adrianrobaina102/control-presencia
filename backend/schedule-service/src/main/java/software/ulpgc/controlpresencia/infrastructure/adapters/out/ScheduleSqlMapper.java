package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import software.ulpgc.controlpresencia.architecture.model.*;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class ScheduleSqlMapper {
    private ScheduleSqlMapper() {}

    public static List<Schedule> readAll(ResultSet rs) throws SQLException {
        List<Schedule> schedules = new ArrayList<>();
        while (rs.next()) schedules.add(read(rs));
        return schedules;
    }

    public static Schedule read(ResultSet rs) throws SQLException {
        return Schedule.builder()
                .id(rs.getString(1))
                .name(rs.getString(2))
                .courtesyMinutes(rs.getInt(3))
                .exitMarginMinutes(rs.getInt(4))
                .intervals(parseIntervals(rs.getString(5)))
                .type(ShiftType.valueOf(rs.getString(6)))
                .days(parseDays(rs.getString(7)))
                .build();
    }

    private static List<TimeInterval> parseIntervals(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        return Arrays.stream(raw.split(","))
                .map(part -> part.split("-"))
                .map(times -> new TimeInterval(LocalTime.parse(times[0]), LocalTime.parse(times[1])))
                .toList();
    }

    private static List<DayOfWeek> parseDays(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        return Arrays.stream(raw.split(",")).map(DayOfWeek::valueOf).toList();
    }
}
