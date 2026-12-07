package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.model.TrackingEvent;
import software.ulpgc.controlpresencia.architecture.ports.in.DeviceReader;
import software.ulpgc.controlpresencia.architecture.ports.out.EventPublisher;
import software.ulpgc.controlpresencia.architecture.ports.processing.TrackingEventParser;

public class RegisterPresenceOperation implements Operation<Void, Void> {
    private final EventPublisher eventPublisher;
    private final DeviceReader reader;
    private final TrackingEventParser parser;

    public RegisterPresenceOperation(EventPublisher eventPublisher, DeviceReader reader, TrackingEventParser parser) {
        this.eventPublisher = eventPublisher;
        this.reader = reader;
        this.parser = parser;
    }

    @Override
    public Void execute(Void input) {
        String read = this.reader.read();
        TrackingEvent parse = this.parser.parse(read);
        this.eventPublisher.publish(parse);
        return null;
    }
}
