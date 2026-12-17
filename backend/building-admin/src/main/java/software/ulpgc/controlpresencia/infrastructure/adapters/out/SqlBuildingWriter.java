package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.ports.BuildingWriter;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class SqlBuildingWriter implements BuildingWriter {
    private final Connection connection;
    private final SqlBuildingWriter.SqlDialect dialect;
    private final Statement statement;

    public SqlBuildingWriter(Connection connection, SqlBuildingWriter.SqlDialect dialect, Statement statement) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        this.statement = statement;
        this.statement.execute("PRAGMA busy_timeout=5000");
        if (this.connection.getAutoCommit()) {
            this.statement.execute("PRAGMA journal_mode=WAL");
            this.statement.execute(dialect.createTableBuildings());
            this.connection.setAutoCommit(false);
        } else {
            this.statement.execute(dialect.createTableBuildings());
            this.connection.commit();
        }
    }

    @Override
    public synchronized void write(List<Building> buildings) {
        try (PreparedStatement ps = connection.prepareStatement(dialect.addBuilding())) {
            statement.executeUpdate(dialect.clearBuildings());
            for (Building building : buildings) {
                BuildingSqlMapper.bind(ps, building);
                ps.executeUpdate();
            }
            connection.commit();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void close() throws Exception {
        try {
            statement.close();
            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public interface SqlDialect {
        String addBuilding();
        String clearBuildings();
        String createTableBuildings();
    }
}
