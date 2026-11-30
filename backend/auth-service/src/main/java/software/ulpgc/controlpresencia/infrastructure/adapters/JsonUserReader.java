package software.ulpgc.controlpresencia.infrastructure.adapters;

import com.google.gson.Gson;
import software.ulpgc.controlpresencia.architecture.model.User;
import software.ulpgc.controlpresencia.architecture.ports.UserReader;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class JsonUserReader implements UserReader {
    private final File file;
    private final Gson gson;

    public JsonUserReader(File file, Gson gson) {
        this.file = file;
        this.gson = gson;
    }

    @Override
    public Optional<User> findById(String id) {
        return findAll().stream().filter(u -> u.id().equals(id)).findFirst();
    }

    @Override
    public List<User> findAll() {
        try (FileReader reader = new FileReader(file, StandardCharsets.UTF_8)) {
            User[] users = gson.fromJson(reader, User[].class);
            return users == null ? List.of() : Arrays.asList(users);
        } catch (IOException e) {
            return List.of();
        }
    }
}
