package ch.heigvd.amt.transaction;

import java.util.function.Consumer;

import jakarta.jms.ConnectionFactory;
import jakarta.jms.JMSContext;

/** Reçoit un paiement et envoie un billet : les deux ensemble, ou aucun. */
public class PaymentProcessor {
    private final ConnectionFactory connectionFactory;

    public PaymentProcessor(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public void process(Consumer<String> handler) {
        try (var context = connectionFactory.createContext(
                JMSContext.SESSION_TRANSACTED)) {
            var payments = context.createQueue("payments");
            var tickets = context.createQueue("tickets");
            try {
                var payment = context.createConsumer(payments)
                        .receiveBody(String.class);
                context.createProducer().send(tickets, payment);
                handler.accept(payment);
                context.commit();
            } catch (RuntimeException e) {
                context.rollback();
            }
        }
    }
}
