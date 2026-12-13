package software.ulpgc.controlpresencia.infrastructure.adapters;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.operations.Output;

public interface EndPoint {
    void register(Javalin app);

    default void writeResponse(Context ctx, Gson gson, Output<?> output) {
        ctx.status(output.status());
        if (output.error() == null) {
            ctx.contentType("application/json").result(gson.toJson(output.result()));
        } else {
            ctx.result(output.error());
        }
    }
}
