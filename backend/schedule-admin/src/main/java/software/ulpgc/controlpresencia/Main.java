package software.ulpgc.controlpresencia;

import com.google.gson.*;
import software.ulpgc.controlpresencia.architecture.model.DayOfWeek;
import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.model.ShiftType;
import software.ulpgc.controlpresencia.architecture.model.TimeInterval;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleReader;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleWriter;
import software.ulpgc.controlpresencia.architecture.operations.CreateScheduleOperation;
import software.ulpgc.controlpresencia.architecture.operations.DeleteScheduleOperation;
import software.ulpgc.controlpresencia.architecture.operations.UpdateScheduleOperation;
import software.ulpgc.controlpresencia.infrastructure.adapters.CreateScheduleEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.DeleteScheduleEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.SqlScheduleReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.SqlScheduleWriter;
import software.ulpgc.controlpresencia.infrastructure.adapters.UpdateScheduleEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.WebService;
import software.ulpgc.controlpresencia.infrastructure.dialect.SqliteDialect;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.List;

public class Main {
    public static void main(String[] args) throws SQLException {
        String id = args.length > 0 ? args[0] : "sa1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7079;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";

        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + resolveSchedulesDb().getAbsolutePath());

        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalTime.class, (JsonSerializer<LocalTime>) (time, type, ctx) -> new JsonPrimitive(time.toString()))
                .registerTypeAdapter(LocalTime.class, (JsonDeserializer<LocalTime>) (json, type, ctx) -> LocalTime.parse(json.getAsString()))
                .setPrettyPrinting()
                .create();

        SqliteDialect dialect = new SqliteDialect();
        ScheduleWriter writer = new SqlScheduleWriter(connection, dialect);
        ScheduleReader reader = new SqlScheduleReader(connection, dialect);
        seedIfEmpty(reader, writer);

        var createScheduleOperation = new CreateScheduleOperation(writer, reader);
        var updateScheduleOperation = new UpdateScheduleOperation(writer, reader);
        var deleteScheduleOperation = new DeleteScheduleOperation(writer, reader);

        new WebService("schedule_admin_v1", id, host, port, consul, app -> {
            new CreateScheduleEndPoint(gson, createScheduleOperation).execute(app);
            new UpdateScheduleEndPoint(gson, updateScheduleOperation).execute(app);
            new DeleteScheduleEndPoint(gson, deleteScheduleOperation).execute(app);
        }).start();
    }

    private static void seedIfEmpty(ScheduleReader reader, ScheduleWriter writer) {
        if (!reader.getAll().isEmpty()) return;
        writer.write(List.of(
                Schedule.builder()
                        .id("SCH-OFFICE-CONTINUOUS")
                        .name("Jornada Continua - Oficina Tecnologica")
                        .courtesyMinutes(10)
                        .exitMarginMinutes(5)
                        .intervals(List.of(new TimeInterval(LocalTime.of(8, 0), LocalTime.of(16, 0))))
                        .type(ShiftType.CONTINUOUS)
                        .days(List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY))
                        .build(),
                Schedule.builder()
                        .id("SCH-STORE-SPLIT")
                        .name("Jornada Partida - Tienda y Comercio")
                        .courtesyMinutes(10)
                        .exitMarginMinutes(5)
                        .intervals(List.of(
                                new TimeInterval(LocalTime.of(9, 30), LocalTime.of(13, 30)),
                                new TimeInterval(LocalTime.of(16, 30), LocalTime.of(20, 30))
                        ))
                        .type(ShiftType.SPLIT)
                        .days(List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY))
                        .build(),
                Schedule.builder()
                        .id("SCH-HOSPITAL-SHIFT")
                        .name("Turnos Rotativos 24/7 - Complejo Hospitalario")
                        .courtesyMinutes(5)
                        .exitMarginMinutes(5)
                        .intervals(List.of(
                                new TimeInterval(LocalTime.of(7, 0), LocalTime.of(15, 0)),
                                new TimeInterval(LocalTime.of(15, 0), LocalTime.of(23, 0))
                        ))
                        .type(ShiftType.ROTATING)
                        .days(List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY))
                        .build()
        ));
    }

    private static File resolveSchedulesDb() {
        File dir = new File("backend/schedule-service");
        if (dir.exists()) return new File(dir, "schedules.db");

        dir = new File("schedule-service");
        if (dir.exists()) return new File(dir, "schedules.db");

        return new File("schedules.db");
    }
}
