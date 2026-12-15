package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.ports.out.EventWriter;
import software.ulpgc.controlpresencia.architecture.ports.out.HistoricalEventReader;

public class SyncDatamartOperation implements Operation<Void, Void> {
    private final HistoricalEventReader source;
    private final EventWriter writer;

    public SyncDatamartOperation(HistoricalEventReader source, EventWriter writer) {
        this.source = source;
        this.writer = writer;
    }

    @Override
    public Void execute(Void input) {
        if (!writer.isEmpty()) return null;
        source.readAll().forEach(writer::save);
        return null;
    }
}
