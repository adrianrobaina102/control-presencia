package software.ulpgc.controlpresencia;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import software.ulpgc.controlpresencia.architecture.model.User;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;
import software.ulpgc.controlpresencia.architecture.ports.PasswordHasher;
import software.ulpgc.controlpresencia.architecture.ports.UserReader;
import software.ulpgc.controlpresencia.architecture.ports.UserWriter;
import software.ulpgc.controlpresencia.architecture.operations.LoginOperation;
import software.ulpgc.controlpresencia.architecture.operations.RegisterUserOperation;
import software.ulpgc.controlpresencia.infrastructure.adapters.HttpEmployeeReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.LoginEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.RegisterEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.Sha256PasswordHasher;
import software.ulpgc.controlpresencia.infrastructure.adapters.SqlUserReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.SqlUserWriter;
import software.ulpgc.controlpresencia.infrastructure.adapters.WebService;
import software.ulpgc.controlpresencia.infrastructure.adapters.dialect.SqliteDialect;

import java.io.File;
import java.io.IOException;
import java.net.http.HttpClient;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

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
        seedIfEmpty(userReader, userWriter);

        EmployeeReader employeeReader = new HttpEmployeeReader(httpClient, gatewayUrl + "/employee_service", gson);
        PasswordHasher passwordHasher = new Sha256PasswordHasher();

        LoginOperation loginOperation = new LoginOperation(passwordHasher, userReader, employeeReader);
        RegisterUserOperation registerUserOperation = new RegisterUserOperation(employeeReader, userWriter, passwordHasher, userReader);

        new WebService("auth_service_v1", id, host, port, consul, app -> {
            new LoginEndPoint(loginOperation, gson).execute(app);
            new RegisterEndPoint(registerUserOperation, gson).execute(app);
        }).start();
    }

    private static void seedIfEmpty(UserReader reader, UserWriter writer) throws IOException {
        if (!reader.findAll().isEmpty()) return;
        writer.write(List.of(
                new User("admin", "8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918", "ADMIN"),
                new User("emp-test", "9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08", "EMPLOYEE"),
                new User("emp-test2", "03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4", "EMPLOYEE")
        ));
    }

    private static File resolveUsersDb() {
        File dir = new File("backend/auth-service");
        if (dir.exists()) return new File(dir, "users.db");

        dir = new File("auth-service");
        if (dir.exists()) return new File(dir, "users.db");

        return new File("users.db");
    }
}
