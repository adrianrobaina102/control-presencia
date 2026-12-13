package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import com.google.gson.Gson;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

public class ConsulRegistry {
    private final String consulUrl;

    public ConsulRegistry(String consulUrl) {
        this.consulUrl = consulUrl;
    }

    public void register(String serviceName, String id, String host, int port) {
        String advertisedHost = resolveHost(host);
        try (HttpClient client = HttpClient.newHttpClient()) {
            client.sendAsync(requestWith(payload(serviceName, id, advertisedHost, port)), HttpResponse.BodyHandlers.ofString());
            System.out.println("Registered: " + id + " (" + serviceName + ") as " + advertisedHost + ":" + port);
        }
    }

    private HttpRequest requestWith(String json) {
        return HttpRequest.newBuilder(URI.create(consulUrl).resolve("/v1/agent/service/register"))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();
    }

    private String resolveHost(String host) {
        return ("localhost".equals(host) || "127.0.0.1".equals(host) || "0.0.0.0".equals(host))
                ? "host.docker.internal" : host;
    }

    private String payload(String serviceName, String id, String host, int port) {
        return new Gson().toJson(Map.of(
                "ID", id, "Name", serviceName, "Address", host, "Port", port,
                "Check", Map.of("HTTP", "http://" + host + ":" + port + "/health", "Interval", "5s", "Timeout", "2s", "DeregisterCriticalServiceAfter", "10m")
        ));
    }
}