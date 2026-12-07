package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.ports.BuildingReader;

import java.util.List;

public class ListBuildingsOperation implements Operation<Void, Output<List<Building>>> {
    private final BuildingReader reader;

    public ListBuildingsOperation(BuildingReader reader) {
        this.reader = reader;
    }

    @Override
    public Output<List<Building>> execute(Void input) {
        return Output.ok(this.reader.getAll());
    }
}
