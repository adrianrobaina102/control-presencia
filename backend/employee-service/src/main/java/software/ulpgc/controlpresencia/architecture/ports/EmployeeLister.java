package software.ulpgc.controlpresencia.architecture.ports;

import software.ulpgc.controlpresencia.architecture.model.Employee;

import java.util.List;

public interface EmployeeLister {
    List<Employee> getAll();
}
