package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import software.ulpgc.controlpresencia.architecture.model.Configuration;
import software.ulpgc.controlpresencia.architecture.ports.in.ConfigurationReader;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class JsonConfigurationReader implements ConfigurationReader {
    private final File configurationFile;

    public JsonConfigurationReader(File configurationFile) {
        this.configurationFile = configurationFile;
    }

    @Override
    public Configuration read() {
        try {
            String jsonString = Files.readString(configurationFile.toPath());
            Gson gson = new GsonBuilder()
                    .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_DASHES)
                    .create();
            return gson.fromJson(jsonString, Configuration.class);
        } catch (IOException | JsonSyntaxException e) {
            throw new RuntimeException("Could not read configuration from " + configurationFile.getPath(), e);
        }
    }
}
