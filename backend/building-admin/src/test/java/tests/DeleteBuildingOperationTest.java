package tests;

import org.junit.jupiter.api.Test;
import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.model.Organization;
import software.ulpgc.controlpresencia.architecture.ports.BuildingReader;
import software.ulpgc.controlpresencia.architecture.ports.BuildingWriter;
import software.ulpgc.controlpresencia.architecture.operations.DeleteBuildingOperation;
import software.ulpgc.controlpresencia.architecture.operations.Output;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class DeleteBuildingOperationTest {

    @Test
    public void should_delete_building_when_exists() {
        Building b1 = createSampleBuilding("bld-01", "Sede Central");
        Building b2 = createSampleBuilding("bld-02", "Tienda Triana");
        List<Building> storage = new ArrayList<>(List.of(b1, b2));
        BuildingWriter writer = buildings -> {
            storage.clear();
            storage.addAll(buildings);
        };
        DeleteBuildingOperation operation = new DeleteBuildingOperation(writer, readerFrom(storage));

        Output<Building> output = operation.execute("bld-01");

        assertThat(output.isSuccess()).isTrue();
        assertThat(output.status()).isEqualTo(200);
        assertThat(output.result()).isEqualTo(b1);
        assertThat(storage).containsExactly(b2);
    }

    @Test
    public void should_return_bad_request_when_id_is_blank() {
        DeleteBuildingOperation operation = new DeleteBuildingOperation(buildings -> {}, readerFrom(List.of()));

        Output<Building> output = operation.execute(" ");

        assertThat(output.isSuccess()).isFalse();
        assertThat(output.status()).isEqualTo(400);
    }

    @Test
    public void should_return_not_found_when_building_does_not_exist() {
        DeleteBuildingOperation operation = new DeleteBuildingOperation(buildings -> {}, readerFrom(List.of()));

        Output<Building> output = operation.execute("bld-99");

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
