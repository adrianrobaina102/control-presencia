package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.operations.ListBuildingsOperation;
import software.ulpgc.controlpresencia.architecture.operations.Output;

import java.util.List;

public class ListBuildingsEndPoint implements EndPoint {
    private final ListBuildingsOperation operation;
    private final Gson gson;

    public ListBuildingsEndPoint(ListBuildingsOperation operation, Gson gson) {
        this.operation = operation;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.get("/buildings", this::handle);
    }

    private void handle(Context ctx) {
        Output<List<Building>> output = operation.execute();
        ctx.status(output.status()).contentType("application/json").result(gson.toJson(output.result()));
    }
}
