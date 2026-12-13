package software.ulpgc.controlpresencia.architecture.ports;

import software.ulpgc.controlpresencia.architecture.model.Schedule;

import java.util.List;

public interface ScheduleLister {
    List<Schedule> getAll();
}
