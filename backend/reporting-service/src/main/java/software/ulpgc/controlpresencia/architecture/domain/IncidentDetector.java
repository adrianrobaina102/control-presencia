package software.ulpgc.controlpresencia.architecture.domain;

import software.ulpgc.controlpresencia.architecture.model.*;

import java.time.Duration;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class IncidentDetector {
    private IncidentDetector() {}

    public static List<Incident> detect(int expectedMinutes, int actualMinutes, ScheduleInfo schedule, List<TrackingInfo> events) {
        if (expectedMinutes == 0) return List.of();
        if (events == null || events.isEmpty()) {
            return List.of(new Incident("Unjustified absence", expectedMinutes, IncidentType.UNJUSTIFIED_ABSENCE));
        }
        List<TrackingInfo> sorted = events.stream().sorted(Comparator.comparing(TrackingInfo::ts)).toList();
        List<Incident> incidents = new ArrayList<>();
        List<TimeInterval> targetIntervals = resolveTargetIntervals(sorted, schedule);
        checkIntervals(sorted, targetIntervals, schedule, incidents);
        if (actualMinutes > expectedMinutes) {
            int overtime = actualMinutes - expectedMinutes;
            incidents.add(new Incident("Worked " + overtime + " minutes overtime", overtime, IncidentType.OVERTIME));
        }
        return incidents;
    }

    private static List<TimeInterval> resolveTargetIntervals(List<TrackingInfo> sorted, ScheduleInfo schedule) {
        List<TimeInterval> intervals = schedule.intervals();
        if (intervals == null || intervals.isEmpty()) return List.of();
        if (schedule.type() != ShiftType.ROTATING || intervals.size() == 1) return intervals;
        LocalTime firstIn = sorted.stream()
                .filter(p -> p.type() == TrackingType.In)
                .findFirst()
                .map(p -> LocalTime.ofInstant(p.ts(), ZoneId.systemDefault()))
                .orElse(intervals.getFirst().start());
        TimeInterval matched = intervals.stream()
                .min(Comparator.comparingLong(iv -> Math.abs(Duration.between(iv.start(), firstIn).toMinutes())))
                .orElse(intervals.getFirst());
        return List.of(matched);
    }

    private static void checkIntervals(List<TrackingInfo> sorted, List<TimeInterval> intervals,
                                       ScheduleInfo schedule, List<Incident> incidents) {
        if (intervals.isEmpty()) return;
        List<LocalTime> ins = sorted.stream()
                .filter(p -> p.type() == TrackingType.In)
                .map(p -> LocalTime.ofInstant(p.ts(), ZoneId.systemDefault()))
                .toList();
        List<LocalTime> outs = sorted.stream()
                .filter(p -> p.type() == TrackingType.Out)
                .map(p -> LocalTime.ofInstant(p.ts(), ZoneId.systemDefault()))
                .toList();
        for (int i = 0; i < intervals.size(); i++) {
            TimeInterval interval = intervals.get(i);
            if (i < outs.size()) checkEarlyExit(outs.get(i), interval.end(), schedule.exitMarginMinutes(), incidents);
            if (i < ins.size()) checkLateArrival(ins.get(i), interval.start(), schedule.courtesyMinutes(), incidents);
        }
    }

    private static void checkLateArrival(LocalTime actualIn, LocalTime expectedStart, int courtesy, List<Incident> incidents) {
        LocalTime deadline = expectedStart.plusMinutes(courtesy);
        if (actualIn.isAfter(deadline)) {
            int delay = (int) Duration.between(expectedStart, actualIn).toMinutes();
            incidents.add(new Incident("Arrived " + delay + " minutes late", delay, IncidentType.LATE_ARRIVAL));
        }
    }

    private static void checkEarlyExit(LocalTime actualOut, LocalTime expectedEnd, int exitMargin, List<Incident> incidents) {
        LocalTime earliestExit = expectedEnd.minusMinutes(exitMargin);
        if (actualOut.isBefore(earliestExit)) {
            int early = (int) Duration.between(actualOut, expectedEnd).toMinutes();
            incidents.add(new Incident("Left " + early + " minutes early", early, IncidentType.EARLY_EXIT));
        }
    }
}
