package ch.heigvd.amt.topic;

import java.util.function.Consumer;

import jakarta.jms.ConnectionFactory;
import jakarta.jms.JMSContext;
import jakarta.jms.JMSException;
import jakarta.jms.Message;

/** Reçoit aussi les messages publiés pendant que son contexte était fermé. */
public final class DurableConsumer implements AutoCloseable {
    private final JMSContext context;
    private final Consumer<String> handler;

    public DurableConsumer(ConnectionFactory connectionFactory, Consumer<String> handler) {
        this.handler = handler;
        context = connectionFactory.createContext();
        context.setClientID("main-gate");
        var topic = context.createTopic("programme");
        var consumer = context.createDurableConsumer(topic, "screen");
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
