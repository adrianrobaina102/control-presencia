package software.ulpgc.controlpresencia.architecture.ports;

import software.ulpgc.controlpresencia.architecture.model.Building;

import java.util.List;

public interface BuildingWriter extends AutoCloseable {
    void write(List<Building> buildings);

    @Override
    default void close() throws Exception {}
}
