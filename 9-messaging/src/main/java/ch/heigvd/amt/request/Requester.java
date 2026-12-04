package ch.heigvd.amt.request;

import jakarta.jms.ConnectionFactory;

/** Envoie une demande, puis attend la réponse sur une file temporaire. */
public class Requester {
    private final ConnectionFactory connectionFactory;

    public Requester(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    /** La réponse, ou null si elle n'arrive pas en deux secondes. */
    public String ask(String stage) {
        try (var context = connectionFactory.createContext()) {
            var requests = context.createQueue("availability");
            var replies = context.createTemporaryQueue();
            context.createProducer()
                    .setJMSReplyTo(replies)
                    .send(requests, stage);
            return context.createConsumer(replies)
                    .receiveBody(String.class, 2000);
        }
    }
}
