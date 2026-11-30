package software.ulpgc.controlpresencia.architecture.usecases;

import software.ulpgc.controlpresencia.architecture.model.Credentials;

public interface UseCase<I, O> {
    O execute(I input);
    default O execute() {
        return this.execute(null);
    }
}
