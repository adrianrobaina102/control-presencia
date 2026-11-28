package software.ulpgc.controlpresencia;

import com.google.gson.*;
import io.javalin.Javalin;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeWriter;
import software.ulpgc.controlpresencia.architecture.usecases.*;
import software.ulpgc.controlpresencia.infrastructure.adapters.*;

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
        GetEmployeeUseCase getEmployeeUseCase = new GetEmployeeUseCase(reader);
        ListEmployeesUseCase listEmployeesUseCase = new ListEmployeesUseCase(reader);
        CreateEmployeeUseCase createEmployeeUseCase = new CreateEmployeeUseCase(writer, reader);
        UpdateEmployeeUseCase updateEmployeeUseCase = new UpdateEmployeeUseCase(writer, reader);
        DeleteEmployeeUseCase deleteEmployeeUseCase = new DeleteEmployeeUseCase(writer, reader);

        Javalin app = Javalin.create();
        new GetEmployeeEndPoint(getEmployeeUseCase, gson).execute(app);
        new ListEmployeesEndPoint(listEmployeesUseCase, gson).execute(app);
        new CreateEmployeeEndPoint(gson, createEmployeeUseCase).execute(app);
        new UpdateEmployeeEndPoint(gson, updateEmployeeUseCase).execute(app);
        new DeleteEmployeeEndPoint(gson, deleteEmployeeUseCase).execute(app);
        app.start(7072);

        System.out.println("Employee-service activo en http://localhost:7072");
        System.out.println("-> Listar empleados: http://localhost:7072/employees");
        System.out.println("-> Consultar empleado: http://localhost:7072/employees?id=emp-01");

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
