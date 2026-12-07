package software.ulpgc.controlpresencia.infrastructure.adapters;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.operations.DeleteBuildingOperation;
import software.ulpgc.controlpresencia.architecture.operations.Output;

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
        Output<Building> output = operation.execute(ctx.pathParam("id"));
        if (output.isSuccess()) {
            ctx.status(output.status()).contentType("application/json").result(gson.toJson(output.result()));
        } else {
            ctx.status(output.status()).result(output.error());
        }
    }
}
