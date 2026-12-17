package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import software.ulpgc.controlpresencia.architecture.model.User;
import software.ulpgc.controlpresencia.architecture.ports.UserReader;

import java.sql.*;
import java.util.List;
import java.util.Optional;

public class SqlUserReader implements UserReader {
    private final Connection connection;
    private final SqlDialect dialect;

    public SqlUserReader(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA busy_timeout=5000");
        }
    }

    @Override
    public synchronized Optional<User> findById(String id) {
        try (PreparedStatement ps = connection.prepareStatement(dialect.getById())) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(UserSqlMapper.read(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public synchronized List<User> findAll() {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(dialect.getAll())) {
            return UserSqlMapper.readAll(rs);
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
