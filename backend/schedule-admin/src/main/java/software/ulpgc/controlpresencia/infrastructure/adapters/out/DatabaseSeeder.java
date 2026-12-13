package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import software.ulpgc.controlpresencia.architecture.model.DayOfWeek;
import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.model.ShiftType;
import software.ulpgc.controlpresencia.architecture.model.TimeInterval;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleReader;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleWriter;

import java.time.LocalTime;
import java.util.List;

public final class DatabaseSeeder {
    private DatabaseSeeder() {}

    public static void seedIfEmpty(ScheduleReader reader, ScheduleWriter writer) {
        if (!reader.getAll().isEmpty()) return;
        writer.write(List.of(
                schedule("SCH-OFFICE-CONTINUOUS", "Jornada Continua - Oficina Tecnologica", 10, 5,
                        List.of(new TimeInterval(LocalTime.of(8, 0), LocalTime.of(16, 0))),
                        ShiftType.CONTINUOUS, List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY)),
                schedule("SCH-STORE-SPLIT", "Jornada Partida - Tienda y Comercio", 10, 5,
                        List.of(new TimeInterval(LocalTime.of(9, 30), LocalTime.of(13, 30)), new TimeInterval(LocalTime.of(16, 30), LocalTime.of(20, 30))),
                        ShiftType.SPLIT, List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY)),
                schedule("SCH-HOSPITAL-SHIFT", "Turnos Rotativos 24/7 - Complejo Hospitalario", 5, 5,
                        List.of(new TimeInterval(LocalTime.of(7, 0), LocalTime.of(15, 0)), new TimeInterval(LocalTime.of(15, 0), LocalTime.of(23, 0))),
                        ShiftType.ROTATING, List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY))
        ));
    }

    private static Schedule schedule(String id, String name, int courtesy, int margin, List<TimeInterval> intervals, ShiftType type, List<DayOfWeek> days) {
        return Schedule.builder().id(id).name(name).courtesyMinutes(courtesy).exitMarginMinutes(margin).intervals(intervals).type(type).days(days).build();
    }
}
