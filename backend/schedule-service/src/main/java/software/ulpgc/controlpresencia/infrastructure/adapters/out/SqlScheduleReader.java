package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleReader;

import java.sql.*;
import java.util.List;
import java.util.Optional;

public class SqlScheduleReader implements ScheduleReader {
    private final Connection connection;
    private final SqlDialect dialect;

    public SqlScheduleReader(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA busy_timeout=5000");
        }
    }

    @Override
    public synchronized Optional<Schedule> get(String id) {
        try (PreparedStatement ps = connection.prepareStatement(dialect.getById())) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(ScheduleSqlMapper.read(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public synchronized List<Schedule> getAll() {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(dialect.getAll())) {
            return ScheduleSqlMapper.readAll(rs);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void close() throws Exception {
        connection.close();
    }

    public interface SqlDialect {
        String getById();
        String getAll();
    }
}
