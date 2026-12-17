package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import org.apache.activemq.ActiveMQConnectionFactory;

import javax.jms.JMSException;
import javax.jms.Session;
import javax.jms.Connection;
import java.util.List;

public class ActiveMQBrokerConnection implements AutoCloseable {
    private final Connection connection;
    private final Session session;

    public ActiveMQBrokerConnection(String brokerUrl, String clientId) throws JMSException {
        ActiveMQConnectionFactory broker = new ActiveMQConnectionFactory(brokerUrl);
        broker.setTrustedPackages(List.of());
        this.connection = broker.createConnection();
        this.connection.setClientID(clientId);
        this.connection.start();
        this.session = this.connection.createSession(false, Session.CLIENT_ACKNOWLEDGE);
    }

    public Session getSession() {
        return this.session;
    }

    @Override
    public void close() throws Exception {
        this.session.close();
        this.connection.close();
    }
}
