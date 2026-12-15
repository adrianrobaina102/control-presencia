package tests;

import org.junit.jupiter.api.Test;
import software.ulpgc.controlpresencia.architecture.model.TrackingInfo;
import software.ulpgc.controlpresencia.architecture.model.TrackingType;
import software.ulpgc.controlpresencia.architecture.operations.SyncDatamartOperation;
import software.ulpgc.controlpresencia.architecture.ports.out.EventWriter;
import software.ulpgc.controlpresencia.architecture.ports.out.HistoricalEventReader;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class SyncDatamartOperationTest {

    @Test
    public void should_seed_datamart_when_empty() {
        List<TrackingInfo> history = List.of(
                new TrackingInfo(Instant.parse("2026-10-13T08:00:00Z"), "emp-01", "Sede Central", TrackingType.In),
                new TrackingInfo(Instant.parse("2026-10-13T16:00:00Z"), "emp-01", "Sede Central", TrackingType.Out)
        );
        HistoricalEventReader source = () -> history;
        InMemoryWriter writer = new InMemoryWriter(true);

        new SyncDatamartOperation(source, writer).execute();

        assertThat(writer.saved).hasSize(2);
    }

    @Test
    public void should_skip_replay_when_datamart_already_has_data() {
        HistoricalEventReader source = () -> {
            throw new AssertionError("Should not query storer when datamart is not empty");
        };
        InMemoryWriter writer = new InMemoryWriter(false);

        new SyncDatamartOperation(source, writer).execute();

        assertThat(writer.saved).isEmpty();
    }

    private static class InMemoryWriter implements EventWriter {
        private final boolean empty;
        private final List<TrackingInfo> saved = new ArrayList<>();

        private InMemoryWriter(boolean empty) {
            this.empty = empty;
        }

        @Override
        public void save(TrackingInfo event) {
            saved.add(event);
        }

        @Override
        public boolean isEmpty() {
            return empty;
        }
    }
}
