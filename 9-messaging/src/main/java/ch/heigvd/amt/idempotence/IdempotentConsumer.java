package ch.heigvd.amt.idempotence;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

import jakarta.jms.ConnectionFactory;
import jakarta.jms.JMSContext;
import jakarta.jms.JMSException;
import jakarta.jms.Message;

/** Traite une réservation une seule fois, même si son message arrive deux fois. */
public final class IdempotentConsumer implements AutoCloseable {
    private final JMSContext context;
    private final Consumer<String> handler;
    private final Set<String> done = new HashSet<>();

    public IdempotentConsumer(ConnectionFactory connectionFactory, Consumer<String> handler) {
        this.handler = handler;
        context = connectionFactory.createContext();
        var queue = context.createQueue("tickets");
        context.createConsumer(queue).setMessageListener(this::onMessage);
    }

    private void onMessage(Message message) {
        try {
            var reservation = message.getStringProperty("reservation");
            if (done.contains(reservation)) {
                return;
            }
            handler.accept(message.getBody(String.class));
            done.add(reservation);
        } catch (JMSException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public void close() {
        context.close();
    }
}
