package software.ulpgc.controlpresencia.infrastructure.adapters.in.endpoints;

import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.ports.in.CardAuthenticator;
import software.ulpgc.controlpresencia.architecture.ports.out.EventPublisher;
import software.ulpgc.controlpresencia.architecture.ports.processing.TrackingEventParser;
import software.ulpgc.controlpresencia.architecture.operations.RegisterPresenceOperation;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.SwingDeviceReader;

public class OpenSwingEndPoint implements EndPoint {
    private final EventPublisher publisher;
    private final TrackingEventParser parser;
    private final CardAuthenticator authenticator;
    private final Context context;

    public OpenSwingEndPoint(EventPublisher publisher, TrackingEventParser parser, CardAuthenticator authenticator, Context context) {
        this.publisher = publisher;
        this.parser = parser;
        this.authenticator = authenticator;
        this.context = context;
    }

    @Override
    public void execute() {
        String buildingId = context.queryParam("buildingId");
        if (buildingId == null || buildingId.isBlank()) {
            context.status(400).result("Missing buildingId");
            return;
        }
        SwingDeviceReader reader = new SwingDeviceReader(authenticator);
        RegisterPresenceOperation operation = new RegisterPresenceOperation(publisher, reader, parser);
        reader.execute(_ -> operation.execute(null), buildingId);
        context.status(200).result("Swing terminal opened for " + buildingId);
    }
}
