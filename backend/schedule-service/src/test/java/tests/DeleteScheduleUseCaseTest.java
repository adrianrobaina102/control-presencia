package tests;

import org.junit.jupiter.api.Test;
import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleWriter;
import software.ulpgc.controlpresencia.architecture.usecases.DeleteScheduleUseCase;
import software.ulpgc.controlpresencia.architecture.usecases.Output;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static tests.ScheduleTestData.readerFrom;
import static tests.ScheduleTestData.schedule;

public class DeleteScheduleUseCaseTest {

    @Test
    public void should_delete_schedule_when_exists() {
        Schedule s1 = schedule("SCH-01", "Jornada Continua");
        Schedule s2 = schedule("SCH-02", "Jornada Partida");
        List<Schedule> storage = new ArrayList<>(List.of(s1, s2));
        ScheduleWriter writer = schedules -> {
            List<Schedule> snapshot = List.copyOf(schedules);
            storage.clear();
            storage.addAll(snapshot);
        };
        DeleteScheduleUseCase useCase = new DeleteScheduleUseCase(writer, readerFrom(storage));

        Output<Schedule> output = useCase.execute("SCH-01");

        assertThat(output.isSuccess()).isTrue();
        assertThat(output.status()).isEqualTo(200);
        assertThat(output.result()).isEqualTo(s1);
        assertThat(storage).containsExactly(s2);
    }

    @Test
    public void should_return_bad_request_when_id_is_blank() {
        DeleteScheduleUseCase useCase = new DeleteScheduleUseCase(schedules -> {}, readerFrom(List.of()));

        assertThat(useCase.execute(" ").status()).isEqualTo(400);
        assertThat(useCase.execute((String) null).status()).isEqualTo(400);
    }

    @Test
    public void should_return_not_found_when_schedule_does_not_exist() {
        DeleteScheduleUseCase useCase = new DeleteScheduleUseCase(schedules -> {}, readerFrom(List.of()));

        Output<Schedule> output = useCase.execute("SCH-99");

        assertThat(output.isSuccess()).isFalse();
        assertThat(output.status()).isEqualTo(404);
        assertThat(output.error()).isEqualTo("Schedule not found");
    }
}
