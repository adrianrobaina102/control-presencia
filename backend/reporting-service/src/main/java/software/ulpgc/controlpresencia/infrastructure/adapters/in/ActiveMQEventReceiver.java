package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import software.ulpgc.controlpresencia.architecture.ports.in.EventReceiver;

import javax.jms.*;

public class ActiveMQEventReceiver implements EventReceiver {
    private final Session session;
    private final MessageConsumer consumer;

    public ActiveMQEventReceiver(Session session, String topicName, String subscriptionName) throws JMSException {
        this.session = session;
        Topic topic = this.session.createTopic(topicName);
        this.consumer = session.createDurableConsumer(topic, subscriptionName);
    }

    @Override
    public String receive() {
        try {
            Message message = this.consumer.receive(2000);
            return message == null ? null : readAndAcknowledge(message);
        } catch (JMSException e) {
            throw new RuntimeException(e);
        }
    }

    private String readAndAcknowledge(Message message) throws JMSException {
        String text = ((TextMessage) message).getText();
        message.acknowledge();
        return text;
    }
}
