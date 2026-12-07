package tests;

import org.junit.jupiter.api.Test;
import software.ulpgc.controlpresencia.architecture.operations.ListSchedulesOperation;
import software.ulpgc.controlpresencia.architecture.operations.Output;
import software.ulpgc.controlpresencia.architecture.model.*;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleReader;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class ListSchedulesOperationTest {

    @Test
    public void should_return_all_schedules() {
        Schedule sched1 = createSampleSchedule("SCH-01", "Oficina", ShiftType.CONTINUOUS);
        Schedule sched2 = createSampleSchedule("SCH-02", "Comercio", ShiftType.SPLIT);

        ScheduleReader mockReader = new ScheduleReader() {
            @Override
            public Optional<Schedule> get(String id) {
                return Optional.empty();
            }

            @Override
            public List<Schedule> getAll() {
                return List.of(sched1, sched2);
            }
        };

        ListSchedulesOperation operation = new ListSchedulesOperation(mockReader);
        Output<List<Schedule>> output = operation.execute();

        assertThat(output.isSuccess()).isTrue();
        assertThat(output.status()).isEqualTo(200);
        assertThat(output.result()).hasSize(2)
                .extracting(Schedule::name)
                .containsExactly("Oficina", "Comercio");
    }

    private Schedule createSampleSchedule(String id, String name, ShiftType type) {
        return Schedule.builder()
                .id(id)
                .name(name)
                .courtesyMinutes(10)
                .exitMarginMinutes(5)
                .intervals(List.of(new TimeInterval(LocalTime.of(9, 0), LocalTime.of(17, 0))))
                .type(type)
                .days(List.of(DayOfWeek.MONDAY))
                .build();
    }
}
