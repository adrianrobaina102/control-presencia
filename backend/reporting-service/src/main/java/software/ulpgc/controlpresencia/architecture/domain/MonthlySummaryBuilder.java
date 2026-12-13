package software.ulpgc.controlpresencia.architecture.domain;

import software.ulpgc.controlpresencia.architecture.model.DailyReport;
import software.ulpgc.controlpresencia.architecture.model.Incident;
import software.ulpgc.controlpresencia.architecture.model.IncidentType;
import software.ulpgc.controlpresencia.architecture.model.MonthlyReport;

import java.time.YearMonth;
import java.util.List;

public final class MonthlySummaryBuilder {
    private MonthlySummaryBuilder() {}

    public static MonthlyReport build(String employeeId, YearMonth month, List<DailyReport> reports) {
        return MonthlyReport.builder()
                .employeeId(employeeId)
                .yearMonth(month.toString())
                .totalExpectedHours(reports.stream().mapToInt(DailyReport::expectedMinutes).sum() / 60.0)
                .totalActualHours(reports.stream().mapToInt(DailyReport::actualMinutes).sum() / 60.0)
                .totalDelayMinutes(sumDelayMinutes(reports))
                .daysAbsent(countAbsentDays(reports))
                .reportList(reports)
                .build();
    }

    private static int sumDelayMinutes(List<DailyReport> reports) {
        return reports.stream()
                .flatMap(r -> r.incidents().stream())
                .filter(i -> i.type() == IncidentType.LATE_ARRIVAL)
                .mapToInt(Incident::minutes)
                .sum();
    }

    private static int countAbsentDays(List<DailyReport> reports) {
        return (int) reports.stream()
                .filter(r -> r.incidents().stream().anyMatch(i -> i.type() == IncidentType.UNJUSTIFIED_ABSENCE))
                .count();
    }
}
