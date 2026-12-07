package software.ulpgc.controlpresencia.architecture.ports;

import software.ulpgc.controlpresencia.architecture.model.Building;

import java.util.List;
import java.util.Optional;

public interface BuildingReader extends AutoCloseable {
    List<Building> getAll();
    Optional<Building> get(String id);

    @Override
    default void close() throws Exception {}
}
