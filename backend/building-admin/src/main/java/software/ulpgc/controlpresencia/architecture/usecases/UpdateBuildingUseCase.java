package software.ulpgc.controlpresencia.architecture.usecases;

import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.ports.BuildingReader;
import software.ulpgc.controlpresencia.architecture.ports.BuildingWriter;

public class UpdateBuildingUseCase implements UseCase<Building, Output<Building>> {
    private final BuildingWriter writer;
    private final BuildingReader reader;

    public UpdateBuildingUseCase(BuildingWriter writer, BuildingReader reader) {
        this.writer = writer;
        this.reader = reader;
    }

    @Override
    public Output<Building> execute(Building building) {
        if (building == null || building.id() == null || building.id().isBlank()
                || building.name() == null || building.name().isBlank()) {
            return Output.badRequest("Invalid building data");
        }

        if (reader.get(building.id()).isEmpty()) {
            return Output.notFound("Building not found");
        }

        writer.write(reader.getAll().stream()
                .map(e -> e.id().equals(building.id()) ? building : e)
                .toList());

        return Output.ok(building);
    }
}
