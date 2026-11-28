package software.ulpgc.controlpresencia.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.usecases.CreateBuildingUseCase;
import software.ulpgc.controlpresencia.architecture.usecases.Output;

public class CreateBuildingEndPoint implements EndPoint {
    private final Gson gson;
    private final CreateBuildingUseCase useCase;

    public CreateBuildingEndPoint(Gson gson, CreateBuildingUseCase useCase) {
        this.gson = gson;
        this.useCase = useCase;
    }

    @Override
    public void execute(Javalin app) {
        app.post("/buildings", this::handle);
    }

    private void handle(Context ctx) {
        Building building = parseBuilding(ctx);
        if (building == null) return;

        Output<Building> output = useCase.execute(building);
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
