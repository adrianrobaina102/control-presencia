package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.operations.Output;

public interface EndPoint {
    void execute(Javalin app);

    default <T> T parseBody(Context ctx, Gson gson, Class<T> type) {
        try {
            T body = gson.fromJson(ctx.body(), type);
            if (body == null) {
                ctx.status(400).result("Empty request body");
            }
            return body;
        } catch (JsonSyntaxException e) {
            ctx.status(400).result("Invalid JSON body");
            return null;
        }
    }

    default void writeResponse(Context ctx, Gson gson, Output<?> output) {
        if (output.isSuccess()) {
            ctx.status(output.status()).contentType("application/json").result(gson.toJson(output.result()));
        } else {
            ctx.status(output.status()).result(output.error());
        }
    }
}
