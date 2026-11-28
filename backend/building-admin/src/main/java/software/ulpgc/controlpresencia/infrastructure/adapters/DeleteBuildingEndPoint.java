package software.ulpgc.controlpresencia.infrastructure.adapters;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.usecases.DeleteBuildingUseCase;
import software.ulpgc.controlpresencia.architecture.usecases.Output;

public class DeleteBuildingEndPoint implements EndPoint {
    private final Gson gson;
    private final DeleteBuildingUseCase useCase;

    public DeleteBuildingEndPoint(Gson gson, DeleteBuildingUseCase useCase) {
        this.gson = gson;
        this.useCase = useCase;
    }

    @Override
    public void execute(Javalin app) {
        app.delete("/buildings/{id}", this::handle);
    }

    private void handle(Context ctx) {
        Output<Building> output = useCase.execute(ctx.pathParam("id"));
        if (output.isSuccess()) {
            ctx.status(output.status()).contentType("application/json").result(gson.toJson(output.result()));
        } else {
            ctx.status(output.status()).result(output.error());
        }
    }
}
