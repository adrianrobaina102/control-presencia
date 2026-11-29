package tests;

import com.google.gson.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.infrastructure.adapters.JsonFileScheduleWriter;
import software.ulpgc.controlpresencia.infrastructure.adapters.JsonScheduleReader;

import java.nio.file.Path;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static tests.ScheduleTestData.schedule;

public class JsonFileScheduleWriterTest {

    @TempDir
    Path tempDir;

    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalTime.class, (JsonSerializer<LocalTime>) (time, type, ctx) -> new JsonPrimitive(time.toString()))
            .registerTypeAdapter(LocalTime.class, (JsonDeserializer<LocalTime>) (json, type, ctx) -> LocalTime.parse(json.getAsString()))
            .setPrettyPrinting()
            .create();

    @Test
    public void should_write_schedules_to_json_file() {
        Path file = tempDir.resolve("schedules.json");
        JsonFileScheduleWriter writer = new JsonFileScheduleWriter(file.toFile(), gson);
        JsonScheduleReader reader = new JsonScheduleReader(file.toFile(), gson);

        Schedule schedule = schedule("SCH-01", "Jornada Continua");
        writer.write(List.of(schedule));

        assertThat(reader.getAll()).containsExactly(schedule);
    }
}
