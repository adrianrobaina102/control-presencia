package software.ulpgc.controlpresencia.architecture.operations;

import software.ulpgc.controlpresencia.architecture.model.Credentials;

public interface Operation<I, O> {
    O execute(I input);
    default O execute() {
        return this.execute(null);
    }
}
