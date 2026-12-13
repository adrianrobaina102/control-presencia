package software.ulpgc.controlpresencia.architecture.ports;

import software.ulpgc.controlpresencia.architecture.model.Schedule;

import java.util.Optional;

public interface ScheduleFinder {
    Optional<Schedule> get(String id);
}
