package ch.heigvd.amt.reactive;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.jms.ConnectionFactory;

/** Envoie un paiement à la file que lit le canal « payments ». */
@ApplicationScoped
public class PaymentProducer {
    @Inject ConnectionFactory connectionFactory;

    public void send(String payment) {
        try (var context = connectionFactory.createContext()) {
            var queue = context.createQueue("payments");
            context.createProducer().send(queue, payment);
        }
    }
}
