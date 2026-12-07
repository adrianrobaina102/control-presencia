package software.ulpgc.controlpresencia.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.operations.Output;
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
        Schedule schedule = parseSchedule(ctx);
        if (schedule == null) return;

        if (!Objects.equals(schedule.id(), ctx.pathParam("id"))) {
            ctx.status(400).result("Schedule ID mismatch");
            return;
        }

        Output<Schedule> output = operation.execute(schedule);
        writeResponse(ctx, output);
    }

    private Schedule parseSchedule(Context ctx) {
        try {
            Schedule schedule = gson.fromJson(ctx.body(), Schedule.class);
            if (schedule == null) {
                ctx.status(400).result("Empty request body");
            }
            return schedule;
        } catch (JsonSyntaxException e) {
            ctx.status(400).result("Invalid JSON body");
            return null;
        }
    }

    private void writeResponse(Context ctx, Output<Schedule> output) {
        if (output.isSuccess()) {
            ctx.status(output.status()).contentType("application/json").result(gson.toJson(output.result()));
        } else {
            ctx.status(output.status()).result(output.error());
        }
    }
}
