package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import software.ulpgc.controlpresencia.architecture.model.*;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeWriter;

import java.time.LocalDate;
import java.util.List;

public final class DatabaseSeeder {
    private DatabaseSeeder() {}

    public static void seedIfEmpty(EmployeeReader reader, EmployeeWriter writer) {
        if (!reader.getAll().isEmpty()) return;
        writer.write(List.of(
                employee("emp-01", "Adrián Robaina", "adrian@empresa.com", "+34 600 111 222", Role.EMPLOYEE, "CTR-2026-001", "SCH-OFFICE-CONTINUOUS", LocalDate.of(2026, 1, 15)),
                employee("emp-02", "María Comercio", "maria@empresa.com", "+34 600 333 444", Role.EMPLOYEE, "CTR-2026-002", "SCH-STORE-SPLIT", LocalDate.of(2026, 2, 1)),
                employee("emp-03", "Carlos Sanitario", "carlos@empresa.com", "+34 600 555 666", Role.MANAGER, "CTR-2026-003", "SCH-HOSPITAL-SHIFT", LocalDate.of(2026, 3, 1))
        ));
    }

    private static Employee employee(String id, String name, String email, String phone, Role role, String contractId, String scheduleId, LocalDate startDate) {
        return Employee.builder()
                .id(id).name(name).contact(new Contact(email, phone)).role(role)
                .contract(Contract.builder().id(contractId).scheduleId(scheduleId).startDate(startDate).status(ContractStatus.ACTIVE).build())
                .build();
    }
}
