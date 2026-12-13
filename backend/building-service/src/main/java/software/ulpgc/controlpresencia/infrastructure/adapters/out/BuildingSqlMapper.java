package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.model.Organization;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class BuildingSqlMapper {
    private BuildingSqlMapper() {}

    public static List<Building> readAll(ResultSet rs) throws SQLException {
        List<Building> buildings = new ArrayList<>();
        while (rs.next()) buildings.add(read(rs));
        return buildings;
    }

    public static Building read(ResultSet rs) throws SQLException {
        return new Building(
                rs.getString(1),
                rs.getString(2),
                rs.getString(3),
                new Organization(rs.getString(5), rs.getString(6), rs.getString(7)),
                rs.getBoolean(4)
        );
    }
}
