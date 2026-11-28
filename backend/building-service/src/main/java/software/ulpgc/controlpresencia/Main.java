package software.ulpgc.controlpresencia;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.javalin.Javalin;
import software.ulpgc.controlpresencia.architecture.ports.BuildingReader;
import software.ulpgc.controlpresencia.architecture.ports.BuildingWriter;
import software.ulpgc.controlpresencia.architecture.usecases.*;
import software.ulpgc.controlpresencia.infrastructure.adapters.*;

import java.io.File;

public class Main {
    public static void main(String[] args) {
        File file = resolveBuildingsFile();

        Gson gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();

        BuildingReader reader = new JsonBuildingReader(file, gson);
        BuildingWriter writer = new JsonFileBuildingWriter(file, gson);
        GetBuildingUseCase getBuildingUseCase = new GetBuildingUseCase(reader);
        ListBuildingsUseCase listBuildingsUseCase = new ListBuildingsUseCase(reader);
        CreateBuildingUseCase createBuildingUseCase = new CreateBuildingUseCase(writer, reader);
        UpdateBuildingUseCase updateBuildingUseCase = new UpdateBuildingUseCase(writer, reader);
        DeleteBuildingUseCase deleteBuildingUseCase = new DeleteBuildingUseCase(writer, reader);

        Javalin app = Javalin.create(cfg -> cfg.bundledPlugins.enableCors(cors -> cors.addRule(it -> it.anyHost())));
        new GetBuildingEndPoint(getBuildingUseCase, gson).execute(app);
        new ListBuildingsEndPoint(listBuildingsUseCase, gson).execute(app);
        new CreateBuildingEndPoint(gson, createBuildingUseCase).execute(app);
        new UpdateBuildingEndPoint(gson, updateBuildingUseCase).execute(app);
        new DeleteBuildingEndPoint(gson, deleteBuildingUseCase).execute(app);
        app.start(7073);

        System.out.println("Building-service activo en http://localhost:7073");
        System.out.println("-> Listar edificios: http://localhost:7073/buildings");
        System.out.println("-> Consultar edificio: http://localhost:7073/buildings?id=bld-01");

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
