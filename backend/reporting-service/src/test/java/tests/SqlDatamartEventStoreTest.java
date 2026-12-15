package tests;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.controlpresencia.architecture.model.TrackingInfo;
import software.ulpgc.controlpresencia.architecture.model.TrackingType;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlDatamartEventStore;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.dialect.SqliteDialect;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class SqlDatamartEventStoreTest {

    @TempDir
    Path tempDir;

    @Test
    public void should_persist_and_query_events_by_employee_and_date() throws Exception {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + tempDir.resolve("reporting.db"))) {
            SqlDatamartEventStore store = new SqlDatamartEventStore(conn, new SqliteDialect());
            assertThat(store.isEmpty()).isTrue();

            Instant morning = Instant.parse("2026-10-13T08:00:00Z");
            Instant afternoon = Instant.parse("2026-10-13T16:00:00Z");
            Instant otherDay = Instant.parse("2026-10-14T08:00:00Z");

            store.save(new TrackingInfo(afternoon, "emp-01", "Sede Central", TrackingType.Out));
            store.save(new TrackingInfo(morning, "emp-01", "Sede Central", TrackingType.In));
            store.save(new TrackingInfo(otherDay, "emp-01", "Sede Central", TrackingType.In));
            store.save(new TrackingInfo(morning, "emp-02", "Sede Central", TrackingType.In));

            assertThat(store.isEmpty()).isFalse();

            LocalDate targetDate = LocalDate.ofInstant(morning, ZoneId.systemDefault());
            List<TrackingInfo> results = store.getEvents("emp-01", targetDate).join();

            assertThat(results).hasSize(2);
            assertThat(results.get(0).type()).isEqualTo(TrackingType.In);
            assertThat(results.get(1).type()).isEqualTo(TrackingType.Out);
        }
    }

    @Test
    public void should_ignore_duplicate_events() throws Exception {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + tempDir.resolve("reporting-dup.db"))) {
            SqlDatamartEventStore store = new SqlDatamartEventStore(conn, new SqliteDialect());
            Instant ts = Instant.parse("2026-10-13T08:00:00Z");
            TrackingInfo event = new TrackingInfo(ts, "emp-01", "Sede Central", TrackingType.In);

            store.save(event);
            store.save(event);

            LocalDate targetDate = LocalDate.ofInstant(ts, ZoneId.systemDefault());
            assertThat(store.getEvents("emp-01", targetDate).join()).hasSize(1);
        }
    }
}
