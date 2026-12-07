package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleReader;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleWriter;

import java.util.stream.Stream;

public class CreateScheduleOperation implements Operation<Schedule, Output<Schedule>> {
    private final ScheduleWriter writer;
    private final ScheduleReader reader;

    public CreateScheduleOperation(ScheduleWriter writer, ScheduleReader reader) {
        this.writer = writer;
        this.reader = reader;
    }

    @Override
    public Output<Schedule> execute(Schedule schedule) {
        if (schedule == null || schedule.id() == null || schedule.id().isBlank() || schedule.name() == null || schedule.name().isBlank())
            return Output.badRequest("Invalid schedule data");
        if (reader.get(schedule.id()).isPresent()) {
            return Output.conflict("Schedule already exists");
        }
        writer.write(Stream.concat(reader.getAll().stream(), Stream.of(schedule)).toList());
        return Output.created(schedule);
    }
}
