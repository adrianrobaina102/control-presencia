package software.ulpgc.controlpresencia.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.operations.Output;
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
        Building building = parseBuilding(ctx);
        if (building == null) return;

        if (!Objects.equals(building.id(), ctx.pathParam("id"))) {
            ctx.status(400).result("Building ID mismatch");
            return;
        }

        Output<Building> output = operation.execute(building);
        writeResponse(ctx, output);
    }

    private Building parseBuilding(Context ctx) {
        try {
            Building building = gson.fromJson(ctx.body(), Building.class);
            if (building == null) {
                ctx.status(400).result("Empty request body");
            }
            return building;
        } catch (JsonSyntaxException e) {
            ctx.status(400).result("Invalid JSON body");
            return null;
        }
    }

    private void writeResponse(Context ctx, Output<Building> output) {
        if (output.isSuccess()) {
            ctx.status(output.status()).contentType("application/json").result(gson.toJson(output.result()));
        } else {
            ctx.status(output.status()).result(output.error());
        }
    }
}
