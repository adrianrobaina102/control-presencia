package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import software.ulpgc.controlpresencia.architecture.model.*;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class EmployeeSqlMapper {
    private EmployeeSqlMapper() {}

    public static List<Employee> readAll(ResultSet rs) throws SQLException {
        List<Employee> employees = new ArrayList<>();
        while (rs.next()) employees.add(read(rs));
        return employees;
    }

    public static Employee read(ResultSet rs) throws SQLException {
        String endDate = rs.getString(9);
        return Employee.builder()
                .id(rs.getString(1))
                .name(rs.getString(2))
                .contact(new Contact(rs.getString(3), rs.getString(4)))
                .role(Role.valueOf(rs.getString(5)))
                .contract(Contract.builder()
                        .id(rs.getString(6))
                        .scheduleId(rs.getString(7))
                        .startDate(LocalDate.parse(rs.getString(8)))
                        .endDate(endDate != null ? LocalDate.parse(endDate) : null)
                        .status(ContractStatus.valueOf(rs.getString(10)))
                        .build())
                .build();
    }
}
