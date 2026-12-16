package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import software.ulpgc.controlpresencia.architecture.model.Employee;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;

import java.sql.*;
import java.util.List;
import java.util.Optional;

public class SqlEmployeeReader implements EmployeeReader {
    private final Connection connection;
    private final SqlDialect dialect;
    private final Statement statement;
    private final PreparedStatement loadByIdStatement;

    public SqlEmployeeReader(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        this.statement = connection.createStatement();
        this.statement.execute("PRAGMA busy_timeout=5000");
        this.loadByIdStatement = connection.prepareStatement(dialect.getById());
    }

    @Override
    public synchronized Optional<Employee> get(String id) {
        try {
            loadByIdStatement.setString(1, id);
            try (ResultSet rs = loadByIdStatement.executeQuery()) {
                return rs.next() ? Optional.of(EmployeeSqlMapper.read(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public synchronized List<Employee> getAll() {
        try (ResultSet rs = statement.executeQuery(dialect.getAll())) {
            return EmployeeSqlMapper.readAll(rs);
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
