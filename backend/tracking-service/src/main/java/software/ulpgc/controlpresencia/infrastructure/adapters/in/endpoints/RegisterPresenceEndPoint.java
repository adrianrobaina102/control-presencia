package software.ulpgc.controlpresencia.infrastructure.adapters.in.endpoints;

import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.operations.RegisterPresenceOperation;

public class RegisterPresenceEndPoint implements EndPoint {
    private final RegisterPresenceOperation operation;
    private final Context context;

    public RegisterPresenceEndPoint(RegisterPresenceOperation operation, Context context) {
        this.operation = operation;
        this.context = context;
    }

    @Override
    public void execute() {
        operation.execute(null);
        context.status(201).result("Presence registered successfully");
    }
}
