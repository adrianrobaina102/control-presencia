package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import software.ulpgc.controlpresencia.architecture.model.TrackingInfo;
import software.ulpgc.controlpresencia.architecture.ports.out.EventReader;
import software.ulpgc.controlpresencia.architecture.ports.out.EventWriter;

import java.sql.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class SqlDatamartEventStore implements EventReader, EventWriter {
    private final Connection connection;
    private final SqlDialect dialect;

    public SqlDatamartEventStore(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA journal_mode=WAL;");
            st.execute("PRAGMA busy_timeout=5000;");
            st.execute(dialect.createTable());
            st.execute(dialect.createIndex());
        }
    }

    @Override
    public synchronized void save(TrackingInfo event) {
        String eventDate = LocalDate.ofInstant(event.ts(), ZoneId.systemDefault()).toString();
        try (PreparedStatement ps = connection.prepareStatement(dialect.insert())) {
            ps.setString(1, event.ts().toString());
            ps.setString(2, event.employeeId());
            ps.setString(3, event.place());
            ps.setString(4, event.type().name());
            ps.setString(5, eventDate);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public synchronized boolean isEmpty() {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(dialect.isEmpty())) {
            return !rs.next();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public synchronized CompletableFuture<List<TrackingInfo>> getEvents(String employeeId, LocalDate date) {
        try (PreparedStatement ps = connection.prepareStatement(dialect.selectByEmployeeAndDate())) {
            ps.setString(1, employeeId);
            ps.setString(2, date.toString());
            try (ResultSet rs = ps.executeQuery()) {
                return CompletableFuture.completedFuture(DatamartSqlMapper.readAll(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public interface SqlDialect {
        String createTable();
        String createIndex();
        String insert();
        String isEmpty();
        String selectByEmployeeAndDate();
    }
}
