package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.operations.DeleteScheduleOperation;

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
        writeResponse(ctx, gson, operation.execute(ctx.pathParam("id")));
    }
}
