package tests;

import org.junit.jupiter.api.Test;
import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleWriter;
import software.ulpgc.controlpresencia.architecture.operations.CreateScheduleOperation;
import software.ulpgc.controlpresencia.architecture.operations.Output;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static tests.ScheduleTestData.readerFrom;
import static tests.ScheduleTestData.schedule;

public class CreateScheduleOperationTest {

    @Test
    public void should_create_schedule_when_valid_and_not_exists() {
        List<Schedule> storage = new ArrayList<>();
        ScheduleWriter writer = schedules -> {
            storage.clear();
            storage.addAll(schedules);
        };
        CreateScheduleOperation operation = new CreateScheduleOperation(writer, readerFrom(storage));

        Schedule schedule = schedule("SCH-NEW", "Jornada Nueva");
        Output<Schedule> output = operation.execute(schedule);

        assertThat(output.isSuccess()).isTrue();
        assertThat(output.status()).isEqualTo(201);
        assertThat(output.result()).isEqualTo(schedule);
        assertThat(storage).containsExactly(schedule);
    }

    @Test
    public void should_return_bad_request_when_schedule_data_is_invalid() {
        CreateScheduleOperation operation = new CreateScheduleOperation(schedules -> {}, readerFrom(List.of()));

        Output<Schedule> nullOutput = operation.execute(null);
        Output<Schedule> blankIdOutput = operation.execute(schedule(" ", "Jornada"));
        Output<Schedule> blankNameOutput = operation.execute(schedule("SCH-01", " "));

        assertThat(nullOutput.status()).isEqualTo(400);
        assertThat(blankIdOutput.status()).isEqualTo(400);
        assertThat(blankNameOutput.status()).isEqualTo(400);
        assertThat(nullOutput.error()).isEqualTo("Invalid schedule data");
    }

    @Test
    public void should_return_conflict_when_schedule_already_exists() {
        Schedule existing = schedule("SCH-01", "Jornada Continua");
        List<Schedule> storage = new ArrayList<>(List.of(existing));
        CreateScheduleOperation operation = new CreateScheduleOperation(schedules -> {
            storage.clear();
            storage.addAll(schedules);
        }, readerFrom(storage));

        Output<Schedule> output = operation.execute(existing);

        assertThat(output.isSuccess()).isFalse();
        assertThat(output.status()).isEqualTo(409);
        assertThat(output.error()).isEqualTo("Schedule already exists");
        assertThat(storage).containsExactly(existing);
    }
}
