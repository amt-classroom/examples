package ch.heigvd.amt.topic;

import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.concurrent.LinkedBlockingQueue;

import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.heigvd.amt.Broker;

/** Un topic remet une copie de chaque message à chaque abonné. */
class TopicTest {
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
    void everySubscriberReceivesTheMessage() throws InterruptedException {
        var app = new LinkedBlockingQueue<String>();
        var screen = new LinkedBlockingQueue<String>();

        try (var first = new ProgrammeConsumer(connectionFactory, app::add);
                var second = new ProgrammeConsumer(connectionFactory, screen::add)) {
            new ProgrammeProducer(connectionFactory).publish("Stromae at 22:00");

            assertEquals("Stromae at 22:00", app.poll(2, SECONDS));
            assertEquals("Stromae at 22:00", screen.poll(2, SECONDS));
        }
    }

    @Test
    void aMessagePublishedBeforeTheSubscriptionIsLost() throws InterruptedException {
        var received = new LinkedBlockingQueue<String>();
        new ProgrammeProducer(connectionFactory).publish("Stromae at 22:00");

        try (var consumer = new ProgrammeConsumer(connectionFactory, received::add)) {
            assertNull(received.poll(300, MILLISECONDS));
        }
    }

    @Test
    void aDurableSubscriptionKeepsTheMessagesOfAClosedConsumer() throws InterruptedException {
        var received = new LinkedBlockingQueue<String>();
        new DurableConsumer(connectionFactory, received::add).close();
        new ProgrammeProducer(connectionFactory).publish("Stromae at 22:00");

        try (var consumer = new DurableConsumer(connectionFactory, received::add)) {
            assertEquals("Stromae at 22:00", received.poll(2, SECONDS));
        }
    }
}
