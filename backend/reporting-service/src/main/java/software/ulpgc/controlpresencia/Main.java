package software.ulpgc.controlpresencia;

import com.google.gson.*;
import software.ulpgc.controlpresencia.architecture.operations.GenerateDailyReportOperation;
import software.ulpgc.controlpresencia.architecture.operations.GenerateMonthlyReportOperation;
import software.ulpgc.controlpresencia.architecture.operations.SaveTrackingEventOperation;
import software.ulpgc.controlpresencia.architecture.operations.SyncDatamartOperation;
import software.ulpgc.controlpresencia.architecture.ports.in.EventReceiver;
import software.ulpgc.controlpresencia.architecture.ports.out.EmployeeReader;
import software.ulpgc.controlpresencia.architecture.ports.out.ScheduleReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.ActiveMQBrokerConnection;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.ActiveMQEventReceiver;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.GetDailyReportEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.GetMonthlyReportEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.WebService;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.HttpEmployeeReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.HttpEventReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.HttpScheduleReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlDatamartEventStore;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.dialect.SqliteDialect;

import java.net.http.HttpClient;
import java.sql.Connection;
import java.sql.DriverManager;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicBoolean;

public class Main {
    public static void main(String[] args) throws Exception {
        String id = args.length > 0 ? args[0] : "rs1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7075;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";
        String gatewayUrl = args.length > 4 ? args[4] : "http://localhost:8080/api/v1";
        String brokerUrl = args.length > 5 ? args[5] : System.getenv().getOrDefault("ACTIVEMQ_URL", "tcp://localhost:61616");
        String dbPath = args.length > 6 ? args[6] : "reporting.db";

        HttpClient httpClient = HttpClient.newHttpClient();
        Gson gson = createGson();

        Connection dbConnection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        SqlDatamartEventStore datamart = new SqlDatamartEventStore(dbConnection, new SqliteDialect());

        ActiveMQBrokerConnection connection = new ActiveMQBrokerConnection(brokerUrl, "reporting-" + id);
        EventReceiver receiver = new ActiveMQEventReceiver(connection.getSession(), "fichajes.topic", "reporting-sub");
        var saveEventOperation = new SaveTrackingEventOperation(datamart);
        AtomicBoolean running = new AtomicBoolean(true);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            running.set(false);
            try {
                connection.close();
                dbConnection.close();
            } catch (Exception ignored) {}
        }));

        HttpEventReader historicalReader = new HttpEventReader(httpClient, gatewayUrl + "/storer", gson);
        new SyncDatamartOperation(historicalReader, datamart).execute();

        EmployeeReader employeeReader = new HttpEmployeeReader(httpClient, gatewayUrl + "/employee_service", gson);
        ScheduleReader scheduleReader = new HttpScheduleReader(httpClient, gatewayUrl + "/schedule_service", gson);

        var dailyOperation = new GenerateDailyReportOperation(employeeReader, datamart, scheduleReader);
        var monthlyOperation = new GenerateMonthlyReportOperation(employeeReader, datamart, scheduleReader);

        new WebService("reporting_service_v1", id, host, port, consul, app -> {
            new GetDailyReportEndPoint(gson, dailyOperation).register(app);
            new GetMonthlyReportEndPoint(gson, monthlyOperation).register(app);
        }).start();

        while (running.get()) {
            try {
                String message = receiver.receive();
                if (message != null) saveEventOperation.execute(message);
            } catch (Exception e) {
                if (running.get()) {
                    System.err.println("Error processing event in reporting-service: " + e.getMessage());
                }
            }
        }
    }

    private static Gson createGson() {
        return new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (date, _, _) -> new JsonPrimitive(date.toString()))
                .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, _, _) -> LocalDate.parse(json.getAsString()))
                .registerTypeAdapter(LocalTime.class, (JsonSerializer<LocalTime>) (time, _, _) -> new JsonPrimitive(time.toString()))
                .registerTypeAdapter(LocalTime.class, (JsonDeserializer<LocalTime>) (json, _, _) -> LocalTime.parse(json.getAsString()))
                .setPrettyPrinting()
                .create();
    }
}
