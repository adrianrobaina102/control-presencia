package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.model.Employee;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeWriter;

import java.util.stream.Stream;

public class CreateEmployeeOperation implements Operation<Employee, Output<Employee>> {
    private final EmployeeWriter writer;
    private final EmployeeReader reader;

    public CreateEmployeeOperation(EmployeeWriter writer, EmployeeReader reader) {
        this.writer = writer;
        this.reader = reader;
    }

    @Override
    public Output<Employee> execute(Employee employee) {
        if (employee == null || employee.id() == null || employee.id().isBlank() || employee.name() == null || employee.name().isBlank() || employee.contract() == null)
            return Output.badRequest("Invalid employee data");
        if (reader.get(employee.id()).isPresent()) {
            return Output.conflict("Employee already exists");
        }
        writer.write(Stream.concat(reader.getAll().stream(), Stream.of(employee)).toList());
        return Output.created(employee);
    }
}
