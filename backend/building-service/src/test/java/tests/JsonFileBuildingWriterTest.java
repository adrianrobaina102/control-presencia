package tests;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.model.Organization;
import software.ulpgc.controlpresencia.infrastructure.adapters.JsonBuildingReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.JsonFileBuildingWriter;

import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class JsonFileBuildingWriterTest {

    @TempDir
    Path tempDir;

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    @Test
    public void should_write_buildings_to_json_file() {
        Path file = tempDir.resolve("buildings.json");
        JsonFileBuildingWriter writer = new JsonFileBuildingWriter(file.toFile(), gson);
        JsonBuildingReader reader = new JsonBuildingReader(file.toFile(), gson);

        Building building = new Building(
                "bld-01",
                "Sede Central",
                "Calle Mayor de Triana 12",
                new Organization("org-01", "Servicios Globales Canarios S.L.", "B-35123456"),
                true
        );

        writer.write(List.of(building));

        List<Building> result = reader.getAll();
        assertThat(result).containsExactly(building);
    }
}
