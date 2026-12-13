package software.ulpgc.controlpresencia.architecture.ports;

import software.ulpgc.controlpresencia.architecture.model.Employee;

import java.util.Optional;

public interface EmployeeFinder {
    Optional<Employee> get(String id);
}
