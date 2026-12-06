package software.ulpgc.controlpresencia.architecture.ports.in;

import java.util.concurrent.CompletableFuture;

public interface CardAuthenticator {
    CompletableFuture<Boolean> authenticate(String employeeId, String pin);
}
