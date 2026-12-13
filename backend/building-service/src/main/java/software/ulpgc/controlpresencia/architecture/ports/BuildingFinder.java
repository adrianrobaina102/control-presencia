package software.ulpgc.controlpresencia.architecture.ports;

import software.ulpgc.controlpresencia.architecture.model.Building;

import java.util.Optional;

public interface BuildingFinder {
    Optional<Building> get(String id);
}
