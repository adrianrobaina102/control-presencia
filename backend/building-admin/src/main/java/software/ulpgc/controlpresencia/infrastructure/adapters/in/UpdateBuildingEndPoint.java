package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.operations.UpdateBuildingOperation;

import java.util.Objects;

public class UpdateBuildingEndPoint implements EndPoint {
    private final Gson gson;
    private final UpdateBuildingOperation operation;

    public UpdateBuildingEndPoint(Gson gson, UpdateBuildingOperation operation) {
        this.gson = gson;
        this.operation = operation;
    }

    @Override
    public void execute(Javalin app) {
        app.put("/buildings/{id}", this::handle);
    }

    private void handle(Context ctx) {
        Building building = parseBody(ctx, gson, Building.class);
        if (building == null) return;

        if (!Objects.equals(building.id(), ctx.pathParam("id"))) {
            ctx.status(400).result("Building ID mismatch");
            return;
        }

        writeResponse(ctx, gson, operation.execute(building));
    }
}
