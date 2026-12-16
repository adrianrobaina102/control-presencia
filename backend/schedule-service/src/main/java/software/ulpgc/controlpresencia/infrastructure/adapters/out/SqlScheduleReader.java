package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleReader;

import java.sql.*;
import java.util.List;
import java.util.Optional;

public class SqlScheduleReader implements ScheduleReader {
    private final Connection connection;
    private final SqlDialect dialect;
    private final Statement statement;
    private final PreparedStatement loadByIdStatement;

    public SqlScheduleReader(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        this.statement = connection.createStatement();
        this.statement.execute("PRAGMA busy_timeout=5000");
        this.loadByIdStatement = connection.prepareStatement(dialect.getById());
    }

    @Override
    public synchronized Optional<Schedule> get(String id) {
        try {
            loadByIdStatement.setString(1, id);
            try (ResultSet rs = loadByIdStatement.executeQuery()) {
                return rs.next() ? Optional.of(ScheduleSqlMapper.read(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public synchronized List<Schedule> getAll() {
        try (ResultSet rs = statement.executeQuery(dialect.getAll())) {
            return ScheduleSqlMapper.readAll(rs);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void close() throws Exception {
        loadByIdStatement.close();
        statement.close();
        connection.close();
    }

    public interface SqlDialect {
        String getById();
        String getAll();
    }
}
