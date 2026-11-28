package software.ulpgc.controlpresencia;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.javalin.Javalin;
import software.ulpgc.controlpresencia.architecture.ports.BuildingReader;
import software.ulpgc.controlpresencia.architecture.ports.BuildingWriter;
import software.ulpgc.controlpresencia.architecture.usecases.CreateBuildingUseCase;
import software.ulpgc.controlpresencia.architecture.usecases.DeleteBuildingUseCase;
import software.ulpgc.controlpresencia.architecture.usecases.UpdateBuildingUseCase;
import software.ulpgc.controlpresencia.infrastructure.adapters.CreateBuildingEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.DeleteBuildingEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.JsonBuildingReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.JsonFileBuildingWriter;
import software.ulpgc.controlpresencia.infrastructure.adapters.UpdateBuildingEndPoint;

import java.io.File;

public class Main {
    public static void main(String[] args) {
        File file = resolveBuildingsFile();

        Gson gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();

        BuildingReader reader = new JsonBuildingReader(file, gson);
        BuildingWriter writer = new JsonFileBuildingWriter(file, gson);
        CreateBuildingUseCase createBuildingUseCase = new CreateBuildingUseCase(writer, reader);
        UpdateBuildingUseCase updateBuildingUseCase = new UpdateBuildingUseCase(writer, reader);
        DeleteBuildingUseCase deleteBuildingUseCase = new DeleteBuildingUseCase(writer, reader);

        Javalin app = Javalin.create(cfg -> cfg.bundledPlugins.enableCors(cors -> cors.addRule(it -> it.anyHost())));
        new CreateBuildingEndPoint(gson, createBuildingUseCase).execute(app);
        new UpdateBuildingEndPoint(gson, updateBuildingUseCase).execute(app);
        new DeleteBuildingEndPoint(gson, deleteBuildingUseCase).execute(app);
        app.start(7077);

        System.out.println("Building-admin activo en http://localhost:7077");
        System.out.println("-> Crear edificio:      POST   http://localhost:7077/buildings");
        System.out.println("-> Actualizar edificio: PUT    http://localhost:7077/buildings/{id}");
        System.out.println("-> Eliminar edificio:   DELETE http://localhost:7077/buildings/{id}");

        Runtime.getRuntime().addShutdownHook(new Thread(app::stop));
    }

    private static File resolveBuildingsFile() {
        File file = new File("backend/building-service/buildings.json");
        if (file.exists()) return file;

        file = new File("building-service/buildings.json");
        if (file.exists()) return file;

        return new File("buildings.json");
    }
}
