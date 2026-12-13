package software.ulpgc.controlpresencia;

import com.google.gson.*;
import software.ulpgc.controlpresencia.architecture.ports.out.EmployeeReader;
import software.ulpgc.controlpresencia.architecture.ports.out.EventReader;
import software.ulpgc.controlpresencia.architecture.ports.out.ScheduleReader;
import software.ulpgc.controlpresencia.architecture.operations.GenerateDailyReportOperation;
import software.ulpgc.controlpresencia.architecture.operations.GenerateMonthlyReportOperation;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.GetDailyReportEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.GetMonthlyReportEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.WebService;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.HttpEmployeeReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.HttpEventReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.HttpScheduleReader;

import java.net.http.HttpClient;
import java.time.LocalDate;
import java.time.LocalTime;

public class Main {
    public static void main(String[] args) {
        String id = args.length > 0 ? args[0] : "rs1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7075;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";
        String gatewayUrl = args.length > 4 ? args[4] : "http://localhost:8080/api/v1";

        HttpClient httpClient = HttpClient.newHttpClient();
        Gson gson = createGson();

        EmployeeReader employeeReader = new HttpEmployeeReader(httpClient, gatewayUrl + "/employee_service", gson);
        ScheduleReader scheduleReader = new HttpScheduleReader(httpClient, gatewayUrl + "/schedule_service", gson);
        EventReader eventReader = new HttpEventReader(httpClient, gatewayUrl + "/storer", gson);

        var dailyOperation = new GenerateDailyReportOperation(employeeReader, eventReader, scheduleReader);
        var monthlyOperation = new GenerateMonthlyReportOperation(employeeReader, eventReader, scheduleReader);

        new WebService("reporting_service_v1", id, host, port, consul, app -> {
            new GetDailyReportEndPoint(gson, dailyOperation).register(app);
            new GetMonthlyReportEndPoint(gson, monthlyOperation).register(app);
        }).start();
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
