package software.ulpgc.controlpresencia.architecture.ports;

public interface ScheduleReader extends ScheduleFinder, ScheduleLister, AutoCloseable {
    @Override
    default void close() throws Exception {}
}
