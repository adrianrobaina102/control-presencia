package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import software.ulpgc.controlpresencia.architecture.model.User;
import software.ulpgc.controlpresencia.architecture.ports.UserWriter;

import java.sql.*;
import java.util.List;

public class SqlUserWriter implements UserWriter {
    private final Connection connection;
    private final SqlDialect dialect;

    public SqlUserWriter(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA busy_timeout=5000");
            st.execute("PRAGMA journal_mode=WAL");
            st.execute(dialect.createTableUsers());
        }
        this.connection.setAutoCommit(false);
    }

    @Override
    public synchronized void write(List<User> users) {
        try (Statement st = connection.createStatement();
             PreparedStatement ps = connection.prepareStatement(dialect.addUser())) {
            st.execute(dialect.clearUsers());
            for (User user : users) {
                UserSqlMapper.bind(ps, user);
                ps.executeUpdate();
            }
            connection.commit();
        } catch (SQLException e) {
            rollback();
            throw new RuntimeException(e);
        }
    }

    private void rollback() {
        try { connection.rollback(); } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public void close() throws Exception {
        connection.close();
    }

    public interface SqlDialect {
        String createTableUsers();
        String clearUsers();
        String addUser();
    }
}
