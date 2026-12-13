package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import com.google.gson.Gson;
import software.ulpgc.controlpresencia.architecture.model.EmployeeInfo;
import software.ulpgc.controlpresencia.architecture.ports.out.EmployeeReader;

import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class HttpEmployeeReader implements EmployeeReader {
    private record ContractPayload(String scheduleId) {}
    private record EmployeePayload(String id, String name, ContractPayload contract) {}

    private final HttpClient client;
    private final String baseUrl;
    private final Gson gson;

    public HttpEmployeeReader(HttpClient client, String baseUrl, Gson gson) {
        this.client = client;
        this.baseUrl = baseUrl;
        this.gson = gson;
    }

    @Override
    public CompletableFuture<Optional<EmployeeInfo>> get(String id) {
        return HttpGetHelper.get(client, baseUrl + "/employees/" + id, this::parseEmployee, Optional.empty());
    }

    private Optional<EmployeeInfo> parseEmployee(HttpResponse<String> response) {
        if (response.statusCode() != 200) return Optional.empty();
        EmployeePayload payload = gson.fromJson(response.body(), EmployeePayload.class);
        if (payload == null || payload.contract() == null) return Optional.empty();
        return Optional.of(new EmployeeInfo(payload.id(), payload.name(), payload.contract().scheduleId()));
    }
}
