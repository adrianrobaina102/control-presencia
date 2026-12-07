package software.ulpgc.controlpresencia.infrastructure.adapters;

import software.ulpgc.controlpresencia.architecture.model.*;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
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
    public Optional<Employee> get(String id) {
        try {
            loadByIdStatement.setString(1, id);
            try (ResultSet rs = loadByIdStatement.executeQuery()) {
                return rs.next() ? Optional.of(readEmployee(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Employee> getAll() {
       try (ResultSet resultSet = statement.executeQuery(dialect.getAll())) {
           return load(resultSet);
       } catch (SQLException e) {
           throw new RuntimeException(e);
       }
    }

    private List<Employee> load(ResultSet resultSet) throws SQLException {
        List<Employee> employees = new ArrayList<>();
        while (resultSet.next())
        {
            employees.add(readEmployee(resultSet));
        }
        return employees;
    }

    private Employee readEmployee(ResultSet resultSet) throws SQLException {
        String endDateStr = resultSet.getString(9);

        return Employee.builder()
                .id(resultSet.getString(1))
                .name(resultSet.getString(2))
                .contact(new Contact(
                        resultSet.getString(3),
                        resultSet.getString(4)
                ))
                .role(Role.valueOf(resultSet.getString(5)))
                .contract(Contract.builder()
                        .id(resultSet.getString(6))
                        .scheduleId(resultSet.getString(7))
                        .startDate(LocalDate.parse(resultSet.getString(8)))
                        .endDate(endDateStr != null ? LocalDate.parse(endDateStr) : null)
                        .status(ContractStatus.valueOf(resultSet.getString(10)))
                        .build())
                .build();
    }

    @Override
    public void close() throws Exception {
        try {
            loadByIdStatement.close();
            connection.close();
            statement.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public interface SqlDialect {
        String getById();
        String getAll();
    }
}
