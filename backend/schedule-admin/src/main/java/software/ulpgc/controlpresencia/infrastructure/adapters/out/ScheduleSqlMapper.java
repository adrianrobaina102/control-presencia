package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import software.ulpgc.controlpresencia.architecture.model.*;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public final class ScheduleSqlMapper {
    private ScheduleSqlMapper() {}

    public static List<Schedule> readAll(ResultSet rs) throws SQLException {
        List<Schedule> schedules = new ArrayList<>();
        while (rs.next()) schedules.add(read(rs));
        return schedules;
    }

    public static Schedule read(ResultSet rs) throws SQLException {
        return Schedule.builder()
                .id(rs.getString(1)).name(rs.getString(2))
                .courtesyMinutes(rs.getInt(3)).exitMarginMinutes(rs.getInt(4))
                .intervals(parseIntervals(rs.getString(5)))
                .type(ShiftType.valueOf(rs.getString(6)))
                .days(parseDays(rs.getString(7)))
                .build();
    }

    public static void bind(PreparedStatement ps, Schedule schedule) throws SQLException {
        ps.setString(1, schedule.id());
        ps.setString(2, schedule.name());
        ps.setInt(3, schedule.courtesyMinutes());
        ps.setInt(4, schedule.exitMarginMinutes());
        ps.setString(5, formatIntervals(schedule.intervals()));
        ps.setString(6, schedule.type().name());
        ps.setString(7, formatDays(schedule.days()));
    }

    private static List<TimeInterval> parseIntervals(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        return Arrays.stream(raw.split(",")).map(p -> p.split("-"))
                .map(t -> new TimeInterval(LocalTime.parse(t[0]), LocalTime.parse(t[1]))).toList();
    }

    private static List<DayOfWeek> parseDays(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        return Arrays.stream(raw.split(",")).map(DayOfWeek::valueOf).toList();
    }

    private static String formatIntervals(List<TimeInterval> intervals) {
        return intervals == null ? "" : intervals.stream().map(i -> i.start() + "-" + i.end()).collect(Collectors.joining(","));
    }

    private static String formatDays(List<DayOfWeek> days) {
        return days == null ? "" : days.stream().map(DayOfWeek::name).collect(Collectors.joining(","));
    }
}
