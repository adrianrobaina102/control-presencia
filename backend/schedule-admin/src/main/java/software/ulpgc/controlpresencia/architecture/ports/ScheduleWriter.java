package software.ulpgc.controlpresencia.architecture.ports;

import software.ulpgc.controlpresencia.architecture.model.Schedule;

import java.util.List;

public interface ScheduleWriter extends AutoCloseable {
    void write(List<Schedule> schedules);

    @Override
    default void close() throws Exception {}
}
