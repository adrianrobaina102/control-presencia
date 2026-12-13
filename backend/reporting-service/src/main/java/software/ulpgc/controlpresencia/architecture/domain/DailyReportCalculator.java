package software.ulpgc.controlpresencia.architecture.domain;

import software.ulpgc.controlpresencia.architecture.model.*;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class DailyReportCalculator {

    public static DailyReport calculate(String employeeId, LocalDate date, ScheduleInfo schedule, List<TrackingInfo> events) {
        int expectedMinutes = schedule.appliesOn(date.getDayOfWeek()) ? schedule.totalExpectedMinutes() : 0;
        int actualMinutes = actualMinutes(events);
        List<Incident> incidents = IncidentDetector.detect(expectedMinutes, actualMinutes, schedule, events);
        return DailyReport.builder()
                .employeeId(employeeId)
                .date(date)
                .expectedMinutes(expectedMinutes)
                .actualMinutes(actualMinutes)
                .balanceMinutes(actualMinutes - expectedMinutes)
                .incidents(incidents)
                .build();
    }

    private static int actualMinutes(List<TrackingInfo> events) {
        if (events == null || events.isEmpty()) return 0;
        int total = 0;
        Instant lastIn = null;
        for (TrackingInfo event : events.stream().sorted(Comparator.comparing(TrackingInfo::ts)).toList()) {
            if (event.type() == TrackingType.In && lastIn == null) {
                lastIn = event.ts();
            } else if (event.type() == TrackingType.Out && lastIn != null) {
                total += (int) Duration.between(lastIn, event.ts()).toMinutes();
                lastIn = null;
            }
        }
        return total;
    }
}
