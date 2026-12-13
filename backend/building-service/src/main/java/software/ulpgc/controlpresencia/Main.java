package software.ulpgc.controlpresencia;

import software.ulpgc.controlpresencia.infrastructure.adapters.out.dialect.SqliteDialect;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import software.ulpgc.controlpresencia.architecture.ports.BuildingReader;
import software.ulpgc.controlpresencia.architecture.operations.GetBuildingOperation;
import software.ulpgc.controlpresencia.architecture.operations.ListBuildingsOperation;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.GetBuildingEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.ListBuildingsEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqliteBuildingReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.WebService;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws SQLException {
        String id = args.length > 0 ? args[0] : "bs1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7073;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";

        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + resolveBuildingsDb().getAbsolutePath());
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        BuildingReader reader = new SqliteBuildingReader(connection, new SqliteDialect());
        GetBuildingOperation getBuildingOperation = new GetBuildingOperation(reader);
        ListBuildingsOperation listBuildingsOperation = new ListBuildingsOperation(reader);

        new WebService("building_service_v1", id, host, port, consul, app -> {
            new GetBuildingEndPoint(getBuildingOperation, gson).execute(app);
            new ListBuildingsEndPoint(listBuildingsOperation, gson).execute(app);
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
