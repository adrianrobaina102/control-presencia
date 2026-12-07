package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleReader;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleWriter;

import java.util.Optional;

public class DeleteScheduleOperation implements Operation<String, Output<Schedule>> {
    private final ScheduleWriter writer;
    private final ScheduleReader reader;

    public DeleteScheduleOperation(ScheduleWriter writer, ScheduleReader reader) {
        this.writer = writer;
        this.reader = reader;
    }

    @Override
    public Output<Schedule> execute(String id) {
        if (id == null || id.isBlank()) {
            return Output.badRequest("Invalid input");
        }
        Optional<Schedule> schedule = reader.get(id);
        if (schedule.isPresent()) {
            writer.write(reader.getAll().stream().filter(e -> !e.id().equals(id)).toList());
            return Output.ok(schedule.get());
        }
        return Output.notFound("Schedule not found");
    }
}
