package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.model.Credentials;
import software.ulpgc.controlpresencia.architecture.operations.RegisterUserOperation;

public class RegisterEndPoint implements EndPoint {
    private final RegisterUserOperation userOperation;
    private final Gson gson;

    public RegisterEndPoint(RegisterUserOperation userOperation, Gson gson) {
        this.userOperation = userOperation;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.post("/register", this::handle);
    }

    private void handle(Context ctx) {
        Credentials credentials = parseBody(ctx, gson, Credentials.class);
        if (credentials == null) return;

        ctx.future(() -> userOperation.execute(credentials)
                .thenAccept(output -> writeResponse(ctx, gson, output)));
    }
}
