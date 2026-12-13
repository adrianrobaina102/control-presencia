package software.ulpgc.controlpresencia;

import com.google.gson.*;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeWriter;
import software.ulpgc.controlpresencia.architecture.operations.CreateEmployeeOperation;
import software.ulpgc.controlpresencia.architecture.operations.DeleteEmployeeOperation;
import software.ulpgc.controlpresencia.architecture.operations.UpdateEmployeeOperation;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.*;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.*;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.dialect.SqliteDialect;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) throws SQLException {
        String id = args.length > 0 ? args[0] : "ea1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7076;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";

        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + resolveEmployeesDb().getAbsolutePath());

        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (date, type, ctx) -> new JsonPrimitive(date.toString()))
                .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, type, ctx) -> LocalDate.parse(json.getAsString()))
                .setPrettyPrinting()
                .create();

        SqliteDialect dialect = new SqliteDialect();
        EmployeeWriter writer = new SqlEmployeeWriter(connection, dialect);
        EmployeeReader reader = new SqlEmployeeReader(connection, dialect);
        DatabaseSeeder.seedIfEmpty(reader, writer);

        var createEmployeeOperation = new CreateEmployeeOperation(writer, reader);
        var updateEmployeeOperation = new UpdateEmployeeOperation(writer, reader);
        var deleteEmployeeOperation = new DeleteEmployeeOperation(writer, reader);

        new WebService("employee_admin_v1", id, host, port, consul, app -> {
            new CreateEmployeeEndPoint(gson, createEmployeeOperation).execute(app);
            new UpdateEmployeeEndPoint(gson, updateEmployeeOperation).execute(app);
            new DeleteEmployeeEndPoint(gson, deleteEmployeeOperation).execute(app);
        }).start();
    }

    private static File resolveEmployeesDb() {
        File dir = new File("backend/employee-service");
        if (dir.exists()) return new File(dir, "employees.db");

        dir = new File("employee-service");
        if (dir.exists()) return new File(dir, "employees.db");

        return new File("employees.db");
    }
}
