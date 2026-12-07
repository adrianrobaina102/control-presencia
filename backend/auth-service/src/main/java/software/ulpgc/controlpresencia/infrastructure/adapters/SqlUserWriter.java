package software.ulpgc.controlpresencia.infrastructure.adapters;

import software.ulpgc.controlpresencia.architecture.model.User;
import software.ulpgc.controlpresencia.architecture.ports.UserWriter;

import java.sql.*;
import java.util.List;

public class SqlUserWriter implements UserWriter {
    private final Connection connection;
    private final SqlDialect dialect;
    private final Statement statement;
    private final PreparedStatement addUser;

    public SqlUserWriter(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        this.statement = connection.createStatement();
        this.statement.execute("PRAGMA busy_timeout=5000");
        this.statement.execute("PRAGMA journal_mode=WAL");
        this.statement.execute(dialect.createTableUsers());
        this.connection.setAutoCommit(false);
        this.addUser = connection.prepareStatement(dialect.addUser());
    }

    @Override
    public void write(List<User> users) {
        try {
            statement.execute(dialect.clearUsers());
            for (User user : users) {
                save(user);
            }
            connection.commit();
        } catch (SQLException e) {
            rollback();
            throw new RuntimeException(e);
        }
    }

    private void save(User user) throws SQLException {
        addUser.setString(1, user.id());
        addUser.setString(2, user.passwordHash());
        addUser.setString(3, user.role());
        addUser.executeUpdate();
    }

    private void rollback() {
        try {
            connection.rollback();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void close() throws Exception {
        try {
            addUser.close();
            statement.close();
            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public interface SqlDialect {
        String createTableUsers();
        String clearUsers();
        String addUser();
    }
}
