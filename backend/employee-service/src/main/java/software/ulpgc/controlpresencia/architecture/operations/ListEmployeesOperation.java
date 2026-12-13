package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.model.Employee;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeLister;

import java.util.List;

public class ListEmployeesOperation implements Operation<Void, Output<List<Employee>>> {
    private final EmployeeLister reader;

    public ListEmployeesOperation(EmployeeLister reader) {
        this.reader = reader;
    }

    @Override
    public Output<List<Employee>> execute(Void input) {
        return Output.ok(this.reader.getAll());
    }
}
