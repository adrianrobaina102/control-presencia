package software.ulpgc.controlpresencia.architecture.ports.out;

import software.ulpgc.controlpresencia.architecture.model.TrackingInfo;

import java.util.List;

public interface HistoricalEventReader {
    List<TrackingInfo> readAll();
}
