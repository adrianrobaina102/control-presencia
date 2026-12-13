package tests;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.controlpresencia.architecture.ports.EventWriter;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.FileEventWriter;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

public class FileEventWriterTest {

    @TempDir
    Path tempDir;

    private final Gson gson = new Gson();

    @Test
    public void should_create_jsonl_file_in_directory_matching_event_date() {
        EventWriter writer = new FileEventWriter(tempDir.toFile(), gson);
        writer.write(createSampleEventText());

        Path expectedFile = tempDir.resolve("2026").resolve("10").resolve("20261013.jsonl");

        assertThat(expectedFile).exists().isRegularFile();
    }

    @Test
    public void should_write_json_line_with_event_data() {
        EventWriter writer = new FileEventWriter(tempDir.toFile(), gson);
        writer.write(createSampleEventText());

        Path expectedFile = tempDir.resolve("2026").resolve("10").resolve("20261013.jsonl");

        assertThat(expectedFile).content()
                .contains("[\"2026-10-13T08:30:00Z\",\"emp-01\",\"Sede Central\",\"In\"]");
    }

    @Test
    public void should_append_multiple_events_to_the_same_jsonl_file() {
        EventWriter writer = new FileEventWriter(tempDir.toFile(), gson);

        writer.write(createSampleEventText());
        writer.write(createSampleEventText());

        Path expectedFile = tempDir.resolve("2026").resolve("10").resolve("20261013.jsonl");

        assertThat(expectedFile).content().hasLineCount(2);
    }

    private String createSampleEventText() {
        return "2026-10-13T08:30:00Z;emp-01;Sede Central;In";
    }
}
