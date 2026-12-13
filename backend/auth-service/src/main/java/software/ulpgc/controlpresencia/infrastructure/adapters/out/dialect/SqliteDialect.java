package software.ulpgc.controlpresencia.infrastructure.adapters.out.dialect;

import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlUserReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlUserWriter;

public class SqliteDialect implements SqlUserReader.SqlDialect, SqlUserWriter.SqlDialect {

    private static final String BASE_QUERY = """
            SELECT id, password_hash, role
            FROM users
            """;

    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS users (
                id TEXT PRIMARY KEY,
                password_hash TEXT NOT NULL,
                role TEXT NOT NULL
            )
            """;

    private static final String CLEAR_TABLE = "DELETE FROM users";

    private static final String INSERT_USER = """
            INSERT INTO users (id, password_hash, role)
            VALUES (?, ?, ?)
            """;

    @Override
    public String getById() {
        return BASE_QUERY + " WHERE id = ?";
    }

    @Override
    public String getAll() {
        return BASE_QUERY;
    }

    @Override
    public String createTableUsers() {
        return CREATE_TABLE;
    }

    @Override
    public String clearUsers() {
        return CLEAR_TABLE;
    }

    @Override
    public String addUser() {
        return INSERT_USER;
    }
}
