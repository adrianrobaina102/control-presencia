package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.operations.UpdateScheduleOperation;

import java.util.Objects;

public class UpdateScheduleEndPoint implements EndPoint {
    private final Gson gson;
    private final UpdateScheduleOperation operation;

    public UpdateScheduleEndPoint(Gson gson, UpdateScheduleOperation operation) {
        this.gson = gson;
        this.operation = operation;
    }

    @Override
    public void execute(Javalin app) {
        app.put("/schedules/{id}", this::handle);
    }

    private void handle(Context ctx) {
        Schedule schedule = parseBody(ctx, gson, Schedule.class);
        if (schedule == null) return;

        if (!Objects.equals(schedule.id(), ctx.pathParam("id"))) {
            ctx.status(400).result("Schedule ID mismatch");
            return;
        }

        writeResponse(ctx, gson, operation.execute(schedule));
    }
}
