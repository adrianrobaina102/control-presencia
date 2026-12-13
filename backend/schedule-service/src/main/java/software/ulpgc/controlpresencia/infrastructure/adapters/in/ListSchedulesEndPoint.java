package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.operations.ListSchedulesOperation;
import software.ulpgc.controlpresencia.architecture.operations.Output;

import java.util.List;

public class ListSchedulesEndPoint implements EndPoint {
    private final Gson gson;
    private final ListSchedulesOperation operation;

    public ListSchedulesEndPoint(Gson gson, ListSchedulesOperation operation) {
        this.gson = gson;
        this.operation = operation;
    }

    public ListSchedulesEndPoint(ListSchedulesOperation operation, Gson gson) {
        this(gson, operation);
    }

    @Override
    public void execute(Javalin app) {
        app.get("/schedules", this::handle);
    }

    private void handle(Context ctx) {
        Output<List<Schedule>> output = this.operation.execute();
        ctx.contentType("application/json").result(gson.toJson(output.result()));
    }
}
