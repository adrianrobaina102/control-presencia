package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.ports.EventReader;

import java.util.List;

public class GetEventsOperation implements Operation<Void, List<String>> {
    private final EventReader eventReader;

    public GetEventsOperation(EventReader eventReader) {
        this.eventReader = eventReader;
    }

    @Override
    public List<String> execute(Void input) {
        return this.eventReader.read();
    }
}
