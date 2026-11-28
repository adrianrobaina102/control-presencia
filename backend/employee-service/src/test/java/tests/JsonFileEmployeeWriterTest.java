package tests;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.controlpresencia.architecture.model.*;
import software.ulpgc.controlpresencia.infrastructure.adapters.JsonEmployeeReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.JsonFileEmployeeWriter;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class JsonFileEmployeeWriterTest {

    @TempDir
    Path tempDir;

    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (date, type, ctx) -> new JsonPrimitive(date.toString()))
            .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, type, ctx) -> LocalDate.parse(json.getAsString()))
            .setPrettyPrinting()
            .create();

    @Test
    public void should_write_employees_to_json_file() {
        Path file = tempDir.resolve("employees.json");
        JsonFileEmployeeWriter writer = new JsonFileEmployeeWriter(file.toFile(), gson);
        JsonEmployeeReader reader = new JsonEmployeeReader(file.toFile(), gson);

        Employee employee = Employee.builder()
                .id("emp-01")
                .name("Adrián Robaina")
                .contact(new Contact("adrian@empresa.com", "+34 600 111 222"))
                .role(Role.EMPLOYEE)
                .contract(Contract.builder()
                        .id("CTR-01")
                        .scheduleId("SCH-OFFICE")
                        .startDate(LocalDate.of(2026, 1, 1))
                        .status(ContractStatus.ACTIVE)
                        .build())
                .build();

        writer.write(List.of(employee));

        List<Employee> result = reader.getAll();
        assertThat(result).containsExactly(employee);
    }
}
