package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.model.Employee;
import software.ulpgc.controlpresencia.architecture.operations.GetEmployeeOperation;
import software.ulpgc.controlpresencia.architecture.operations.Output;

public class GetEmployeeEndPoint implements EndPoint {
    private final GetEmployeeOperation operation;
    private final Gson gson;

    public GetEmployeeEndPoint(GetEmployeeOperation operation, Gson gson) {
        this.operation = operation;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.get("/employees/{id}", this::handle);
    }

    private void handle(Context ctx) {
        String id = ctx.pathParam("id");
        if (id.isBlank()) {
            ctx.status(400).result("Missing id path parameter");
            return;
        }
        Output<Employee> output = operation.execute(id);
        if (output.isSuccess())
        {
            ctx.contentType("application/json").result(gson.toJson(output.result()));
        }
        else {
            ctx.status(output.status()).result(output.error());
        }
    }
}
