package software.ulpgc.controlpresencia;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.javalin.Javalin;
import software.ulpgc.controlpresencia.architecture.ports.BuildingReader;
import software.ulpgc.controlpresencia.architecture.usecases.GetBuildingUseCase;
import software.ulpgc.controlpresencia.architecture.usecases.ListBuildingsUseCase;
import software.ulpgc.controlpresencia.infrastructure.adapters.GetBuildingEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.JsonBuildingReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.ListBuildingsEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.WebService;

import java.io.File;

public class Main {
    public static void main(String[] args) {
        String id = args.length > 0 ? args[0] : "bs1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7073;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";

        File file = resolveBuildingsFile();
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        BuildingReader reader = new JsonBuildingReader(file, gson);
        GetBuildingUseCase getBuildingUseCase = new GetBuildingUseCase(reader);
        ListBuildingsUseCase listBuildingsUseCase = new ListBuildingsUseCase(reader);

        new WebService("building_service_v1", id, host, port, consul, app -> {
            new GetBuildingEndPoint(getBuildingUseCase, gson).execute(app);
            new ListBuildingsEndPoint(listBuildingsUseCase, gson).execute(app);
        }).start();
    }

    private static File resolveBuildingsFile() {
        File file = new File("backend/building-service/buildings.json");
        if (file.exists()) return file;

        file = new File("building-service/buildings.json");
        if (file.exists()) return file;

        return new File("buildings.json");
    }
}
