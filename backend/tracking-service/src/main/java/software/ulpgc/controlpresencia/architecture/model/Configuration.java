package software.ulpgc.controlpresencia.architecture.model;

public record Configuration(
        String brokerUrl,
        String brokerToken,
        String employeeServiceUrl,
        String buildingServiceUrl
) {}