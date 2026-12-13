package tests;

import software.ulpgc.controlpresencia.infrastructure.adapters.out.dialect.SqliteDialect;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.model.Organization;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqliteBuildingReader;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class JsonBuildingReaderTest {

    @TempDir
    Path tempDir;

    @Test
    public void should_read_buildings_from_sqlite() throws Exception {
        Path dbFile = tempDir.resolve("buildings.db");
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile)) {
            seedTable(connection);
            SqliteBuildingReader reader = new SqliteBuildingReader(connection, new SqliteDialect());
            List<Building> buildings = reader.getAll();

            assertThat(buildings).hasSize(2);
            assertThat(buildings.getFirst().id()).isEqualTo("bld-01");
            assertThat(buildings.getFirst().name()).isEqualTo("Sede Central");
            assertThat(buildings.getFirst().organization().taxId()).isEqualTo("B-35123456");
            assertThat(buildings.getFirst().active()).isTrue();
        }
    }

    @Test
    public void should_find_building_by_id() throws Exception {
        Path dbFile = tempDir.resolve("buildings.db");
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile)) {
            seedTable(connection);
            SqliteBuildingReader reader = new SqliteBuildingReader(connection, new SqliteDialect());

            Optional<Building> bld = reader.get("bld-02");
            assertThat(bld).isPresent();
            assertThat(bld.get().name()).isEqualTo("Tienda Triana");
            assertThat(reader.get("bld-99")).isEmpty();
        }
    }

    private void seedTable(Connection connection) throws Exception {
        try (Statement st = connection.createStatement()) {
            st.execute("""
                    CREATE TABLE IF NOT EXISTS buildings (
                        id TEXT PRIMARY KEY,
                        name TEXT NOT NULL,
                        address TEXT NOT NULL,
                        org_id TEXT NOT NULL,
                        org_name TEXT NOT NULL,
                        org_tax_id TEXT NOT NULL,
                        active INTEGER NOT NULL
                    )
                    """);
            st.execute("""
                    INSERT INTO buildings (id, name, address, org_id, org_name, org_tax_id, active) VALUES
                    ('bld-01', 'Sede Central', 'Calle Mayor 12', 'org-01', 'Servicios Globales Canarios S.L.', 'B-35123456', 1),
                    ('bld-02', 'Tienda Triana', 'Calle Triana 88', 'org-01', 'Servicios Globales Canarios S.L.', 'B-35123456', 1)
                    """);
        }
    }
}
