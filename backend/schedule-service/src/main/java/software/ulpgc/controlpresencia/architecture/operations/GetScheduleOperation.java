package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleFinder;

import java.util.Optional;

public class GetScheduleOperation implements Operation<String, Output<Schedule>> {
    private final ScheduleFinder scheduleReader;

    public GetScheduleOperation(ScheduleFinder scheduleReader) {
        this.scheduleReader = scheduleReader;
    }


    @Override
    public Output<Schedule> execute(String id) {
        Optional<Schedule> schedule = this.scheduleReader.get(id);
        return schedule.map(Output::ok).orElseGet(() -> Output.notFound("Schedule not found"));
    }
}
