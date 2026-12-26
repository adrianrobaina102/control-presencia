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

    public SqlBuildingWriter(Connection connection, SqlBuildingWriter.SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA busy_timeout=5000");
            if (this.connection.getAutoCommit()) {
                st.execute("PRAGMA journal_mode=WAL");
                st.execute(dialect.createTableBuildings());
                this.connection.setAutoCommit(false);
            } else {
                st.execute(dialect.createTableBuildings());
                this.connection.commit();
            }
        }
    }

    @Override
    public synchronized void write(List<Building> buildings) {
        try (Statement st = connection.createStatement();
             PreparedStatement ps = connection.prepareStatement(dialect.addBuilding())) {
            st.executeUpdate(dialect.clearBuildings());
            for (Building building : buildings) {
                BuildingSqlMapper.bind(ps, building);
                ps.executeUpdate();
            }
            connection.commit();
        } catch (Exception e) {
            rollback();
            throw new RuntimeException(e);
        }
    }

    private void rollback() {
        try { connection.rollback(); } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public void close() throws Exception {
        connection.close();
    }
    public interface SqlDialect {
        String addBuilding();
        String clearBuildings();
        String createTableBuildings();
    }
}
