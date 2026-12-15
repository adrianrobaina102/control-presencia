package software.ulpgc.controlpresencia.architecture.model;

import java.time.Instant;

public record TrackingInfo(Instant ts, String employeeId, String place, TrackingType type) {
    public static TrackingInfo fromFields(String[] fields) {
        return new TrackingInfo(
                Instant.parse(fields[0].trim()),
                fields[1].trim(),
                fields[2].trim(),
                TrackingType.valueOf(fields[3].trim())
        );
    }
}
