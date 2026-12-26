package software.ulpgc.controlpresencia.architecture.model;

import java.time.Duration;
import java.time.LocalTime;

public record TimeInterval(LocalTime start, LocalTime end) {
    public int durationMinutes() {
        int minutes = (int) Duration.between(start, end).toMinutes();
        return minutes < 0 ? minutes + 24 * 60 : minutes;
    }
}
