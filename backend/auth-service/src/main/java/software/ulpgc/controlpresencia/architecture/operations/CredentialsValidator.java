package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.model.Credentials;

public final class CredentialsValidator {
    private CredentialsValidator() {}

    public static boolean isValid(Credentials credentials) {
        return credentials != null
                && credentials.id() != null && !credentials.id().isBlank()
                && credentials.password() != null && !credentials.password().isBlank();
    }
}
