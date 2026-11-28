package software.ulpgc.controlpresencia;

import com.google.gson.*;
import io.javalin.Javalin;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeWriter;
import software.ulpgc.controlpresencia.architecture.usecases.CreateEmployeeUseCase;
import software.ulpgc.controlpresencia.architecture.usecases.DeleteEmployeeUseCase;
import software.ulpgc.controlpresencia.architecture.usecases.UpdateEmployeeUseCase;
import software.ulpgc.controlpresencia.infrastructure.adapters.CreateEmployeeEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.DeleteEmployeeEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.JsonEmployeeReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.JsonFileEmployeeWriter;
import software.ulpgc.controlpresencia.infrastructure.adapters.UpdateEmployeeEndPoint;

import java.io.File;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        File file = resolveEmployeesFile();

        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (date, type, ctx) -> new JsonPrimitive(date.toString()))
                .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, type, ctx) -> LocalDate.parse(json.getAsString()))
                .setPrettyPrinting()
                .create();

        EmployeeReader reader = new JsonEmployeeReader(file, gson);
        EmployeeWriter writer = new JsonFileEmployeeWriter(file, gson);
        CreateEmployeeUseCase createEmployeeUseCase = new CreateEmployeeUseCase(writer, reader);
        UpdateEmployeeUseCase updateEmployeeUseCase = new UpdateEmployeeUseCase(writer, reader);
        DeleteEmployeeUseCase deleteEmployeeUseCase = new DeleteEmployeeUseCase(writer, reader);

        Javalin app = Javalin.create(cfg -> cfg.bundledPlugins.enableCors(cors -> cors.addRule(it -> it.anyHost())));
        new CreateEmployeeEndPoint(gson, createEmployeeUseCase).execute(app);
        new UpdateEmployeeEndPoint(gson, updateEmployeeUseCase).execute(app);
        new DeleteEmployeeEndPoint(gson, deleteEmployeeUseCase).execute(app);
        app.start(7076);

        System.out.println("Employee-admin activo en http://localhost:7076");
        System.out.println("-> Crear empleado:      POST   http://localhost:7076/employees");
        System.out.println("-> Actualizar empleado: PUT    http://localhost:7076/employees/{id}");
        System.out.println("-> Eliminar empleado:   DELETE http://localhost:7076/employees/{id}");

        Runtime.getRuntime().addShutdownHook(new Thread(app::stop));
    }

    private static File resolveEmployeesFile() {
        File file = new File("backend/employee-service/employees.json");
        if (file.exists()) return file;

        file = new File("employee-service/employees.json");
        if (file.exists()) return file;

        return new File("employees.json");
    }
}
