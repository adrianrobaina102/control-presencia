package software.ulpgc.controlpresencia.infrastructure.adapters.out.dialect;

import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlBuildingReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlBuildingWriter;

public class SqliteDialect implements SqlBuildingReader.SqlDialect, SqlBuildingWriter.SqlDialect {

    private static final String CREATE_TABLE_BUILDINGS = """
            CREATE TABLE IF NOT EXISTS buildings (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                address TEXT NOT NULL,
                org_id TEXT NOT NULL,
                org_name TEXT NOT NULL,
                org_tax_id TEXT NOT NULL,
                active INTEGER NOT NULL
            )
            """;

    private static final String BASE_QUERY = """
            SELECT id, name, address, active, org_id, org_name, org_tax_id
            FROM buildings
            """;

    private static final String GET_BY_ID = BASE_QUERY + " WHERE id = ?";

    private static final String CLEAR_BUILDINGS = "DELETE FROM buildings";

    private static final String ADD_BUILDING = """
            INSERT INTO buildings (id, name, address, org_id, org_name, org_tax_id, active)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

    @Override
    public String getAll() {
        return BASE_QUERY;
    }

    @Override
    public String getById() {
        return GET_BY_ID;
    }

    @Override
    public String addBuilding() {
        return ADD_BUILDING;
    }

    @Override
    public String clearBuildings() {
        return CLEAR_BUILDINGS;
    }

    @Override
    public String createTableBuildings() {
        return CREATE_TABLE_BUILDINGS;
    }
}
