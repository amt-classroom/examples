package ch.heigvd.amt.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ch.heigvd.amt.Broker;
import jakarta.jms.DeliveryMode;

/** Un message persistant survit à l'arrêt du broker. C'est le mode par défaut. */
class PersistenceTest {
    @TempDir Path directory;

    @Test
    void aPersistentMessageSurvivesARestart() throws Exception {
        sendThenStop(DeliveryMode.PERSISTENT);
        assertEquals("Ada", restartThenReceive());
    }

    @Test
    void aNonPersistentMessageIsLost() throws Exception {
        sendThenStop(DeliveryMode.NON_PERSISTENT);
        assertNull(restartThenReceive());
    }

    private void sendThenStop(int deliveryMode) throws Exception {
        try (var broker = Broker.onDisk(directory);
                var connectionFactory = broker.connectionFactory();
                var context = connectionFactory.createContext()) {
            context.createProducer()
                    .setDeliveryMode(deliveryMode)
                    .send(context.createQueue("tickets"), "Ada");
        }
    }

    private String restartThenReceive() throws Exception {
        try (var broker = Broker.onDisk(directory);
                var connectionFactory = broker.connectionFactory();
                var context = connectionFactory.createContext()) {
            return context.createConsumer(context.createQueue("tickets"))
                    .receiveBody(String.class, 1000);
        }
    }
}
