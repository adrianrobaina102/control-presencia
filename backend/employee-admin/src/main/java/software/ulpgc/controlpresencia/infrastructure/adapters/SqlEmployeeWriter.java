package software.ulpgc.controlpresencia.infrastructure.adapters;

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
        if (employee.contract() != null) {
            EmployeeSqlMapper.bindContract(addContract, employee.contract());
            addContract.executeUpdate();
        }
        EmployeeSqlMapper.bindEmployee(addEmployee, employee);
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
