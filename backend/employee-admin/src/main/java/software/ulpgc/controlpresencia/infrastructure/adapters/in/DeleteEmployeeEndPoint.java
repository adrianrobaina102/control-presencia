package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.operations.DeleteEmployeeOperation;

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
        writeResponse(ctx, gson, operation.execute(ctx.pathParam("id")));
    }
}
