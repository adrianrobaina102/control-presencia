package software.ulpgc.controlpresencia;

import com.google.gson.*;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleReader;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleWriter;
import software.ulpgc.controlpresencia.architecture.usecases.CreateScheduleUseCase;
import software.ulpgc.controlpresencia.architecture.usecases.DeleteScheduleUseCase;
import software.ulpgc.controlpresencia.architecture.usecases.UpdateScheduleUseCase;
import software.ulpgc.controlpresencia.infrastructure.adapters.CreateScheduleEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.DeleteScheduleEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.JsonFileScheduleWriter;
import software.ulpgc.controlpresencia.infrastructure.adapters.JsonScheduleReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.UpdateScheduleEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.WebService;

import java.io.File;
import java.time.LocalTime;

public class Main {
    public static void main(String[] args) {
        String id = args.length > 0 ? args[0] : "sa1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7079;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";

        File file = resolveSchedulesFile();

        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalTime.class, (JsonSerializer<LocalTime>) (time, type, ctx) -> new JsonPrimitive(time.toString()))
                .registerTypeAdapter(LocalTime.class, (JsonDeserializer<LocalTime>) (json, type, ctx) -> LocalTime.parse(json.getAsString()))
                .setPrettyPrinting()
                .create();

        ScheduleReader reader = new JsonScheduleReader(file, gson);
        ScheduleWriter writer = new JsonFileScheduleWriter(file, gson);
        var createScheduleUseCase = new CreateScheduleUseCase(writer, reader);
        var updateScheduleUseCase = new UpdateScheduleUseCase(writer, reader);
        var deleteScheduleUseCase = new DeleteScheduleUseCase(writer, reader);

        new WebService("schedule_admin_v1", id, host, port, consul, app -> {
            new CreateScheduleEndPoint(gson, createScheduleUseCase).execute(app);
            new UpdateScheduleEndPoint(gson, updateScheduleUseCase).execute(app);
            new DeleteScheduleEndPoint(gson, deleteScheduleUseCase).execute(app);
        }).start();
    }

    private static File resolveSchedulesFile() {
        File file = new File("backend/schedule-service/schedules.json");
        if (file.exists()) return file;

        file = new File("schedule-service/schedules.json");
        if (file.exists()) return file;

        return new File("schedules.json");
    }
}
