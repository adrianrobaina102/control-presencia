package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import software.ulpgc.controlpresencia.architecture.model.Employee;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeWriter;

import java.sql.*;
import java.util.List;

public class SqlEmployeeWriter implements EmployeeWriter {
    private final Connection connection;
    private final SqlEmployeeWriter.SqlDialect dialect;

    public SqlEmployeeWriter(Connection connection, SqlEmployeeWriter.SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA busy_timeout=5000");
            st.execute("PRAGMA journal_mode=WAL");
            executeStatements(st, dialect.createTableEmployee());
        }
        this.connection.setAutoCommit(false);
    }

    @Override
    public synchronized void write(List<Employee> employees) {
        try (Statement st = connection.createStatement();
             PreparedStatement addEmp = connection.prepareStatement(dialect.addEmployee());
             PreparedStatement addCtr = connection.prepareStatement(dialect.addContract())) {
            executeStatements(st, dialect.clearEmployees());
            for (Employee employee : employees) {
                save(employee, addEmp, addCtr);
            }
            connection.commit();
        } catch (SQLException e) {
            rollback();
            throw new RuntimeException(e);
        }
    }

    private void executeStatements(Statement st, String sqlBatch) throws SQLException {
        for (String sql : sqlBatch.split(";")) {
            if (!sql.isBlank()) st.execute(sql);
        }
    }

    private void save(Employee employee, PreparedStatement addEmp, PreparedStatement addCtr) throws SQLException {
        if (employee.contract() != null) {
            EmployeeSqlMapper.bindContract(addCtr, employee.contract());
            addCtr.executeUpdate();
        }
        EmployeeSqlMapper.bindEmployee(addEmp, employee);
        addEmp.executeUpdate();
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
        connection.close();
    }

    public interface SqlDialect {
        String createTableEmployee();
        String clearEmployees();
        String addEmployee();
        String addContract();
    }
}
