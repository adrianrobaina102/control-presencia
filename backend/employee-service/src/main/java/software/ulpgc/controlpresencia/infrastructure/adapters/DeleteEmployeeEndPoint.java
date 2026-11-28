package software.ulpgc.controlpresencia.infrastructure.adapters;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.model.Employee;
import software.ulpgc.controlpresencia.architecture.usecases.DeleteEmployeeUseCase;
import software.ulpgc.controlpresencia.architecture.usecases.Output;

public class DeleteEmployeeEndPoint implements EndPoint {
    private final Gson gson;
    private final DeleteEmployeeUseCase useCase;

    public DeleteEmployeeEndPoint(Gson gson, DeleteEmployeeUseCase useCase) {
        this.gson = gson;
        this.useCase = useCase;
    }

    @Override
    public void execute(Javalin app) {
        app.delete("/employees/{id}", this::handle);
    }

    private void handle(Context ctx) {
        Output<Employee> output = useCase.execute(ctx.pathParam("id"));
        if (output.isSuccess()) {
            ctx.status(output.status()).contentType("application/json").result(gson.toJson(output.result()));
        } else {
            ctx.status(output.status()).result(output.error());
        }
    }
}
