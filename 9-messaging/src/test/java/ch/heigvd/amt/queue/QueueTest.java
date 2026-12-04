package ch.heigvd.amt.queue;

import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;

import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.heigvd.amt.Broker;

/** Une file remet chaque message à un seul consommateur. */
class QueueTest {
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
    void theMessageWaitsForAConsumer() throws InterruptedException {
        var received = new LinkedBlockingQueue<String>();
        new TicketProducer(connectionFactory).send("Ada");

        try (var consumer = new TicketConsumer(connectionFactory, received::add)) {
            assertEquals("Ada", received.poll(2, SECONDS));
        }
    }

    @Test
    void eachMessageReachesOneConsumer() throws InterruptedException {
        var received = new LinkedBlockingQueue<String>();
        var producer = new TicketProducer(connectionFactory);

        try (var first = new TicketConsumer(connectionFactory, received::add);
                var second = new TicketConsumer(connectionFactory, received::add)) {
            producer.send("Ada");
            assertEquals("Ada", received.poll(2, SECONDS));
            assertNull(received.poll(300, MILLISECONDS));
        }
    }

    /** Le listener échoue : le broker livre le message une seconde fois. */
    @Test
    void aFailedMessageIsDeliveredAgain() throws InterruptedException {
        var received = new LinkedBlockingQueue<String>();
        try (var consumer = new TicketConsumer(connectionFactory, text -> {
            received.add(text);
            if (received.size() == 1) {
                throw new IllegalStateException("Printer is out of paper");
            }
        })) {
            new TicketProducer(connectionFactory).send("Ada");
            for (int i = 0; i < 40 && received.size() < 2; i++) {
                Thread.sleep(50);
            }
        }
        assertEquals(List.of("Ada", "Ada"), List.copyOf(received));
    }
}
