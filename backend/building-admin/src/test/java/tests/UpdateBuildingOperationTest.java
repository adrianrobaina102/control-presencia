package tests;

import org.junit.jupiter.api.Test;
import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.model.Organization;
import software.ulpgc.controlpresencia.architecture.ports.BuildingReader;
import software.ulpgc.controlpresencia.architecture.ports.BuildingWriter;
import software.ulpgc.controlpresencia.architecture.operations.Output;
import software.ulpgc.controlpresencia.architecture.operations.UpdateBuildingOperation;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class UpdateBuildingOperationTest {

    @Test
    public void should_update_building_when_exists() {
        Building existing = createSampleBuilding("bld-01", "Sede Central");
        Building updated = createSampleBuilding("bld-01", "Sede Norte");
        List<Building> storage = new ArrayList<>(List.of(existing));
        BuildingWriter writer = buildings -> {
            storage.clear();
            storage.addAll(buildings);
        };
        UpdateBuildingOperation operation = new UpdateBuildingOperation(writer, readerFrom(storage));

        Output<Building> output = operation.execute(updated);

        assertThat(output.isSuccess()).isTrue();
        assertThat(output.status()).isEqualTo(200);
        assertThat(output.result().name()).isEqualTo("Sede Norte");
        assertThat(storage).containsExactly(updated);
    }

    @Test
    public void should_return_bad_request_when_building_data_is_invalid() {
        UpdateBuildingOperation operation = new UpdateBuildingOperation(buildings -> {}, readerFrom(List.of()));

        Output<Building> output = operation.execute(null);

        assertThat(output.isSuccess()).isFalse();
        assertThat(output.status()).isEqualTo(400);
    }

    @Test
    public void should_return_not_found_when_building_does_not_exist() {
        UpdateBuildingOperation operation = new UpdateBuildingOperation(buildings -> {}, readerFrom(List.of()));

        Output<Building> output = operation.execute(createSampleBuilding("bld-99", "Desconocido"));

        assertThat(output.isSuccess()).isFalse();
        assertThat(output.status()).isEqualTo(404);
        assertThat(output.error()).isEqualTo("Building not found");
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
