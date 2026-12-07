package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.ports.EventWriter;

public class StoreEventOperation implements Operation<String, Void> {
    private final EventWriter eventWriter;

    public StoreEventOperation(EventWriter eventWriter) {
        this.eventWriter = eventWriter;
    }

    @Override
    public Void execute(String eventText) {
        this.eventWriter.write(eventText);
        return null;
    }
}
