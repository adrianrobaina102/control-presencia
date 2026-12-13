package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.model.Building;

public final class BuildingValidator {
    private BuildingValidator() {}

    public static boolean isValid(Building building) {
        return building != null
                && building.id() != null && !building.id().isBlank()
                && building.name() != null && !building.name().isBlank();
    }
}
