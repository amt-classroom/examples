package ch.heigvd.amt.acknowledgement;

import java.util.function.Consumer;

import jakarta.jms.ConnectionFactory;
import jakarta.jms.JMSContext;
import jakarta.jms.JMSException;

/** Acquitte un message une fois traité : un échec avant l'acquittement le laisse au broker. */
public class ClientAcknowledge {
    private final ConnectionFactory connectionFactory;

    public ClientAcknowledge(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public void receive(Consumer<String> handler) throws JMSException {
        try (var context = connectionFactory.createContext(
                JMSContext.CLIENT_ACKNOWLEDGE)) {
            var queue = context.createQueue("tickets");
            var consumer = context.createConsumer(queue);

            var message = consumer.receive();
            handler.accept(message.getBody(String.class));
            message.acknowledge();
        }
    }
}
