package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.domain.DailyReportCalculator;
import software.ulpgc.controlpresencia.architecture.model.*;
import software.ulpgc.controlpresencia.architecture.ports.out.EmployeeReader;
import software.ulpgc.controlpresencia.architecture.ports.out.EventReader;
import software.ulpgc.controlpresencia.architecture.ports.out.ScheduleReader;

import java.time.YearMonth;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;

public class GenerateMonthlyReportOperation implements Operation<GenerateMonthlyReportOperation.Param, CompletableFuture<Output<MonthlyReport>>> {
    private final EmployeeReader employeeReader;
    private final EventReader eventReader;
    private final ScheduleReader scheduleReader;

    public GenerateMonthlyReportOperation(EmployeeReader employeeReader, EventReader eventReader, ScheduleReader scheduleReader) {
        this.employeeReader = employeeReader;
        this.eventReader = eventReader;
        this.scheduleReader = scheduleReader;
    }

    public record Param(String employeeId, YearMonth month) {}

    @Override
    public CompletableFuture<Output<MonthlyReport>> execute(Param input) {
        return employeeReader.get(input.employeeId())
                .thenCompose(empOpt -> empOpt
                        .map(emp -> fetchScheduleAndBuildMonth(emp, input))
                        .orElseGet(() -> CompletableFuture.completedFuture(Output.notFound("Employee not found"))));
    }

    private CompletableFuture<Output<MonthlyReport>> fetchScheduleAndBuildMonth(EmployeeInfo employee, Param input) {
        return scheduleReader.get(employee.scheduleId())
                .thenCompose(schOpt -> schOpt
                        .map(sch -> calculateMonth(employee, sch, input))
                        .orElseGet(() -> CompletableFuture.completedFuture(Output.notFound("Schedule not found"))));
    }

    private CompletableFuture<Output<MonthlyReport>> calculateMonth(EmployeeInfo employee, ScheduleInfo schedule, Param input) {
        List<CompletableFuture<DailyReport>> futures = IntStream.rangeClosed(1, input.month().lengthOfMonth())
                .mapToObj(day -> input.month().atDay(day))
                .map(date -> eventReader.getEvents(employee.id(), date)
                        .thenApply(events -> DailyReportCalculator.calculate(employee.id(), date, schedule, events)))
                .toList();

        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new))
                .thenApply(_ -> Output.ok(buildMonthlyReport(input, futures.stream().map(CompletableFuture::join).toList())));
    }

    private MonthlyReport buildMonthlyReport(Param input, List<DailyReport> dailyReports) {
        return MonthlyReport.builder()
                .employeeId(input.employeeId())
                .yearMonth(input.month().toString())
                .totalExpectedHours(sumExpectedHours(dailyReports))
                .totalActualHours(sumActualHours(dailyReports))
                .totalDelayMinutes(sumDelayMinutes(dailyReports))
                .daysAbsent(countAbsentDays(dailyReports))
                .reportList(dailyReports)
                .build();
    }

    private double sumExpectedHours(List<DailyReport> reports) {
        return reports.stream().mapToInt(DailyReport::expectedMinutes).sum() / 60.0;
    }

    private double sumActualHours(List<DailyReport> reports) {
        return reports.stream().mapToInt(DailyReport::actualMinutes).sum() / 60.0;
    }

    private int sumDelayMinutes(List<DailyReport> reports) {
        return reports.stream()
                .flatMap(report -> report.incidents().stream())
                .filter(incident -> incident.type() == IncidentType.LATE_ARRIVAL)
                .mapToInt(Incident::minutes)
                .sum();
    }

    private int countAbsentDays(List<DailyReport> reports) {
        return (int) reports.stream()
                .filter(report -> report.incidents().stream()
                        .anyMatch(incident -> incident.type() == IncidentType.UNJUSTIFIED_ABSENCE))
                .count();
    }
}
