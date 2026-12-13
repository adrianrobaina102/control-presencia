package software.ulpgc.controlpresencia.architecture.ports;

public interface EmployeeReader extends EmployeeFinder, EmployeeLister, AutoCloseable {
    @Override
    default void close() throws Exception {}
}
