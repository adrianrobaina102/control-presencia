package tests;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.controlpresencia.architecture.model.DayOfWeek;
import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.model.ShiftType;
import software.ulpgc.controlpresencia.architecture.model.TimeInterval;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlScheduleReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlScheduleWriter;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.dialect.SqliteDialect;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class SqlScheduleWriterTest {

    @TempDir
    Path tempDir;

    @Test
    public void should_write_schedules_to_database() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + tempDir.resolve("schedules.db").toAbsolutePath())) {
            SqliteDialect dialect = new SqliteDialect();
            try (SqlScheduleWriter writer = new SqlScheduleWriter(connection, dialect);
                 SqlScheduleReader reader = new SqlScheduleReader(connection, dialect)) {

                Schedule schedule = sampleSchedule("SCH-01", "Jornada Continua");
                writer.write(List.of(schedule));

                List<Schedule> result = reader.getAll();
                assertThat(result).containsExactly(schedule);
            }
        }
    }

    @Test
    public void should_replace_existing_schedules_on_subsequent_write() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + tempDir.resolve("schedules.db").toAbsolutePath())) {
            SqliteDialect dialect = new SqliteDialect();
            try (SqlScheduleWriter writer = new SqlScheduleWriter(connection, dialect);
                 SqlScheduleReader reader = new SqlScheduleReader(connection, dialect)) {

                Schedule first = sampleSchedule("SCH-01", "Jornada Continua");
                Schedule second = sampleSchedule("SCH-02", "Jornada Partida");
                writer.write(List.of(first, second));

                Schedule updated = sampleSchedule("SCH-01", "Jornada Actualizada");
                writer.write(List.of(updated));

                List<Schedule> result = reader.getAll();
                assertThat(result).containsExactly(updated);
            }
        }
    }

    private Schedule sampleSchedule(String id, String name) {
        return Schedule.builder()
                .id(id)
                .name(name)
                .courtesyMinutes(10)
                .exitMarginMinutes(5)
                .intervals(List.of(new TimeInterval(LocalTime.of(8, 0), LocalTime.of(16, 0))))
                .type(ShiftType.CONTINUOUS)
                .days(List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY))
                .build();
    }
}
