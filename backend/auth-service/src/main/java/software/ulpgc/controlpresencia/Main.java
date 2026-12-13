package software.ulpgc.controlpresencia;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;
import software.ulpgc.controlpresencia.architecture.ports.PasswordHasher;
import software.ulpgc.controlpresencia.architecture.ports.UserReader;
import software.ulpgc.controlpresencia.architecture.ports.UserWriter;
import software.ulpgc.controlpresencia.architecture.operations.LoginOperation;
import software.ulpgc.controlpresencia.architecture.operations.RegisterUserOperation;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.DatabaseSeeder;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.HttpEmployeeReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.LoginEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.RegisterEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.Sha256PasswordHasher;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlUserReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlUserWriter;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.WebService;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.dialect.SqliteDialect;

import java.io.File;
import java.io.IOException;
import java.net.http.HttpClient;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws SQLException, IOException {
        String id = args.length > 0 ? args[0] : "as1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7078;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";
        String gatewayUrl = args.length > 4 ? args[4] : "http://localhost:8080/api/v1";

        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + resolveUsersDb().getAbsolutePath());
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        HttpClient httpClient = HttpClient.newHttpClient();

        SqliteDialect dialect = new SqliteDialect();
        UserWriter userWriter = new SqlUserWriter(connection, dialect);
        UserReader userReader = new SqlUserReader(connection, dialect);
        DatabaseSeeder.seedIfEmpty(userReader, userWriter);

        EmployeeReader employeeReader = new HttpEmployeeReader(httpClient, gatewayUrl + "/employee_service", gson);
        PasswordHasher passwordHasher = new Sha256PasswordHasher();

        LoginOperation loginOperation = new LoginOperation(passwordHasher, userReader, employeeReader);
        RegisterUserOperation registerUserOperation = new RegisterUserOperation(employeeReader, userWriter, passwordHasher, userReader);

        new WebService("auth_service_v1", id, host, port, consul, app -> {
            new LoginEndPoint(loginOperation, gson).execute(app);
            new RegisterEndPoint(registerUserOperation, gson).execute(app);
        }).start();
    }

    private static File resolveUsersDb() {
        File dir = new File("backend/auth-service");
        if (dir.exists()) return new File(dir, "users.db");

        dir = new File("auth-service");
        if (dir.exists()) return new File(dir, "users.db");

        return new File("users.db");
    }
}
