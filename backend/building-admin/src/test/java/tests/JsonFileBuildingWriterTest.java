package tests;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.model.Organization;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlBuildingReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlBuildingWriter;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.dialect.SqliteDialect;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class JsonFileBuildingWriterTest {

    @TempDir
    Path tempDir;

    @Test
    public void should_write_and_read_buildings_in_sqlite() throws Exception {
        Path dbFile = tempDir.resolve("buildings.db");
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile)) {
            connection.setAutoCommit(false);
            SqliteDialect dialect = new SqliteDialect();
            SqlBuildingWriter writer = new SqlBuildingWriter(connection, dialect, connection.createStatement());
            SqlBuildingReader reader = new SqlBuildingReader(connection, dialect);

            Building b1 = new Building("bld-01", "Sede Central", "Calle Mayor 12",
                    new Organization("org-01", "Servicios Globales Canarios S.L.", "B-35123456"), true);
            Building b2 = new Building("bld-02", "Tienda Triana", "Calle Triana 88",
                    new Organization("org-01", "Servicios Globales Canarios S.L.", "B-35123456"), true);

            writer.write(List.of(b1, b2));
            assertThat(reader.getAll()).containsExactly(b1, b2);

            writer.write(List.of(b2));
            assertThat(reader.getAll()).containsExactly(b2);
        }
    }
}
