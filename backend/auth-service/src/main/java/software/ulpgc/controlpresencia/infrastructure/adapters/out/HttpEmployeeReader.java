package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import com.google.gson.Gson;
import software.ulpgc.controlpresencia.architecture.model.EmployeeSummary;
import software.ulpgc.controlpresencia.architecture.ports.EmployeeReader;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class HttpEmployeeReader implements EmployeeReader {
    private final HttpClient httpClient;
    private final String baseUrl;
    private final Gson gson;

    public HttpEmployeeReader(HttpClient httpClient, String baseUrl, Gson gson) {
        this.httpClient = httpClient;
        this.baseUrl = baseUrl;
        this.gson = gson;
    }

    @Override
    public CompletableFuture<Optional<EmployeeSummary>> findById(String id) {
        return httpClient.sendAsync(requestWith(id), HttpResponse.BodyHandlers.ofString())
                .thenApply(this::parseUser)
                .exceptionally(_ -> Optional.empty());
    }

    private Optional<EmployeeSummary> parseUser(HttpResponse<String> response) {
        if (response.statusCode() != 200) return Optional.empty();
        EmployeeSummary employee = gson.fromJson(response.body(), EmployeeSummary.class);
        return Optional.ofNullable(employee);
    }

    private HttpRequest requestWith(String id) {
        return HttpRequest.newBuilder(URI.create(baseUrl + "/employees/" + id))
                .GET()
                .timeout(Duration.ofSeconds(10))
                .build();
    }
}
