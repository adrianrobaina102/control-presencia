package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.model.Organization;

import java.sql.PreparedStatement;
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

    public static void bind(PreparedStatement ps, Building building) throws SQLException {
        ps.setString(1, building.id());
        ps.setString(2, building.name());
        ps.setString(3, building.address());
        ps.setString(4, building.organization().id());
        ps.setString(5, building.organization().name());
        ps.setString(6, building.organization().taxId());
        ps.setBoolean(7, building.active());
    }
}
