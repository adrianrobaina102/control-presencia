package software.ulpgc.controlpresencia.infrastructure.adapters;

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
    private final PreparedStatement addBuildingStatement;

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
        this.addBuildingStatement = this.connection.prepareStatement(dialect.addBuilding());
    }

    @Override
    public void write(List<Building> buildings) {
        try {
            statement.executeUpdate(dialect.clearBuildings());
            for (Building building : buildings)
                save(building);
            connection.commit();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void save(Building building) throws SQLException {
        addBuildingStatement.setString(1, building.id());
        addBuildingStatement.setString(2, building.name());
        addBuildingStatement.setString(3, building.address());
        addBuildingStatement.setString(4, building.organization().id());
        addBuildingStatement.setString(5, building.organization().name());
        addBuildingStatement.setString(6, building.organization().taxId());
        addBuildingStatement.setBoolean(7, building.active());
        addBuildingStatement.executeUpdate();
    }

    @Override
    public void close() throws Exception {
        try {
            addBuildingStatement.close();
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
