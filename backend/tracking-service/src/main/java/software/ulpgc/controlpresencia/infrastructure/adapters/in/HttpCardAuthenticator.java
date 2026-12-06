package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import com.google.gson.Gson;
import software.ulpgc.controlpresencia.architecture.ports.in.CardAuthenticator;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class HttpCardAuthenticator implements CardAuthenticator {
    private final HttpClient httpClient;
    private final String authUrl;
    private final Gson gson;

    public HttpCardAuthenticator(HttpClient httpClient, String authUrl, Gson gson) {
        this.httpClient = httpClient;
        this.authUrl = authUrl;
        this.gson = gson;
    }

    @Override
    public CompletableFuture<Boolean> authenticate(String employeeId, String pin) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(authUrl + "/login"))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(Map.of("id", employeeId, "password", pin))))
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(res -> res.statusCode() == 200)
                .exceptionally(_ -> false);
    }
}
