package ch.heigvd.amt.idempotence;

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

/** Le même message reçu deux fois a l'effet d'un seul. */
class IdempotenceTest {
    private Broker broker;
    private ActiveMQConnectionFactory connectionFactory;

    @BeforeEach
    void startBroker() throws Exception {
        broker = Broker.inMemory();
        connectionFactory = broker.connectionFactory();
    }

    @AfterEach
    void stopBroker() {
        connectionFactory.close();
        broker.close();
    }

    @Test
    void aDuplicateIsIgnored() throws InterruptedException {
        var printed = new LinkedBlockingQueue<String>();
        try (var consumer = new IdempotentConsumer(connectionFactory, printed::add)) {
            send("r-42", "Ada");
            send("r-42", "Ada");
            send("r-43", "Grace");

            assertEquals("Ada", printed.poll(2, SECONDS));
            assertEquals("Grace", printed.poll(2, SECONDS));
            assertNull(printed.poll(300, MILLISECONDS));
        }
    }

    private void send(String reservation, String text) {
        try (var context = connectionFactory.createContext()) {
            context.createProducer()
                    .setProperty("reservation", reservation)
                    .send(context.createQueue("tickets"), text);
        }
    }
}
