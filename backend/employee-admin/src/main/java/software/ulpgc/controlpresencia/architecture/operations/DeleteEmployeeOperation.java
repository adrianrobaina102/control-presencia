package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.model.Employee;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeWriter;

import java.util.Optional;

public class DeleteEmployeeOperation implements Operation<String, Output<Employee>> {
    private final EmployeeWriter writer;
    private final EmployeeReader reader;

    public DeleteEmployeeOperation(EmployeeWriter writer, EmployeeReader reader) {
        this.writer = writer;
        this.reader = reader;
    }

    @Override
    public Output<Employee> execute(String id) {
        if (id == null || id.isBlank()) {
            return Output.badRequest("Invalid input");
        }
        Optional<Employee> employee = reader.get(id);
        if (employee.isPresent()) {
            writer.write(reader.getAll().stream().filter(e -> !e.id().equals(id)).toList());
            return Output.ok(employee.get());
        }
        return Output.notFound("Employee not found");
    }
}
