package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.operations.DeleteBuildingOperation;

public class DeleteBuildingEndPoint implements EndPoint {
    private final Gson gson;
    private final DeleteBuildingOperation operation;

    public DeleteBuildingEndPoint(Gson gson, DeleteBuildingOperation operation) {
        this.gson = gson;
        this.operation = operation;
    }

    @Override
    public void execute(Javalin app) {
        app.delete("/buildings/{id}", this::handle);
    }

    private void handle(Context ctx) {
        writeResponse(ctx, gson, operation.execute(ctx.pathParam("id")));
    }
}
