package tests;

import org.junit.jupiter.api.Test;
import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleWriter;
import software.ulpgc.controlpresencia.architecture.operations.Output;
import software.ulpgc.controlpresencia.architecture.operations.UpdateScheduleOperation;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static tests.ScheduleTestData.readerFrom;
import static tests.ScheduleTestData.schedule;

public class UpdateScheduleOperationTest {

    @Test
    public void should_update_schedule_when_exists() {
        Schedule existing = schedule("SCH-01", "Jornada Continua");
        Schedule other = schedule("SCH-02", "Jornada Partida");
        Schedule updated = schedule("SCH-01", "Jornada Continua Actualizada");
        List<Schedule> storage = new ArrayList<>(List.of(existing, other));
        ScheduleWriter writer = schedules -> {
            List<Schedule> snapshot = List.copyOf(schedules);
            storage.clear();
            storage.addAll(snapshot);
        };
        UpdateScheduleOperation operation = new UpdateScheduleOperation(writer, readerFrom(storage));

        Output<Schedule> output = operation.execute(updated);

        assertThat(output.isSuccess()).isTrue();
        assertThat(output.status()).isEqualTo(200);
        assertThat(output.result().name()).isEqualTo("Jornada Continua Actualizada");
        assertThat(storage).containsExactly(updated, other);
    }

    @Test
    public void should_return_bad_request_when_schedule_data_is_invalid() {
        UpdateScheduleOperation operation = new UpdateScheduleOperation(schedules -> {}, readerFrom(List.of()));

        Output<Schedule> output = operation.execute(null);

        assertThat(output.isSuccess()).isFalse();
        assertThat(output.status()).isEqualTo(400);
        assertThat(output.error()).isEqualTo("Invalid schedule data");
    }

    @Test
    public void should_return_not_found_when_schedule_does_not_exist() {
        UpdateScheduleOperation operation = new UpdateScheduleOperation(schedules -> {}, readerFrom(List.of()));

        Output<Schedule> output = operation.execute(schedule("SCH-99", "Desconocido"));

        assertThat(output.isSuccess()).isFalse();
        assertThat(output.status()).isEqualTo(404);
        assertThat(output.error()).isEqualTo("Schedule not found");
    }
}
