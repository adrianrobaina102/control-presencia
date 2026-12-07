package software.ulpgc.controlpresencia;

import com.google.gson.*;
import software.ulpgc.controlpresencia.architecture.model.*;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeWriter;
import software.ulpgc.controlpresencia.architecture.operations.CreateEmployeeOperation;
import software.ulpgc.controlpresencia.architecture.operations.DeleteEmployeeOperation;
import software.ulpgc.controlpresencia.architecture.operations.UpdateEmployeeOperation;
import software.ulpgc.controlpresencia.infrastructure.adapters.*;
import software.ulpgc.controlpresencia.infrastructure.adapters.dialect.SqliteDialect;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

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
        seedIfEmpty(reader, writer);

        var createEmployeeOperation = new CreateEmployeeOperation(writer, reader);
        var updateEmployeeOperation = new UpdateEmployeeOperation(writer, reader);
        var deleteEmployeeOperation = new DeleteEmployeeOperation(writer, reader);

        new WebService("employee_admin_v1", id, host, port, consul, app -> {
            new CreateEmployeeEndPoint(gson, createEmployeeOperation).execute(app);
            new UpdateEmployeeEndPoint(gson, updateEmployeeOperation).execute(app);
            new DeleteEmployeeEndPoint(gson, deleteEmployeeOperation).execute(app);
        }).start();
    }

    private static void seedIfEmpty(EmployeeReader reader, EmployeeWriter writer) {
        if (!reader.getAll().isEmpty()) return;
        writer.write(List.of(
                Employee.builder()
                        .id("emp-01")
                        .name("Adrián Robaina")
                        .contact(new Contact("adrian@empresa.com", "+34 600 111 222"))
                        .role(Role.EMPLOYEE)
                        .contract(Contract.builder()
                                .id("CTR-2026-001")
                                .scheduleId("SCH-OFFICE-CONTINUOUS")
                                .startDate(LocalDate.of(2026, 1, 15))
                                .status(ContractStatus.ACTIVE)
                                .build())
                        .build(),
                Employee.builder()
                        .id("emp-02")
                        .name("María Comercio")
                        .contact(new Contact("maria@empresa.com", "+34 600 333 444"))
                        .role(Role.EMPLOYEE)
                        .contract(Contract.builder()
                                .id("CTR-2026-002")
                                .scheduleId("SCH-STORE-SPLIT")
                                .startDate(LocalDate.of(2026, 2, 1))
                                .status(ContractStatus.ACTIVE)
                                .build())
                        .build(),
                Employee.builder()
                        .id("emp-03")
                        .name("Carlos Sanitario")
                        .contact(new Contact("carlos@empresa.com", "+34 600 555 666"))
                        .role(Role.MANAGER)
                        .contract(Contract.builder()
                                .id("CTR-2026-003")
                                .scheduleId("SCH-HOSPITAL-SHIFT")
                                .startDate(LocalDate.of(2026, 3, 1))
                                .status(ContractStatus.ACTIVE)
                                .build())
                        .build()
        ));
    }

    private static File resolveEmployeesDb() {
        File dir = new File("backend/employee-service");
        if (dir.exists()) return new File(dir, "employees.db");

        dir = new File("employee-service");
        if (dir.exists()) return new File(dir, "employees.db");

        return new File("employees.db");
    }
}
