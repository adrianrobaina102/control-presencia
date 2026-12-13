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
        checkEarlyExit(sorted, schedule, incidents);
        checkLateArrival(sorted, schedule, incidents);
        if (actualMinutes > expectedMinutes) {
            int overtime = actualMinutes - expectedMinutes;
            incidents.add(new Incident("Worked " + overtime + " minutes overtime", overtime, IncidentType.OVERTIME));
        }
        return incidents;
    }

    private static void checkLateArrival(List<TrackingInfo> sorted, ScheduleInfo schedule, List<Incident> incidents) {
        LocalTime expectedStart = schedule.intervals().getFirst().start();
        LocalTime deadline = expectedStart.plusMinutes(schedule.courtesyMinutes());
        sorted.stream().filter(p -> p.type() == TrackingType.In).findFirst().ifPresent(p -> {
            LocalTime actualIn = LocalTime.ofInstant(p.ts(), ZoneId.systemDefault());
            if (actualIn.isAfter(deadline)) {
                int delay = (int) Duration.between(expectedStart, actualIn).toMinutes();
                incidents.add(new Incident("Arrived " + delay + " minutes late", delay, IncidentType.LATE_ARRIVAL));
            }
        });
    }

    private static void checkEarlyExit(List<TrackingInfo> sorted, ScheduleInfo schedule, List<Incident> incidents) {
        LocalTime expectedEnd = schedule.intervals().getLast().end();
        LocalTime earliestExit = expectedEnd.minusMinutes(schedule.exitMarginMinutes());
        sorted.stream().filter(p -> p.type() == TrackingType.Out).reduce((_, second) -> second).ifPresent(p -> {
            LocalTime actualOut = LocalTime.ofInstant(p.ts(), ZoneId.systemDefault());
            if (actualOut.isBefore(earliestExit)) {
                int early = (int) Duration.between(actualOut, expectedEnd).toMinutes();
                incidents.add(new Incident("Left " + early + " minutes early", early, IncidentType.EARLY_EXIT));
            }
        });
    }
}
