package software.ulpgc.controlpresencia.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.model.Credentials;
import software.ulpgc.controlpresencia.architecture.model.EmployeeSummary;
import software.ulpgc.controlpresencia.architecture.usecases.Output;
import software.ulpgc.controlpresencia.architecture.usecases.RegisterUserUseCase;

public class RegisterEndPoint implements EndPoint {
    private final RegisterUserUseCase userUseCase;
    private final Gson gson;

    public RegisterEndPoint(RegisterUserUseCase userUseCase, Gson gson) {
        this.userUseCase = userUseCase;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.post("/register", this::handle);
    }

    private void handle(Context ctx) {
        Credentials credentials = parseCredentials(ctx);
        if (credentials == null) return;

        ctx.future(() -> userUseCase.execute(credentials)
                .thenAccept(output -> writeResponse(ctx, output)));
    }

    private Credentials parseCredentials(Context ctx) {
        try {
            Credentials credentials = gson.fromJson(ctx.body(), Credentials.class);
            if (credentials == null) {
                ctx.status(400).result("Empty request body");
            }
            return credentials;
        } catch (JsonSyntaxException e) {
            ctx.status(400).result("Invalid JSON body");
            return null;
        }
    }

    private void writeResponse(Context ctx, Output<EmployeeSummary> output) {
        if (output.isSuccess()) {
            ctx.status(output.status()).contentType("application/json").result(gson.toJson(output.result()));
        } else {
            ctx.status(output.status()).result(output.error());
        }
    }
}
