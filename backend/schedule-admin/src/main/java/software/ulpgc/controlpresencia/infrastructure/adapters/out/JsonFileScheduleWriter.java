package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import com.google.gson.Gson;
import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleWriter;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class JsonFileScheduleWriter implements ScheduleWriter {
    private final File file;
    private final Gson gson;

    public JsonFileScheduleWriter(File file, Gson gson) {
        this.file = file;
        this.gson = gson;
    }

    @Override
    public void write(List<Schedule> schedules) {
        try (Writer writer = new FileWriter(file, StandardCharsets.UTF_8)) {
            gson.toJson(schedules, writer);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
