package software.ulpgc.controlpresencia.infrastructure.adapters;

import software.ulpgc.controlpresencia.architecture.model.Contract;
import software.ulpgc.controlpresencia.architecture.model.Employee;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeWriter;

import java.sql.*;
import java.util.List;

public class SqlEmployeeWriter implements EmployeeWriter {
    private final Connection connection;
    private final SqlEmployeeWriter.SqlDialect dialect;
    private final Statement statement;
    private final PreparedStatement addEmployee;
    private final PreparedStatement addContract;

    public SqlEmployeeWriter(Connection connection, SqlEmployeeWriter.SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        this.statement = connection.createStatement();
        this.statement.execute("PRAGMA busy_timeout=5000");
        this.statement.execute("PRAGMA journal_mode=WAL");
        createTables();
        this.connection.setAutoCommit(false);
        this.addEmployee = connection.prepareStatement(dialect.addEmployee());
        this.addContract = connection.prepareStatement(dialect.addContract());
    }

    private void createTables() throws SQLException {
        for (String sql : dialect.createTableEmployee().split(";")) {
            if (!sql.isBlank()) {
                this.statement.execute(sql);
            }
        }
    }

    @Override
    public void write(List<Employee> employees) {
        try {
            clearTables();
            for (Employee employee : employees) {
                save(employee);
            }
            connection.commit();
        } catch (SQLException e) {
            rollback();
            throw new RuntimeException(e);
        }
    }

    private void clearTables() throws SQLException {
        for (String sql : dialect.clearEmployees().split(";")) {
            if (!sql.isBlank()) {
                this.statement.execute(sql);
            }
        }
    }

    private void save(Employee employee) throws SQLException {
        Contract contract = employee.contract();

        if (contract != null) {
            addContract.setString(1, contract.id());
            addContract.setString(2, contract.scheduleId());
            addContract.setString(3, contract.startDate().toString());
            addContract.setString(4, contract.endDate() != null ? contract.endDate().toString() : null);
            addContract.setString(5, contract.status().name());
            addContract.executeUpdate();
        }

        addEmployee.setString(1, employee.id());
        addEmployee.setString(2, employee.name());
        addEmployee.setString(3, employee.contact().email());
        addEmployee.setString(4, employee.contact().phone());
        addEmployee.setString(5, employee.role().name());
        if (contract != null) {
            addEmployee.setString(6, contract.id());
        } else {
            addEmployee.setNull(6, Types.VARCHAR);
        }
        addEmployee.executeUpdate();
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
            addContract.close();
            addEmployee.close();
            statement.close();
            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public interface SqlDialect {
        String createTableEmployee();
        String clearEmployees();
        String addEmployee();
        String addContract();
    }
}
