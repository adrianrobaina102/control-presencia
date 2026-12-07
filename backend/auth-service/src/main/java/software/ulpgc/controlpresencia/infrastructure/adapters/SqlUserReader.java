package software.ulpgc.controlpresencia.infrastructure.adapters;

import software.ulpgc.controlpresencia.architecture.model.User;
import software.ulpgc.controlpresencia.architecture.ports.UserReader;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqlUserReader implements UserReader {
    private final Connection connection;
    private final SqlDialect dialect;
    private final Statement statement;
    private final PreparedStatement loadByIdStatement;

    public SqlUserReader(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        this.statement = connection.createStatement();
        this.statement.execute("PRAGMA busy_timeout=5000");
        this.loadByIdStatement = connection.prepareStatement(dialect.getById());
    }

    @Override
    public Optional<User> findById(String id) {
        try {
            loadByIdStatement.setString(1, id);
            try (ResultSet rs = loadByIdStatement.executeQuery()) {
                return rs.next() ? Optional.of(readUser(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<User> findAll() {
        try (ResultSet resultSet = statement.executeQuery(dialect.getAll())) {
            return load(resultSet);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private List<User> load(ResultSet resultSet) throws SQLException {
        List<User> users = new ArrayList<>();
        while (resultSet.next()) {
            users.add(readUser(resultSet));
        }
        return users;
    }

    private User readUser(ResultSet resultSet) throws SQLException {
        return new User(
                resultSet.getString(1),
                resultSet.getString(2),
                resultSet.getString(3)
        );
    }

    @Override
    public void close() throws Exception {
        try {
            loadByIdStatement.close();
            statement.close();
            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public interface SqlDialect {
        String getById();
        String getAll();
    }
}
