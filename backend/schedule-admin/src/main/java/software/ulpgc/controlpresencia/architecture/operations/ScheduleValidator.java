package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.model.Schedule;

public final class ScheduleValidator {
    private ScheduleValidator() {}

    public static boolean isValid(Schedule schedule) {
        return schedule != null
                && schedule.id() != null && !schedule.id().isBlank()
                && schedule.name() != null && !schedule.name().isBlank();
    }
}
