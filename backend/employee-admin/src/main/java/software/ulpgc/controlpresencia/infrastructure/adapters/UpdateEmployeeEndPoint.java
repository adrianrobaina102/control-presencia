package software.ulpgc.controlpresencia.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.model.Employee;
import software.ulpgc.controlpresencia.architecture.operations.Output;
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
        Employee employee = parseEmployee(ctx);
        if (employee == null) return;

        if (!Objects.equals(employee.id(), ctx.pathParam("id"))) {
            ctx.status(400).result("Employee ID mismatch");
            return;
        }

        Output<Employee> output = operation.execute(employee);
        writeResponse(ctx, output);
    }

    private Employee parseEmployee(Context ctx) {
        try {
            Employee employee = gson.fromJson(ctx.body(), Employee.class);
            if (employee == null) {
                ctx.status(400).result("Empty request body");
            }
            return employee;
        } catch (JsonSyntaxException e) {
            ctx.status(400).result("Invalid JSON body");
            return null;
        }
    }

    private void writeResponse(Context ctx, Output<Employee> output) {
        if (output.isSuccess()) {
            ctx.status(output.status()).contentType("application/json").result(gson.toJson(output.result()));
        } else {
            ctx.status(output.status()).result(output.error());
        }
    }
}
