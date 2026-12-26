package software.ulpgc.controlpresencia.architecture.model;

import java.time.DayOfWeek;
import java.util.List;

public record ScheduleInfo(String id, String name, int courtesyMinutes, int exitMarginMinutes,
                           List<TimeInterval> intervals, ShiftType type, List<DayOfWeek> days) {
    public ScheduleInfo(String id, String name, int courtesyMinutes, int exitMarginMinutes,
                        List<TimeInterval> intervals, List<DayOfWeek> days) {
        this(id, name, courtesyMinutes, exitMarginMinutes, intervals, ShiftType.CONTINUOUS, days);
    }

    public boolean appliesOn(DayOfWeek day) {
        return days != null && days.contains(day);
    }

    public int totalExpectedMinutes() {
        if (intervals == null || intervals.isEmpty()) return 0;
        if (type == ShiftType.ROTATING) {
            return intervals.getFirst().durationMinutes();
        }
        return intervals.stream()
                .mapToInt(TimeInterval::durationMinutes)
                .sum();
    }
}
