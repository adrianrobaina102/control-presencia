package software.ulpgc.controlpresencia.infrastructure.adapters.in;
import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.function.Consumer;

public class WebService {
    private final String serviceName;
    private final String id;
    private final String host;
    private final int port;
    private final String consul;
    private final Consumer<Javalin> endpointSetup;

    public WebService(String serviceName, String id, String host, int port, String consul, Consumer<Javalin> endpointSetup) {
        this.serviceName = serviceName;
        this.id = id;
        this.host = host;
        this.port = port;
        this.consul = consul;
        this.endpointSetup = endpointSetup;
    }

    public void start() {
        Javalin app = Javalin.create(this::init);
        app.get("/health", this::health);
        endpointSetup.accept(app);
        app.start(host, port);
        try {
            register();
            System.out.println("Registered: " + id + " (" + serviceName + ") as " + host() + ":" + port);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void init(JavalinConfig config) {
        config.bundledPlugins.enableCors(cors -> cors.addRule(it -> it.anyHost()));
    }

    private void health(Context context) {
        context.result("OK");
    }

    private void register() {
        try (HttpClient client = HttpClient.newHttpClient()) {
            client.sendAsync(requestWith(json()), HttpResponse.BodyHandlers.ofString());
        }
    }

    private HttpRequest requestWith(String json) {
        return HttpRequest
                .newBuilder(URI.create(consul).resolve("/v1/agent/service/register"))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();
    }

    private String host() {
        return isLocalHost() ? "host.docker.internal" : host;
    }

    private boolean isLocalHost() {
        return "localhost".equals(host) || "127.0.0.1".equals(host) || "0.0.0.0".equals(host);
    }

    private String healthUrl() {
        return "http://" + host() + ":" + port + "/health";
    }

    private String json() {
        return new Gson().toJson(Map.of(
                "ID", id,
                "Name", serviceName,
                "Address", host(),
                "Port", port,
                "Check", Map.of(
                        "HTTP", healthUrl(),
                        "Interval", "5s",
                        "Timeout", "2s",
                        "DeregisterCriticalServiceAfter", "10m"
                )
        ));
    }
}

