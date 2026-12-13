package software.ulpgc.controlpresencia;

import com.google.gson.*;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;
import software.ulpgc.controlpresencia.architecture.operations.GetEmployeeOperation;
import software.ulpgc.controlpresencia.architecture.operations.ListEmployeesOperation;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.GetEmployeeEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.ListEmployeesEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlEmployeeReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.WebService;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.dialect.SqliteDialect;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) throws SQLException {
        String id = args.length > 0 ? args[0] : "es1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7072;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";

        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + resolveEmployeesDb().getAbsolutePath());

        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (date, type, ctx) -> new JsonPrimitive(date.toString()))
                .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, type, ctx) -> LocalDate.parse(json.getAsString()))
                .setPrettyPrinting()
                .create();

        EmployeeReader reader = new SqlEmployeeReader(connection, new SqliteDialect());
        var getEmployeeOperation = new GetEmployeeOperation(reader);
        var listEmployeesOperation = new ListEmployeesOperation(reader);

        new WebService("employee_service_v1", id, host, port, consul, app -> {
            new GetEmployeeEndPoint(getEmployeeOperation, gson).execute(app);
            new ListEmployeesEndPoint(listEmployeesOperation, gson).execute(app);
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
