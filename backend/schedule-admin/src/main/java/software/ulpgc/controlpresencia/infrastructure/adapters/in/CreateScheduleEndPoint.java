package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.operations.CreateScheduleOperation;

public class CreateScheduleEndPoint implements EndPoint {
    private final Gson gson;
    private final CreateScheduleOperation operation;

    public CreateScheduleEndPoint(Gson gson, CreateScheduleOperation operation) {
        this.gson = gson;
        this.operation = operation;
    }

    @Override
    public void execute(Javalin app) {
        app.post("/schedules", this::handle);
    }

    private void handle(Context ctx) {
        Schedule schedule = parseBody(ctx, gson, Schedule.class);
        if (schedule == null) return;

        writeResponse(ctx, gson, operation.execute(schedule));
    }
}
