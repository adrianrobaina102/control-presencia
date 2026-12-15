package tests;

import org.apache.activemq.ActiveMQConnectionFactory;
import org.junit.jupiter.api.Test;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.ActiveMQBrokerConnection;
import software.ulpgc.controlpresencia.infrastructure.adapters.out.ActiveMQEventPublisher;
import software.ulpgc.controlpresencia.infrastructure.adapters.processing.CsvTrackingEventSerializer;
import software.ulpgc.controlpresencia.architecture.model.*;
import software.ulpgc.controlpresencia.architecture.ports.out.EventPublisher;

import javax.jms.*;
import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

public class ActiveMQEventPublisherTest {

    private static final String TEST_TOPIC = "fichajes.test.topic";

    @Test
    public void should_send_tracking_event_to_activemq_topic() throws Exception {
        ConnectionFactory factory = new ActiveMQConnectionFactory("tcp://localhost:61616");
        try (Connection connection = factory.createConnection()) {
            connection.start();
            try (Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE)) {
                Topic destination = session.createTopic(TEST_TOPIC);
                try (MessageConsumer consumer = session.createConsumer(destination)) {
                    try (ActiveMQBrokerConnection brokerConnection = new ActiveMQBrokerConnection()) {
                        EventPublisher publisher = new ActiveMQEventPublisher(brokerConnection.getSession(), TEST_TOPIC, new CsvTrackingEventSerializer());
                        publisher.publish(createSampleTrackingEvent());
                    }

                    Message message = consumer.receive(2000);

                    assertThat(message).isNotNull();
                    assertThat(message).isInstanceOf(TextMessage.class);

                    String text = ((TextMessage) message).getText();
                    assertThat(text).contains("emp-01")
                            .contains("Sede Central")
                            .contains("In");
                }
            }
        }
    }

    private TrackingEvent createSampleTrackingEvent() {
        Contact contact = new Contact("600000000", "adrian@ulpgc.es", LocalDate.of(2026, 1, 1));
        Employee employee = new Employee("emp-01", "Adrián", contact);
        Place place = new Place("hq-01", "Sede Central");
        Instant timestamp = Instant.parse("2026-10-13T08:30:00Z");

        return new TrackingEvent(timestamp, employee, place, TrackingType.In);
    }
}
