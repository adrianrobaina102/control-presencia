package software.ulpgc.controlpresencia.architecture.ports;

import software.ulpgc.controlpresencia.architecture.model.User;

import java.util.List;

public interface UserWriter {
    void write(List<User> users);
}
