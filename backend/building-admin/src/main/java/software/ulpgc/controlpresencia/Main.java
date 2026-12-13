package software.ulpgc.controlpresencia;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.model.Organization;
import software.ulpgc.controlpresencia.architecture.ports.BuildingReader;
import software.ulpgc.controlpresencia.architecture.ports.BuildingWriter;
import software.ulpgc.controlpresencia.architecture.operations.CreateBuildingOperation;
import software.ulpgc.controlpresencia.architecture.operations.DeleteBuildingOperation;
import software.ulpgc.controlpresencia.architecture.operations.UpdateBuildingOperation;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.*;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.*;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.dialect.SqliteDialect;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws SQLException {
        String id = args.length > 0 ? args[0] : "ba1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7077;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";

        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + resolveBuildingsDb().getAbsolutePath());
        SqliteDialect dialect = new SqliteDialect();
        BuildingWriter writer = new SqlBuildingWriter(connection, dialect, connection.createStatement());
        BuildingReader reader = new SqlBuildingReader(connection, dialect);
        DatabaseSeeder.seedIfEmpty(reader, writer);
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        var create = new CreateBuildingOperation(writer, reader);
        var update = new UpdateBuildingOperation(writer, reader);
        var delete = new DeleteBuildingOperation(writer, reader);

        new WebService("building_admin_v1", id, host, port, consul, app -> {
            new CreateBuildingEndPoint(gson, create).execute(app);
            new UpdateBuildingEndPoint(gson, update).execute(app);
            new DeleteBuildingEndPoint(gson, delete).execute(app);
        }).start();
    }

    private static File resolveBuildingsDb() {
        File dir = new File("backend/building-service");
        if (dir.exists()) return new File(dir, "buildings.db");

        dir = new File("building-service");
        if (dir.exists()) return new File(dir, "buildings.db");

        return new File("buildings.db");
    }
}
