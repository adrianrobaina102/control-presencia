package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import software.ulpgc.controlpresencia.architecture.model.User;
import software.ulpgc.controlpresencia.architecture.ports.UserReader;
import software.ulpgc.controlpresencia.architecture.ports.UserWriter;

import java.io.IOException;
import java.util.List;

public final class DatabaseSeeder {
    private DatabaseSeeder() {}

    public static void seedIfEmpty(UserReader reader, UserWriter writer) throws IOException {
        if (!reader.findAll().isEmpty()) return;
        writer.write(List.of(
                new User("admin", "8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918", "ADMIN"),
                new User("emp-test", "9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08", "EMPLOYEE"),
                new User("emp-test2", "03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4", "EMPLOYEE")
        ));
    }
}
