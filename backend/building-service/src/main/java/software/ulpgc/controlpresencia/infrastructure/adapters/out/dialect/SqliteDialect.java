package software.ulpgc.controlpresencia.infrastructure.adapters.out.dialect;

import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqliteBuildingReader;

public class SqliteDialect implements SqliteBuildingReader.SqlDialect {

    private static final String BASE_QUERY = """
            SELECT id, name, address, active, org_id, org_name, org_tax_id
            FROM buildings
            """;

    private static final String BY_ID_QUERY = BASE_QUERY + " WHERE id = ?";

    @Override
    public String getAll() {
        return BASE_QUERY;
    }

    @Override
    public String getById() {
        return BY_ID_QUERY;
    }
}
