package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.model.Employee;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeWriter;

public class UpdateEmployeeOperation implements Operation<Employee, Output<Employee>> {
    private final EmployeeWriter writer;
    private final EmployeeReader reader;

    public UpdateEmployeeOperation(EmployeeWriter writer, EmployeeReader reader) {
        this.writer = writer;
        this.reader = reader;
    }

    @Override
    public Output<Employee> execute(Employee employee) {
        if (employee == null || employee.id() == null || employee.id().isBlank()
                || employee.name() == null || employee.name().isBlank() || employee.contract() == null) {
            return Output.badRequest("Invalid employee data");
        }

        if (reader.get(employee.id()).isEmpty()) {
            return Output.notFound("Employee not found");
        }

        writer.write(reader.getAll().stream()
                .map(e -> e.id().equals(employee.id()) ? employee : e)
                .toList());

        return Output.ok(employee);
    }
}
