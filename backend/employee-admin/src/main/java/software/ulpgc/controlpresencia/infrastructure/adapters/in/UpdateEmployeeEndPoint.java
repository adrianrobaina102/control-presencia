package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.model.Employee;
import software.ulpgc.controlpresencia.architecture.operations.UpdateEmployeeOperation;

import java.util.Objects;

public class UpdateEmployeeEndPoint implements EndPoint {
    private final Gson gson;
    private final UpdateEmployeeOperation operation;

    public UpdateEmployeeEndPoint(Gson gson, UpdateEmployeeOperation operation) {
        this.gson = gson;
        this.operation = operation;
    }

    @Override
    public void execute(Javalin app) {
        app.put("/employees/{id}", this::handle);
    }

    private void handle(Context ctx) {
        Employee employee = parseBody(ctx, gson, Employee.class);
        if (employee == null) return;

        if (!Objects.equals(employee.id(), ctx.pathParam("id"))) {
            ctx.status(400).result("Employee ID mismatch");
            return;
        }

        writeResponse(ctx, gson, operation.execute(employee));
    }
}
