package software.ulpgc.controlpresencia.infrastructure.adapters;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.operations.DeleteScheduleOperation;
import software.ulpgc.controlpresencia.architecture.operations.Output;

public class DeleteScheduleEndPoint implements EndPoint {
    private final Gson gson;
    private final DeleteScheduleOperation operation;

    public DeleteScheduleEndPoint(Gson gson, DeleteScheduleOperation operation) {
        this.gson = gson;
        this.operation = operation;
    }

    @Override
    public void execute(Javalin app) {
        app.delete("/schedules/{id}", this::handle);
    }

    private void handle(Context ctx) {
        Output<Schedule> output = operation.execute(ctx.pathParam("id"));
        if (output.isSuccess()) {
            ctx.status(output.status()).contentType("application/json").result(gson.toJson(output.result()));
        } else {
            ctx.status(output.status()).result(output.error());
        }
    }
}
