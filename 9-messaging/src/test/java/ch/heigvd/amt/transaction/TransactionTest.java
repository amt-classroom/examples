package ch.heigvd.amt.transaction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.heigvd.amt.Broker;
import jakarta.jms.JMSContext;

/** Une session transactionnelle reçoit et envoie en un tout. */
class TransactionTest {
    private Broker broker;
    private ActiveMQConnectionFactory connectionFactory;

    @BeforeEach
    void startBroker() throws Exception {
        broker = Broker.inMemory();
        connectionFactory = broker.connectionFactory();
    }

    @AfterEach
    void stopBroker() throws Exception {
        connectionFactory.close();
        broker.close();
    }

    @Test
    void theTicketLeavesWhenTheTransactionCommits() {
        send("payments", "Ada");
        new PaymentProcessor(connectionFactory).process(payment -> { });

        assertNull(receive("payments"));
        assertEquals("Ada", receive("tickets"));
    }

    @Test
    void aRollbackReturnsThePaymentAndDropsTheTicket() {
        send("payments", "Ada");
        new PaymentProcessor(connectionFactory).process(payment -> {
            throw new IllegalStateException("Printer is out of paper");
        });

        assertNull(receive("tickets"));
        assertEquals("Ada", receive("payments"));
    }

    /** Le piège : attendre dans la même transaction le message que l'on vient d'envoyer. */
    @Test
    void aSentMessageIsInvisibleBeforeTheCommit() {
        try (var context = connectionFactory.createContext(JMSContext.SESSION_TRANSACTED)) {
            var queue = context.createQueue("tickets");
            var consumer = context.createConsumer(queue);
            context.createProducer().send(queue, "Ada");
            assertNull(consumer.receive(300));

            context.commit();
            assertEquals("Ada", consumer.receiveBody(String.class, 1000));
        }
    }

    private void send(String queue, String text) {
        try (var context = connectionFactory.createContext()) {
            context.createProducer().send(context.createQueue(queue), text);
        }
    }

    private String receive(String queue) {
        try (var context = connectionFactory.createContext()) {
            return context.createConsumer(context.createQueue(queue))
                    .receiveBody(String.class, 500);
        }
    }
}
