package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.ports.BuildingReader;
import software.ulpgc.controlpresencia.architecture.ports.BuildingWriter;

import java.util.stream.Stream;

public class CreateBuildingOperation implements Operation<Building, Output<Building>> {
    private final BuildingWriter writer;
    private final BuildingReader reader;

    public CreateBuildingOperation(BuildingWriter writer, BuildingReader reader) {
        this.writer = writer;
        this.reader = reader;
    }

    @Override
    public Output<Building> execute(Building building) {
        if (building == null || building.id() == null || building.id().isBlank() || building.name() == null || building.name().isBlank())
            return Output.badRequest("Invalid building data");
        if (reader.get(building.id()).isPresent()) {
            return Output.conflict("Building already exists");
        }
        writer.write(Stream.concat(reader.getAll().stream(), Stream.of(building)).toList());
        return Output.created(building);
    }
}
