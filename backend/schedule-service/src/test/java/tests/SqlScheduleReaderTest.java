package tests;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.controlpresencia.architecture.model.DayOfWeek;
import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.model.ShiftType;
import software.ulpgc.controlpresencia.architecture.model.TimeInterval;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.SqlScheduleReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.dialect.SqliteDialect;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class SqlScheduleReaderTest {

    @TempDir
    Path tempDir;

    @Test
    public void should_read_schedules_from_database() throws Exception {
        try (Connection connection = openDatabaseWithSchema()) {
            insertSchedule(connection, "SCH-01", "Jornada Continua", 10, 5,
                    "08:00-16:00", "CONTINUOUS", "MONDAY,TUESDAY,WEDNESDAY,THURSDAY,FRIDAY");

            try (SqlScheduleReader reader = new SqlScheduleReader(connection, new SqliteDialect())) {
                List<Schedule> schedules = reader.getAll();

                assertThat(schedules).hasSize(1);
                Schedule schedule = schedules.get(0);
                assertThat(schedule.id()).isEqualTo("SCH-01");
                assertThat(schedule.name()).isEqualTo("Jornada Continua");
                assertThat(schedule.courtesyMinutes()).isEqualTo(10);
                assertThat(schedule.exitMarginMinutes()).isEqualTo(5);
                assertThat(schedule.intervals()).containsExactly(new TimeInterval(LocalTime.of(8, 0), LocalTime.of(16, 0)));
                assertThat(schedule.type()).isEqualTo(ShiftType.CONTINUOUS);
                assertThat(schedule.days()).containsExactly(
                        DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY
                );
            }
        }
    }

    @Test
    public void should_find_schedule_by_id() throws Exception {
        try (Connection connection = openDatabaseWithSchema()) {
            insertSchedule(connection, "SCH-01", "Jornada Continua", 10, 5,
                    "08:00-16:00", "CONTINUOUS", "MONDAY,TUESDAY");
            insertSchedule(connection, "SCH-02", "Jornada Partida", 10, 5,
                    "09:30-13:30,16:30-20:30", "SPLIT", "MONDAY,TUESDAY,SATURDAY");

            try (SqlScheduleReader reader = new SqlScheduleReader(connection, new SqliteDialect())) {
                Optional<Schedule> schedule = reader.get("SCH-02");
                assertThat(schedule).isPresent();
                assertThat(schedule.get().name()).isEqualTo("Jornada Partida");
                assertThat(schedule.get().intervals()).hasSize(2);

                Optional<Schedule> missing = reader.get("SCH-99");
                assertThat(missing).isEmpty();
            }
        }
    }

    private Connection openDatabaseWithSchema() throws Exception {
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + tempDir.resolve("schedules.db").toAbsolutePath());
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS schedules (
                        id TEXT PRIMARY KEY,
                        name TEXT NOT NULL,
                        courtesy_minutes INTEGER NOT NULL,
                        exit_margin_minutes INTEGER NOT NULL,
                        intervals TEXT NOT NULL,
                        type TEXT NOT NULL,
                        days TEXT NOT NULL
                    )
                    """);
        }
        return connection;
    }

    private void insertSchedule(Connection connection, String id, String name, int courtesyMinutes,
                                int exitMarginMinutes, String intervals, String type, String days) throws Exception {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(String.format(
                    "INSERT INTO schedules (id, name, courtesy_minutes, exit_margin_minutes, intervals, type, days) VALUES ('%s', '%s', %d, %d, '%s', '%s', '%s')",
                    id, name, courtesyMinutes, exitMarginMinutes, intervals, type, days));
        }
    }
}
