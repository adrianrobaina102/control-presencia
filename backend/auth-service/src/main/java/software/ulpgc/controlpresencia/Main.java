package software.ulpgc.controlpresencia;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;
import software.ulpgc.controlpresencia.architecture.ports.PasswordHasher;
import software.ulpgc.controlpresencia.architecture.ports.UserReader;
import software.ulpgc.controlpresencia.architecture.ports.UserWriter;
import software.ulpgc.controlpresencia.architecture.usecases.LoginUseCase;
import software.ulpgc.controlpresencia.architecture.usecases.RegisterUserUseCase;
import software.ulpgc.controlpresencia.infrastructure.adapters.HttpEmployeeReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.JsonFileUserWriter;
import software.ulpgc.controlpresencia.infrastructure.adapters.JsonUserReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.LoginEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.RegisterEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.Sha256PasswordHasher;
import software.ulpgc.controlpresencia.infrastructure.adapters.WebService;

import java.io.File;
import java.net.http.HttpClient;

public class Main {
    public static void main(String[] args) {
        String id = args.length > 0 ? args[0] : "as1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7078;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";
        String gatewayUrl = args.length > 4 ? args[4] : "http://localhost:8080/api/v1";

        File file = resolveUsersFile();
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        HttpClient httpClient = HttpClient.newHttpClient();

        UserReader userReader = new JsonUserReader(file, gson);
        UserWriter userWriter = new JsonFileUserWriter(file, gson);
        EmployeeReader employeeReader = new HttpEmployeeReader(httpClient, gatewayUrl + "/employee_service", gson);
        PasswordHasher passwordHasher = new Sha256PasswordHasher();

        LoginUseCase loginUseCase = new LoginUseCase(passwordHasher, userReader, employeeReader);
        RegisterUserUseCase registerUserUseCase = new RegisterUserUseCase(employeeReader, userWriter, passwordHasher, userReader);

        new WebService("auth_service_v1", id, host, port, consul, app -> {
            new LoginEndPoint(loginUseCase, gson).execute(app);
            new RegisterEndPoint(registerUserUseCase, gson).execute(app);
        }).start();
    }

    private static File resolveUsersFile() {
        File file = new File("backend/auth-service/users.json");
        if (file.exists()) return file;

        file = new File("auth-service/users.json");
        if (file.exists()) return file;

        return new File("users.json");
    }
}
