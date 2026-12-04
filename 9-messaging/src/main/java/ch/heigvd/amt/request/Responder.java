package ch.heigvd.amt.request;

import jakarta.jms.ConnectionFactory;
import jakarta.jms.JMSContext;
import jakarta.jms.JMSException;
import jakarta.jms.Message;

/** Répond à chaque demande, sur la file que la demande désigne. */
public final class Responder implements AutoCloseable {
    private final JMSContext context;

    public Responder(ConnectionFactory connectionFactory) {
        context = connectionFactory.createContext();
        var requests = context.createQueue("availability");
        context.createConsumer(requests).setMessageListener(this::onMessage);
    }

    private void onMessage(Message request) {
        try {
            var stage = request.getBody(String.class);
            var reply = stage + ": 120 tickets left";
            context.createProducer().send(request.getJMSReplyTo(), reply);
        } catch (JMSException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public void close() {
        context.close();
    }
}
