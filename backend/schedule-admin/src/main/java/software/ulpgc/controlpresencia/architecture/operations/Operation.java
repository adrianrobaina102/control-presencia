package software.ulpgc.controlpresencia.architecture.operations;

public interface Operation<I, O> {
    O execute(I input);

    default O execute() {
        return this.execute(null);
    }
}
