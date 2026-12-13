package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.model.Employee;

public final class EmployeeValidator {
    private EmployeeValidator() {}

    public static boolean isValid(Employee employee) {
        return employee != null
                && employee.id() != null && !employee.id().isBlank()
                && employee.name() != null && !employee.name().isBlank()
                && employee.contract() != null;
    }
}
