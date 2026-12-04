package ch.heigvd.amt.selector;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.heigvd.amt.Broker;

/** Un sélecteur filtre les messages sur leurs propriétés, dans le broker. */
class SelectorTest {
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
    void theConsumerReceivesOnlyTheMessagesItSelects() {
        try (var context = connectionFactory.createContext()) {
            var orders = new Orders(context);
            orders.send("Ada", 100);
            orders.send("Grace", 240);

            assertEquals("Grace", orders.receiveLarge());
            assertNull(orders.receiveLarge());
        }
    }
}
