package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleReader;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleWriter;

public class UpdateScheduleOperation implements Operation<Schedule, Output<Schedule>> {
    private final ScheduleWriter writer;
    private final ScheduleReader reader;

    public UpdateScheduleOperation(ScheduleWriter writer, ScheduleReader reader) {
        this.writer = writer;
        this.reader = reader;
    }

    @Override
    public Output<Schedule> execute(Schedule schedule) {
        if (schedule == null || schedule.id() == null || schedule.id().isBlank()
                || schedule.name() == null || schedule.name().isBlank()) {
            return Output.badRequest("Invalid schedule data");
        }

        if (reader.get(schedule.id()).isEmpty()) {
            return Output.notFound("Schedule not found");
        }

        writer.write(reader.getAll().stream()
                .map(e -> e.id().equals(schedule.id()) ? schedule : e)
                .toList());

        return Output.ok(schedule);
    }
}
