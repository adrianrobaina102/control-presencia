package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.model.Schedule;
import software.ulpgc.controlpresencia.architecture.ports.ScheduleLister;

import java.util.List;

public class ListSchedulesOperation implements Operation<Void, Output<List<Schedule>>> {
    private final ScheduleLister scheduleReader;

    public ListSchedulesOperation(ScheduleLister scheduleReader) {
        this.scheduleReader = scheduleReader;
    }

    @Override
    public Output<List<Schedule>> execute(Void input) {
        List<Schedule> all = this.scheduleReader.getAll();
        return Output.ok(all);
    }
}
