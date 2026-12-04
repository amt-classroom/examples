package ch.heigvd.amt.queue;

import java.util.function.Consumer;

import jakarta.jms.ConnectionFactory;
import jakarta.jms.JMSContext;
import jakarta.jms.JMSException;
import jakarta.jms.Message;

/** Traite les messages de la file à mesure qu'ils arrivent, tant que son contexte est ouvert. */
public final class TicketConsumer implements AutoCloseable {
    private final JMSContext context;
    private final Consumer<String> handler;

    public TicketConsumer(ConnectionFactory connectionFactory, Consumer<String> handler) {
        this.handler = handler;
        context = connectionFactory.createContext();
        var queue = context.createQueue("tickets");
        var consumer = context.createConsumer(queue);
        consumer.setMessageListener(this::onMessage);
    }

    private void onMessage(Message message) {
        try {
            handler.accept(message.getBody(String.class));
        } catch (JMSException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public void close() {
        context.close();
    }
}
