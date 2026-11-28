package software.ulpgc.controlpresencia.architecture.usecases;

import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.ports.BuildingReader;
import software.ulpgc.controlpresencia.architecture.ports.BuildingWriter;
import java.util.Optional;

public class DeleteBuildingUseCase implements UseCase<String, Output<Building>> {
    private final BuildingWriter writer;
    private final BuildingReader reader;

    public DeleteBuildingUseCase(BuildingWriter writer, BuildingReader reader) {
        this.writer = writer;
        this.reader = reader;
    }

    @Override
    public Output<Building> execute(String id) {
        if (id == null || id.isBlank()) {
            return Output.badRequest("Invalid input");
        }
        Optional<Building> building = reader.get(id);
        if (building.isPresent()) {
            writer.write(reader.getAll().stream().filter(e -> !e.id().equals(id)).toList());
            return Output.ok(building.get());
        }
        return Output.notFound("Building not found");
    }
}
