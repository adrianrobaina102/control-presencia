package tests;

import org.junit.jupiter.api.Test;
import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.model.Organization;
import software.ulpgc.controlpresencia.architecture.ports.BuildingReader;
import software.ulpgc.controlpresencia.architecture.ports.BuildingWriter;
import software.ulpgc.controlpresencia.architecture.operations.CreateBuildingOperation;
import software.ulpgc.controlpresencia.architecture.operations.Output;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class CreateBuildingOperationTest {

    @Test
    public void should_create_building_when_valid_and_not_exists() {
        List<Building> storage = new ArrayList<>();
        BuildingWriter writer = buildings -> {
            storage.clear();
            storage.addAll(buildings);
        };
        CreateBuildingOperation operation = new CreateBuildingOperation(writer, readerFrom(storage));

        Building building = createSampleBuilding("bld-01", "Sede Central");
        Output<Building> output = operation.execute(building);

        assertThat(output.isSuccess()).isTrue();
        assertThat(output.status()).isEqualTo(201);
        assertThat(output.result()).isEqualTo(building);
        assertThat(storage).containsExactly(building);
    }

    @Test
    public void should_return_bad_request_when_building_data_is_invalid() {
        CreateBuildingOperation operation = new CreateBuildingOperation(buildings -> {}, readerFrom(List.of()));

        Output<Building> nullOutput = operation.execute(null);
        Output<Building> blankIdOutput = operation.execute(createSampleBuilding(" ", "Sede"));

        assertThat(nullOutput.isSuccess()).isFalse();
        assertThat(nullOutput.status()).isEqualTo(400);
        assertThat(blankIdOutput.isSuccess()).isFalse();
        assertThat(blankIdOutput.status()).isEqualTo(400);
    }

    @Test
    public void should_return_conflict_when_building_already_exists() {
        Building existing = createSampleBuilding("bld-01", "Sede Central");
        CreateBuildingOperation operation = new CreateBuildingOperation(buildings -> {}, readerFrom(List.of(existing)));

        Output<Building> output = operation.execute(existing);

        assertThat(output.isSuccess()).isFalse();
        assertThat(output.status()).isEqualTo(409);
        assertThat(output.error()).isEqualTo("Building already exists");
    }

    private BuildingReader readerFrom(List<Building> list) {
        return new BuildingReader() {
            @Override
            public Optional<Building> get(String id) {
                return list.stream().filter(b -> b.id().equals(id)).findFirst();
            }

            @Override
            public List<Building> getAll() {
                return list;
            }
        };
    }

    private Building createSampleBuilding(String id, String name) {
        return new Building(id, name, "Calle Mayor 12", new Organization("org-01", "Org 1", "B-111"), true);
    }
}
