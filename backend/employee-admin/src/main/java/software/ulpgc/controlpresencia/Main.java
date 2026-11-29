package software.ulpgc.controlpresencia;

import com.google.gson.*;
import io.javalin.Javalin;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeWriter;
import software.ulpgc.controlpresencia.architecture.usecases.CreateEmployeeUseCase;
import software.ulpgc.controlpresencia.architecture.usecases.DeleteEmployeeUseCase;
import software.ulpgc.controlpresencia.architecture.usecases.UpdateEmployeeUseCase;
import software.ulpgc.controlpresencia.infrastructure.adapters.*;

import java.io.File;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        String id = args.length > 0 ? args[0] : "ea1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7076;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";

        File file = resolveEmployeesFile();

        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (date, type, ctx) -> new JsonPrimitive(date.toString()))
                .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, type, ctx) -> LocalDate.parse(json.getAsString()))
                .setPrettyPrinting()
                .create();

        EmployeeReader reader = new JsonEmployeeReader(file, gson);
        EmployeeWriter writer = new JsonFileEmployeeWriter(file, gson);
        var createEmployeeUseCase = new CreateEmployeeUseCase(writer, reader);
        var updateEmployeeUseCase = new UpdateEmployeeUseCase(writer, reader);
        var deleteEmployeeUseCase = new DeleteEmployeeUseCase(writer, reader);

        new WebService("employee_admin_v1", id, host, port, consul, app -> {
            new CreateEmployeeEndPoint(gson, createEmployeeUseCase).execute(app);
            new UpdateEmployeeEndPoint(gson, updateEmployeeUseCase).execute(app);
            new DeleteEmployeeEndPoint(gson, deleteEmployeeUseCase).execute(app);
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
