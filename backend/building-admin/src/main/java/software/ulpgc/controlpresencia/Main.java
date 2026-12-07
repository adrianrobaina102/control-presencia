package software.ulpgc.controlpresencia;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.model.Organization;
import software.ulpgc.controlpresencia.architecture.ports.BuildingReader;
import software.ulpgc.controlpresencia.architecture.ports.BuildingWriter;
import software.ulpgc.controlpresencia.architecture.usecases.CreateBuildingUseCase;
import software.ulpgc.controlpresencia.architecture.usecases.DeleteBuildingUseCase;
import software.ulpgc.controlpresencia.architecture.usecases.UpdateBuildingUseCase;
import software.ulpgc.controlpresencia.infrastructure.adapters.*;
import software.ulpgc.controlpresencia.infrastructure.dialect.SqliteDialect;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

public class Main {
    public static void main(String[] args) throws SQLException {
        String id = args.length > 0 ? args[0] : "ba1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7077;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";

        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + resolveBuildingsDb().getAbsolutePath());
        connection.setAutoCommit(false);
        SqliteDialect dialect = new SqliteDialect();
        BuildingWriter writer = new SqlBuildingWriter(connection, dialect, connection.createStatement());
        BuildingReader reader = new SqlBuildingReader(connection, dialect);
        seedIfEmpty(reader, writer);
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        var create = new CreateBuildingUseCase(writer, reader);
        var update = new UpdateBuildingUseCase(writer, reader);
        var delete = new DeleteBuildingUseCase(writer, reader);

        new WebService("building_admin_v1", id, host, port, consul, app -> {
            new CreateBuildingEndPoint(gson, create).execute(app);
            new UpdateBuildingEndPoint(gson, update).execute(app);
            new DeleteBuildingEndPoint(gson, delete).execute(app);
        }).start();
    }

    private static void seedIfEmpty(BuildingReader reader, BuildingWriter writer) {
        if (!reader.getAll().isEmpty()) return;
        Organization org = new Organization("org-01", "Servicios Globales Canarios S.L.", "B-35123456");
        writer.write(List.of(
                new Building("bld-01", "Sede Central - Oficina Tecnologica", "Calle Mayor de Triana 12, Las Palmas de Gran Canaria", org, true),
                new Building("bld-02", "Tienda Triana - Zona Comercial", "Calle Triana 88, Las Palmas de Gran Canaria", org, true),
                new Building("bld-03", "Hospital Insular - Area de Urgencias", "Avenida Maritima del Sur s/n, Las Palmas de Gran Canaria", org, true)
        ));
    }

    private static File resolveBuildingsDb() {
        File dir = new File("backend/building-service");
        if (dir.exists()) return new File(dir, "buildings.db");

        dir = new File("building-service");
        if (dir.exists()) return new File(dir, "buildings.db");

        return new File("buildings.db");
    }
}
