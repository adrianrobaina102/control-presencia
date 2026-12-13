package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.operations.CreateBuildingOperation;

public class CreateBuildingEndPoint implements EndPoint {
    private final Gson gson;
    private final CreateBuildingOperation operation;

    public CreateBuildingEndPoint(Gson gson, CreateBuildingOperation operation) {
        this.gson = gson;
        this.operation = operation;
    }

    @Override
    public void execute(Javalin app) {
        app.post("/buildings", this::handle);
    }

    private void handle(Context ctx) {
        Building building = parseBody(ctx, gson, Building.class);
        if (building == null) return;

        writeResponse(ctx, gson, operation.execute(building));
    }
}
