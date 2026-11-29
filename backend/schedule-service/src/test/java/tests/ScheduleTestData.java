package tests;

import software.ulpgc.controlpresencia.architecture.model.DayOfWeek;
import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.model.ShiftType;
import software.ulpgc.controlpresencia.architecture.model.TimeInterval;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleReader;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

final class ScheduleTestData {
    private ScheduleTestData() {}

    static Schedule schedule(String id, String name) {
        return Schedule.builder()
                .id(id)
                .name(name)
                .courtesyMinutes(10)
                .exitMarginMinutes(5)
                .intervals(List.of(new TimeInterval(LocalTime.of(8, 0), LocalTime.of(16, 0))))
                .type(ShiftType.CONTINUOUS)
                .days(List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY))
                .build();
    }

    static ScheduleReader readerFrom(List<Schedule> list) {
        return new ScheduleReader() {
            @Override
            public Optional<Schedule> get(String id) {
                return list.stream().filter(s -> s.id().equals(id)).findFirst();
            }

            @Override
            public List<Schedule> getAll() {
                return list;
            }
        };
    }
}
