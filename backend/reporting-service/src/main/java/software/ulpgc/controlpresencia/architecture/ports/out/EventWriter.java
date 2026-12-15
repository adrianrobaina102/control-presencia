package software.ulpgc.controlpresencia.architecture.ports.out;

import software.ulpgc.controlpresencia.architecture.model.TrackingInfo;

public interface EventWriter {
    void save(TrackingInfo event);
    boolean isEmpty();
}
