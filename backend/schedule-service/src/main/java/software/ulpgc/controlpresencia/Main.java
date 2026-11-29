package software.ulpgc.controlpresencia;

import com.google.gson.*;
import io.javalin.Javalin;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleReader;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleWriter;
import software.ulpgc.controlpresencia.architecture.usecases.*;
import software.ulpgc.controlpresencia.infrastructure.adapters.*;

import java.io.File;
import java.time.LocalTime;

public class Main {
    public static void main(String[] args) {
        File file = resolveSchedulesFile();

        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalTime.class, (JsonSerializer<LocalTime>) (time, type, ctx) -> new JsonPrimitive(time.toString()))
                .registerTypeAdapter(LocalTime.class, (JsonDeserializer<LocalTime>) (json, type, ctx) -> LocalTime.parse(json.getAsString()))
                .setPrettyPrinting()
                .create();

        ScheduleReader reader = new JsonScheduleReader(file, gson);
        ScheduleWriter writer = new JsonFileScheduleWriter(file, gson);
        GetScheduleUseCase getScheduleUseCase = new GetScheduleUseCase(reader);
        ListSchedulesUseCase listSchedulesUseCase = new ListSchedulesUseCase(reader);
        CreateScheduleUseCase createScheduleUseCase = new CreateScheduleUseCase(writer, reader);
        UpdateScheduleUseCase updateScheduleUseCase = new UpdateScheduleUseCase(writer, reader);
        DeleteScheduleUseCase deleteScheduleUseCase = new DeleteScheduleUseCase(writer, reader);

        Javalin app = Javalin.create(cfg -> cfg.bundledPlugins.enableCors(cors -> cors.addRule(it -> it.anyHost())));
        new GetScheduleEndPoint(getScheduleUseCase, gson).execute(app);
        new ListSchedulesEndPoint(listSchedulesUseCase, gson).execute(app);
        new CreateScheduleEndPoint(gson, createScheduleUseCase).execute(app);
        new UpdateScheduleEndPoint(gson, updateScheduleUseCase).execute(app);
        new DeleteScheduleEndPoint(gson, deleteScheduleUseCase).execute(app);
        app.start(7074);

        System.out.println("Schedule-service activo en http://localhost:7074");
        System.out.println("-> Listar horarios: http://localhost:7074/schedules");
        System.out.println("-> Consultar horario: http://localhost:7074/schedules?id=SCH-OFFICE-CONTINUOUS");

        Runtime.getRuntime().addShutdownHook(new Thread(app::stop));
    }

    private static File resolveSchedulesFile() {
        File file = new File("backend/schedule-service/schedules.json");
        if (file.exists()) return file;

        file = new File("schedule-service/schedules.json");
        if (file.exists()) return file;

        return new File("schedules.json");
    }
}
