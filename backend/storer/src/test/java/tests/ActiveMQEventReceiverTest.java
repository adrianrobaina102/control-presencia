package tests;

import org.apache.activemq.ActiveMQConnectionFactory;
import org.junit.jupiter.api.Test;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.ActiveMQBrokerConnection;
import software.ulpgc.controlpresencia.infrastructure.adapters.in.ActiveMQEventReceiver;
import software.ulpgc.controlpresencia.architecture.ports.EventReceiver;

import javax.jms.*;

import static org.assertj.core.api.Assertions.assertThat;

public class ActiveMQEventReceiverTest {

    private static final String TEST_TOPIC = "fichajes.test.receiver.topic";

    @Test
    public void should_receive_tracking_event_from_activemq_topic() throws Exception {
        String expectedMessage = "emp-01,Sede Central,In,2026-10-13T08:30:00Z";

        try (ActiveMQBrokerConnection brokerConnection = new ActiveMQBrokerConnection("storer-test-client")) {
            EventReceiver receiver = new ActiveMQEventReceiver(brokerConnection.getSession(), TEST_TOPIC, "storer-test-sub");
            sendMessageToTopic(TEST_TOPIC, expectedMessage);
            String actualMessage = receiver.receive();

            assertThat(actualMessage).isEqualTo(expectedMessage);
        }
    }

    private void sendMessageToTopic(String topicName, String text) throws Exception {
        ConnectionFactory factory = new ActiveMQConnectionFactory("tcp://localhost:61616");
        try (Connection connection = factory.createConnection()) {
            connection.start();
            try (Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE)) {
                Destination destination = session.createTopic(topicName);
                try (MessageProducer producer = session.createProducer(destination)) {
                    producer.send(session.createTextMessage(text));
                }
            }
        }
    }
}
