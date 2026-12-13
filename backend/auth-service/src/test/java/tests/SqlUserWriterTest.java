package tests;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.controlpresencia.architecture.model.User;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlUserReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlUserWriter;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.dialect.SqliteDialect;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class SqlUserWriterTest {

    @TempDir
    Path tempDir;

    @Test
    public void should_write_and_read_users_from_database() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + tempDir.resolve("users.db").toAbsolutePath())) {
            SqliteDialect dialect = new SqliteDialect();
            try (SqlUserWriter writer = new SqlUserWriter(connection, dialect);
                 SqlUserReader reader = new SqlUserReader(connection, dialect)) {

                User admin = new User("admin", "hash1", "ADMIN");
                User emp = new User("emp-01", "hash2", "EMPLOYEE");
                writer.write(List.of(admin, emp));

                assertThat(reader.findAll()).containsExactly(admin, emp);
                assertThat(reader.findById("emp-01")).contains(emp);
                assertThat(reader.findById("missing")).isEmpty();
            }
        }
    }

    @Test
    public void should_replace_existing_users_on_subsequent_write() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + tempDir.resolve("users.db").toAbsolutePath())) {
            SqliteDialect dialect = new SqliteDialect();
            try (SqlUserWriter writer = new SqlUserWriter(connection, dialect);
                 SqlUserReader reader = new SqlUserReader(connection, dialect)) {

                writer.write(List.of(new User("admin", "hash1", "ADMIN"), new User("emp-01", "hash2", "EMPLOYEE")));

                User updated = new User("admin", "new-hash", "ADMIN");
                writer.write(List.of(updated));

                assertThat(reader.findAll()).containsExactly(updated);
            }
        }
    }
}
