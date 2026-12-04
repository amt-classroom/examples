package ch.heigvd.amt.acknowledgement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.heigvd.amt.Broker;
import ch.heigvd.amt.queue.TicketProducer;
import jakarta.jms.JMSContext;
import jakarta.jms.JMSException;

/** Un message non acquitté est livré de nouveau. */
class AcknowledgementTest {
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
    void aMessageIsDeliveredAgainUntilItIsAcknowledged() throws JMSException {
        new TicketProducer(connectionFactory).send("Ada");
        var consumer = new ClientAcknowledge(connectionFactory);

        assertThrows(IllegalStateException.class, () -> consumer.receive(text -> {
            throw new IllegalStateException("Printer is out of paper");
        }));

        var received = new ArrayList<String>();
        consumer.receive(received::add);
        assertEquals(List.of("Ada"), received);

        try (var context = connectionFactory.createContext()) {
            var queue = context.createQueue("tickets");
            assertNull(context.createConsumer(queue).receive(300));
        }
    }

    /** Le piège : receive acquitte seul, avant notre traitement. Un échec ensuite perd le message. */
    @Test
    void withAutoAcknowledgeAFailureAfterReceiveLosesTheMessage() {
        new TicketProducer(connectionFactory).send("Ada");

        assertThrows(IllegalStateException.class, () -> {
            try (var context = connectionFactory.createContext()) {
                var queue = context.createQueue("tickets");
                context.createConsumer(queue).receive();
                throw new IllegalStateException("Printer is out of paper");
            }
        });

        try (var context = connectionFactory.createContext()) {
            var queue = context.createQueue("tickets");
            assertNull(context.createConsumer(queue).receive(300));
        }
    }

    /** Le piège : acquitter un message acquitte aussi ceux que la session a reçus avant lui. */
    @Test
    void acknowledgingAMessageAcknowledgesTheOnesBeforeIt() throws JMSException {
        new TicketProducer(connectionFactory).send("Ada");
        new TicketProducer(connectionFactory).send("Grace");

        try (var context = connectionFactory.createContext(JMSContext.CLIENT_ACKNOWLEDGE)) {
            var consumer = context.createConsumer(context.createQueue("tickets"));
            consumer.receive(1000);
            consumer.receive(1000).acknowledge();
        }

        try (var context = connectionFactory.createContext()) {
            var queue = context.createQueue("tickets");
            assertNull(context.createConsumer(queue).receive(300));
        }
    }
}
