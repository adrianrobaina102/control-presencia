package software.ulpgc.controlpresencia.architecture.ports;

public interface BuildingReader extends BuildingFinder, BuildingLister, AutoCloseable {
    @Override
    default void close() throws Exception {}
}
