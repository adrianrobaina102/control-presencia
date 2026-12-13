package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.model.Employee;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeFinder;

import java.util.Optional;

public class GetEmployeeOperation implements Operation<String, Output<Employee>> {
    private final EmployeeFinder reader;

    public GetEmployeeOperation(EmployeeFinder reader) {
        this.reader = reader;
    }

    @Override
    public Output<Employee> execute(String employeeId) {
        Optional<Employee> employee = this.reader.get(employeeId);
        return  employee.map(Output::ok).orElseGet(() -> Output.notFound("Employee not found"));
    }
}
