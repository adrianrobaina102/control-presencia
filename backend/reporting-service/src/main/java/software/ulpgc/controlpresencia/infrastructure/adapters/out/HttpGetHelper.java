package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

public final class HttpGetHelper {
    private HttpGetHelper() {}

    public static <T> CompletableFuture<T> get(
            HttpClient client,
            String url,
            Function<HttpResponse<String>, T> parser,
            T fallback) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .GET()
                .timeout(Duration.ofSeconds(10))
                .build();
        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(parser)
                .exceptionally(_ -> fallback);
    }
}
