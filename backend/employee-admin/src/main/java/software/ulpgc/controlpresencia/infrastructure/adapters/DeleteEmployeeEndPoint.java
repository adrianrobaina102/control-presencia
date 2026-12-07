package software.ulpgc.controlpresencia.infrastructure.adapters;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.model.Employee;
import software.ulpgc.controlpresencia.architecture.operations.DeleteEmployeeOperation;
import software.ulpgc.controlpresencia.architecture.operations.Output;

public class DeleteEmployeeEndPoint implements EndPoint {
    private final Gson gson;
    private final DeleteEmployeeOperation operation;

    public DeleteEmployeeEndPoint(Gson gson, DeleteEmployeeOperation operation) {
        this.gson = gson;
        this.operation = operation;
    }

    @Override
    public void execute(Javalin app) {
        app.delete("/employees/{id}", this::handle);
    }

    private void handle(Context ctx) {
        Output<Employee> output = operation.execute(ctx.pathParam("id"));
        if (output.isSuccess()) {
            ctx.status(output.status()).contentType("application/json").result(gson.toJson(output.result()));
        } else {
            ctx.status(output.status()).result(output.error());
        }
    }
}
