package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.model.Employee;
import software.ulpgc.controlpresencia.architecture.operations.ListEmployeesOperation;
import software.ulpgc.controlpresencia.architecture.operations.Output;

import java.util.List;

public class ListEmployeesEndPoint implements EndPoint {
    private final ListEmployeesOperation operation;
    private final Gson gson;

    public ListEmployeesEndPoint(ListEmployeesOperation operation, Gson gson) {
        this.operation = operation;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.get("/employees", this::handle);
    }

    private void handle(Context ctx) {
        Output<List<Employee>> output = operation.execute();
        ctx.contentType("application/json").result(gson.toJson(output.result()));
    }
}
