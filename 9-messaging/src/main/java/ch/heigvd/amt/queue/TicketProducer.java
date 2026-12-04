package ch.heigvd.amt.queue;

import jakarta.jms.ConnectionFactory;

/** Envoie un message à la file, sans attendre qu'il soit traité. */
public class TicketProducer {
    private final ConnectionFactory connectionFactory;

    public TicketProducer(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public void send(String text) {
        try (var context = connectionFactory.createContext()) {
            var queue = context.createQueue("tickets");
            var message = context.createTextMessage(text);
            context.createProducer().send(queue, message);
        }
    }
}
