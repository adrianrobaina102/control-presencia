package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.model.Employee;
import software.ulpgc.controlpresencia.architecture.operations.CreateEmployeeOperation;

public class CreateEmployeeEndPoint implements EndPoint {
    private final Gson gson;
    private final CreateEmployeeOperation operation;

    public CreateEmployeeEndPoint(Gson gson, CreateEmployeeOperation operation) {
        this.gson = gson;
        this.operation = operation;
    }

    @Override
    public void execute(Javalin app) {
        app.post("/employees", this::handle);
    }

    private void handle(Context ctx) {
        Employee employee = parseBody(ctx, gson, Employee.class);
        if (employee == null) return;

        writeResponse(ctx, gson, operation.execute(employee));
    }
}
