package software.ulpgc.controlpresencia.infrastructure.adapters.in.endpoints;

import io.javalin.http.Context;
import software.ulpgc.controlpresencia.architecture.ports.out.EventPublisher;
import software.ulpgc.controlpresencia.architecture.ports.processing.TrackingEventParser;
import software.ulpgc.controlpresencia.architecture.usecases.RegisterPresenceUseCase;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.SwingDeviceReader;

public class OpenSwingEndPoint implements EndPoint{
    private final EventPublisher publisher;
    private final TrackingEventParser parser;
    private final Context context;

    public OpenSwingEndPoint(EventPublisher publisher, TrackingEventParser parser, Context context) {
        this.publisher = publisher;
        this.parser = parser;
        this.context = context;
    }

    @Override
    public void execute() {
        String buildingId = context.queryParam("buildingId");
        if (buildingId == null || buildingId.isBlank()) {
            context.status(400).result("Missing buildingId");
            return;
        }
        SwingDeviceReader reader = new SwingDeviceReader();
        RegisterPresenceUseCase useCase = new RegisterPresenceUseCase(publisher, reader, parser);
        reader.execute(e -> useCase.execute(null), buildingId);
        context.status(200).result("Swing terminal opened for " + buildingId);
    }
}
