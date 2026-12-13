package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.model.Credentials;
import software.ulpgc.controlpresencia.architecture.operations.LoginOperation;

public class LoginEndPoint implements EndPoint {
    private final LoginOperation loginOperation;
    private final Gson gson;

    public LoginEndPoint(LoginOperation loginOperation, Gson gson) {
        this.loginOperation = loginOperation;
        this.gson = gson;
    }

    @Override
    public void execute(Javalin app) {
        app.post("/login", this::handle);
    }

    private void handle(Context ctx) {
        Credentials credentials = parseBody(ctx, gson, Credentials.class);
        if (credentials == null) return;

        ctx.future(() -> loginOperation.execute(credentials)
                .thenAccept(output -> writeResponse(ctx, gson, output)));
    }
}
