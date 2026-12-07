package software.ulpgc.controlpresencia.infrastructure.adapters;

import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.model.Organization;
import software.ulpgc.controlpresencia.architecture.ports.BuildingReader;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqlBuildingReader implements BuildingReader
{
    private final Connection connection;
    private final SqlBuildingReader.SqlDialect dialect;
    private final Statement statement;
    private final PreparedStatement loadByIdStatement;

    public SqlBuildingReader(Connection connection, SqlBuildingReader.SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        this.statement = connection.createStatement();
        this.statement.execute("PRAGMA busy_timeout=5000");
        this.loadByIdStatement = connection.prepareStatement(dialect.getById());
    }

    @Override
    public List<Building> getAll() {
        try (ResultSet resultSet = this.statement.executeQuery(dialect.getAll())) {
            return load(resultSet);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private List<Building> load(ResultSet resultSet) throws SQLException {
        List<Building> buildings = new ArrayList<>();
        while (resultSet.next())
        {
            buildings.add(readBuilding(resultSet));
        }
        return buildings;
    }

    private Building readBuilding(ResultSet resultSet) throws SQLException {
        return new Building(
                resultSet.getString(1),
                resultSet.getString(2),
                resultSet.getString(3),
                new Organization(
                        resultSet.getString(5),
                        resultSet.getString(6),
                        resultSet.getString(7)
                ),
                resultSet.getBoolean(4)
        );
    }



    @Override
    public Optional<Building> get(String id) {
        try {
            loadByIdStatement.setString(1, id);
            try (ResultSet resultSet = loadByIdStatement.executeQuery())
            {
                return resultSet.next() ?  Optional.of(readBuilding(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void close() throws Exception {
        try {
            loadByIdStatement.close();
            statement.close();
            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public interface SqlDialect {
        String getAll();
        String getById();
    }

}
