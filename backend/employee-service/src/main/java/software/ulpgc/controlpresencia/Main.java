package software.ulpgc.controlpresencia;

import com.google.gson.*;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;
import software.ulpgc.controlpresencia.architecture.usecases.GetEmployeeUseCase;
import software.ulpgc.controlpresencia.architecture.usecases.ListEmployeesUseCase;
import software.ulpgc.controlpresencia.infrastructure.adapters.WebService;
import software.ulpgc.controlpresencia.infrastructure.adapters.GetEmployeeEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.JsonEmployeeReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.ListEmployeesEndPoint;

import java.io.File;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        String id = args.length > 0 ? args[0] : "es1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7072;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";

        File file = resolveEmployeesFile();

        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (date, type, ctx) -> new JsonPrimitive(date.toString()))
                .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, type, ctx) -> LocalDate.parse(json.getAsString()))
                .setPrettyPrinting()
                .create();

        EmployeeReader reader = new JsonEmployeeReader(file, gson);
        var getEmployeeUseCase = new GetEmployeeUseCase(reader);
        var listEmployeesUseCase = new ListEmployeesUseCase(reader);

        new WebService("employee_service_v1", id, host, port, consul, app -> {
            new GetEmployeeEndPoint(getEmployeeUseCase, gson).execute(app);
            new ListEmployeesEndPoint(listEmployeesUseCase, gson).execute(app);
        }).start();
    }

    private static File resolveEmployeesFile() {
        File file = new File("backend/employee-service/employees.json");
        if (file.exists()) return file;

        file = new File("employee-service/employees.json");
        if (file.exists()) return file;

        return new File("employees.json");
    }
}
