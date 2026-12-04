package ch.heigvd.amt.injection;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.jms.ConnectionFactory;

/** Envoie à la file par l'interface injectée. */
@ApplicationScoped
public class TicketService {
    @Inject ConnectionFactory connectionFactory;

    public void send(String text) {
        try (var context = connectionFactory.createContext()) {
            var queue = context.createQueue("tickets");
            context.createProducer().send(queue, text);
        }
    }
}
