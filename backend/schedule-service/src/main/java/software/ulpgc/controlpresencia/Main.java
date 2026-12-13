package software.ulpgc.controlpresencia;

import com.google.gson.*;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleReader;
import software.ulpgc.controlpresencia.architecture.operations.GetScheduleOperation;
import software.ulpgc.controlpresencia.architecture.operations.ListSchedulesOperation;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.GetScheduleEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.ListSchedulesEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlScheduleReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.WebService;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.dialect.SqliteDialect;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalTime;

public class Main {
    public static void main(String[] args) throws SQLException {
        String id = args.length > 0 ? args[0] : "ss1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7074;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";

        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + resolveSchedulesDb().getAbsolutePath());

        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalTime.class, (JsonSerializer<LocalTime>) (time, type, ctx) -> new JsonPrimitive(time.toString()))
                .registerTypeAdapter(LocalTime.class, (JsonDeserializer<LocalTime>) (json, type, ctx) -> LocalTime.parse(json.getAsString()))
                .setPrettyPrinting()
                .create();

        ScheduleReader reader = new SqlScheduleReader(connection, new SqliteDialect());
        var getScheduleOperation = new GetScheduleOperation(reader);
        var listSchedulesOperation = new ListSchedulesOperation(reader);

        new WebService("schedule_service_v1", id, host, port, consul, app -> {
            new GetScheduleEndPoint(getScheduleOperation, gson).execute(app);
            new ListSchedulesEndPoint(listSchedulesOperation, gson).execute(app);
        }).start();
    }

    private static File resolveSchedulesDb() {
        File dir = new File("backend/schedule-service");
        if (dir.exists()) return new File(dir, "schedules.db");

        dir = new File("schedule-service");
        if (dir.exists()) return new File(dir, "schedules.db");

        return new File("schedules.db");
    }
}
