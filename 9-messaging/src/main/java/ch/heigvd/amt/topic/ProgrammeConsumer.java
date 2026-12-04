package ch.heigvd.amt.topic;

import java.util.function.Consumer;

import jakarta.jms.ConnectionFactory;
import jakarta.jms.JMSContext;
import jakarta.jms.JMSException;
import jakarta.jms.Message;

/** Reçoit les messages publiés pendant que son contexte est ouvert. */
public final class ProgrammeConsumer implements AutoCloseable {
    private final JMSContext context;
    private final Consumer<String> handler;

    public ProgrammeConsumer(ConnectionFactory connectionFactory, Consumer<String> handler) {
        this.handler = handler;
        context = connectionFactory.createContext();
        var topic = context.createTopic("programme");
        var consumer = context.createConsumer(topic);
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
