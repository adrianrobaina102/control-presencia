package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import software.ulpgc.controlpresencia.architecture.model.TrackingInfo;
import software.ulpgc.controlpresencia.architecture.model.TrackingType;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public final class DatamartSqlMapper {
    private DatamartSqlMapper() {}

    public static List<TrackingInfo> readAll(ResultSet rs) throws SQLException {
        List<TrackingInfo> events = new ArrayList<>();
        while (rs.next()) events.add(read(rs));
        return events;
    }

    public static TrackingInfo read(ResultSet rs) throws SQLException {
        return new TrackingInfo(
                Instant.parse(rs.getString(1)),
                rs.getString(2),
                rs.getString(3),
                TrackingType.valueOf(rs.getString(4))
        );
    }
}
