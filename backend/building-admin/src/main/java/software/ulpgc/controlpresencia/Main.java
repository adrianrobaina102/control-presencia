package software.ulpgc.controlpresencia;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.javalin.Javalin;
import software.ulpgc.controlpresencia.architecture.ports.BuildingReader;
import software.ulpgc.controlpresencia.architecture.ports.BuildingWriter;
import software.ulpgc.controlpresencia.architecture.usecases.CreateBuildingUseCase;
import software.ulpgc.controlpresencia.architecture.usecases.DeleteBuildingUseCase;
import software.ulpgc.controlpresencia.architecture.usecases.UpdateBuildingUseCase;
import software.ulpgc.controlpresencia.infrastructure.adapters.*;

import java.io.File;

public class Main {
    public static void main(String[] args) {
        String id = args.length > 0 ? args[0] : "ba1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7077;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";

        File file = resolveBuildingsFile();
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        BuildingReader reader = new JsonBuildingReader(file, gson);
        BuildingWriter writer = new JsonFileBuildingWriter(file, gson);

        var create = new CreateBuildingUseCase(writer, reader);
        var update = new UpdateBuildingUseCase(writer, reader);
        var delete = new DeleteBuildingUseCase(writer, reader);

        new WebService("building_admin_v1", id, host, port, consul, app -> {
            new CreateBuildingEndPoint(gson, create).execute(app);
            new UpdateBuildingEndPoint(gson, update).execute(app);
            new DeleteBuildingEndPoint(gson, delete).execute(app);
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
