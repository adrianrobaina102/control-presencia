package software.ulpgc.controlpresencia.architecture.ports;

import software.ulpgc.controlpresencia.architecture.model.User;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public interface UserReader extends AutoCloseable {
    Optional<User> findById(String id) throws IOException;
    List<User> findAll() throws IOException;

    @Override
    default void close() throws Exception {}
}
