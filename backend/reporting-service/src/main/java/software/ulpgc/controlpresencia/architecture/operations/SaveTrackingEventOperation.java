package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.model.TrackingInfo;
import software.ulpgc.controlpresencia.architecture.ports.out.EventWriter;

public class SaveTrackingEventOperation implements Operation<String, Void> {
    private final EventWriter writer;

    public SaveTrackingEventOperation(EventWriter writer) {
        this.writer = writer;
    }

    @Override
    public Void execute(String input) {
        if (input == null || input.isBlank()) return null;
        String[] parts = input.split(";");
        if (parts.length >= 4) writer.save(TrackingInfo.fromFields(parts));
        return null;
    }
}
