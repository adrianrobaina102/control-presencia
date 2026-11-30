package software.ulpgc.controlpresencia.architecture.ports;

import software.ulpgc.controlpresencia.architecture.model.EmployeeSummary;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public interface EmployeeReader {
    CompletableFuture<Optional<EmployeeSummary>> findById (String id);
}
