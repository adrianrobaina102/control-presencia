package software.ulpgc.controlpresencia.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.operations.GetEventsOperation;

public class GetEventsEndPoint implements EndPoint {
    private final GetEventsOperation operation;
    private final Context context;

    public GetEventsEndPoint(GetEventsOperation operation, Context context) {
        this.operation = operation;
        this.context = context;
    }

    @Override
    public void execute() {
        this.context.result(String.join("\n", this.operation.execute()));
    }
}
