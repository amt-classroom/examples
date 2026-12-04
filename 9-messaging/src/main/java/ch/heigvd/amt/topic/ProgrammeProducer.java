package ch.heigvd.amt.topic;

import jakarta.jms.ConnectionFactory;

/** Publie un changement du programme, sans savoir qui l'écoute. */
public class ProgrammeProducer {
    private final ConnectionFactory connectionFactory;

    public ProgrammeProducer(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public void publish(String text) {
        try (var context = connectionFactory.createContext()) {
            var topic = context.createTopic("programme");
            var message = context.createTextMessage(text);
            context.createProducer().send(topic, message);
        }
    }
}
