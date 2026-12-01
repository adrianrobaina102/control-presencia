package software.ulpgc.controlpresencia;

import software.ulpgc.controlpresencia.architecture.model.Configuration;
import software.ulpgc.controlpresencia.architecture.ports.in.ConfigurationReader;
import software.ulpgc.controlpresencia.architecture.ports.in.DeviceReader;
import software.ulpgc.controlpresencia.architecture.ports.out.EventPublisher;
import software.ulpgc.controlpresencia.architecture.ports.processing.TrackingEventParser;
import software.ulpgc.controlpresencia.architecture.usecases.RegisterPresenceUseCase;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.JsonConfigurationReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.SwingDeviceReader;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.WebService;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.endpoints.RegisterPresenceEndPoint;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.ActiveMQBrokerConnection;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.ActiveMQEventPublisher;
import software.ulpgc.controlpresencia.infrastructure.adapters.processing.CsvTrackingEventParser;
import software.ulpgc.controlpresencia.infrastructure.adapters.processing.CsvTrackingEventSerializer;

import java.io.File;
import java.util.Arrays;

public class Main {
    public static void main(String[] args) throws Exception {
        String id = args.length > 0 ? args[0] : "ts1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7070;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";

        File configFile = new File("backend/tracking-service/configuration.json");
        if (!configFile.exists()) {
            configFile = new File("tracking-service/configuration.json");
        }
        ConfigurationReader configReader = new JsonConfigurationReader(configFile);
        Configuration config = configReader.read();

        ActiveMQBrokerConnection brokerConnection = new ActiveMQBrokerConnection(config.brokerUrl());
        EventPublisher publisher = new ActiveMQEventPublisher(brokerConnection.getSession(), "fichajes.queue", new CsvTrackingEventSerializer());
        TrackingEventParser parser = new CsvTrackingEventParser();

        if (Arrays.asList(args).contains("--swing")) {
            SwingDeviceReader deviceReader = new SwingDeviceReader();
            RegisterPresenceUseCase swingUseCase = new RegisterPresenceUseCase(publisher, deviceReader, parser);
            deviceReader.execute(e -> swingUseCase.execute(null));
        }

        new WebService("tracking_service_v1", id, host, port, consul, app -> {
            app.post("/events", context -> {
                DeviceReader httpReader = () -> context.queryParam("event");
                RegisterPresenceUseCase httpUseCase = new RegisterPresenceUseCase(publisher, httpReader, parser);
                new RegisterPresenceEndPoint(httpUseCase, context).execute();
            });
            app.get("/events", context -> {
                DeviceReader httpReader = () -> context.queryParam("event");
                RegisterPresenceUseCase httpUseCase = new RegisterPresenceUseCase(publisher, httpReader, parser);
                new RegisterPresenceEndPoint(httpUseCase, context).execute();
            });
        }).start();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                brokerConnection.close();
            } catch (Exception ignored) {}
        }));
    }
}
