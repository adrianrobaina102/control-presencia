package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import io.javalin.Javalin;

public interface EndPoint {
    void execute(Javalin app);
}
