package software.ulpgc.controlpresencia.infrastructure.adapters;

import com.google.gson.Gson;
import software.ulpgc.controlpresencia.architecture.model.User;
import software.ulpgc.controlpresencia.architecture.ports.UserWriter;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

public class JsonFileUserWriter implements UserWriter {
    private final File file;
    private final Gson gson;

    public JsonFileUserWriter(File file, Gson gson) {
        this.file = file;
        this.gson = gson;
    }

    @Override
    public void write(List<User> users) {
        try {
            String json = gson.toJson(users);
            Files.writeString(file.toPath(), json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
