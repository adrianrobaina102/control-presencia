package software.ulpgc.controlpresencia;

import com.google.gson.Gson;
import software.ulpgc.controlpresencia.architecture.ports.EventReader;
import software.ulpgc.controlpresencia.architecture.ports.EventReceiver;
import software.ulpgc.controlpresencia.architecture.ports.EventWriter;
import software.ulpgc.controlpresencia.architecture.operations.GetEventsOperation;
import software.ulpgc.controlpresencia.architecture.operations.StoreEventOperation;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.*;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.*;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.GetEventsEndPoint;

import java.io.File;
import java.util.concurrent.atomic.AtomicBoolean;

public class Main {
    public static void main(String[] args) throws Exception {
        String id = args.length > 0 ? args[0] : "st1";
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 7071;
        String consul = args.length > 3 ? args[3] : "http://localhost:8500";
        String brokerUrl = args.length > 4 ? args[4] : System.getenv().getOrDefault("ACTIVEMQ_URL", "tcp://localhost:61616");

        ActiveMQBrokerConnection connection = new ActiveMQBrokerConnection(brokerUrl, "storer-" + id);
        EventReceiver receiver = new ActiveMQEventReceiver(connection.getSession(), "fichajes.topic", "storer-sub");
        File storeDir = new File("store");
        Gson gson = new Gson();
        EventWriter writer = new FileEventWriter(storeDir, gson);
        EventReader reader = new FileEventReader(storeDir);

        StoreEventOperation storeOperation = new StoreEventOperation(writer);
        GetEventsOperation getEventsOperation = new GetEventsOperation(reader);

        new WebService("storer_v1", id, host, port, consul, app -> {
            app.get("/", context -> new GetEventsEndPoint(getEventsOperation, context).execute());
            app.get("/events", context -> new GetEventsEndPoint(getEventsOperation, context).execute());
        }).start();

        AtomicBoolean running = new AtomicBoolean(true);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            running.set(false);
            try {
                connection.close();
            } catch (Exception ignored) {}
        }));

        System.out.println("Storer encendido. Escuchando nuevos fichajes del topic...");
        while (running.get()) {
            try {
                String message = receiver.receive();
                if (message != null) {
                    System.out.println("Message received from topic: " + message);
                    storeOperation.execute(message);
                }
            } catch (Exception e) {
                if (running.get()) {
                    System.err.println("Error processing event in storer: " + e.getMessage());
                }
            }
        }
    }
}
