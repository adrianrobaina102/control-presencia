package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;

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
        app.get("/health", ctx -> ctx.result("OK"));
        endpointSetup.accept(app);
        app.start(host, port);
        new ConsulRegistry(consul).register(serviceName, id, host, port);
    }

    private void init(JavalinConfig config) {
        config.bundledPlugins.enableCors(cors -> cors.addRule(it -> it.anyHost()));
    }
}