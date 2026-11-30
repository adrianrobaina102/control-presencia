package software.ulpgc.controlpresencia.architecture.model;

public record User (String id, String passwordHash, String role) {
}
