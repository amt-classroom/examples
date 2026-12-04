package ch.heigvd.amt.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.heigvd.amt.Broker;

/** Une demande et sa réponse, par deux files. */
class RequestTest {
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
    void theRequesterReceivesTheReply() {
        try (var responder = new Responder(connectionFactory)) {
            assertEquals("Grande scène: 120 tickets left",
                    new Requester(connectionFactory).ask("Grande scène"));
        }
    }

    @Test
    void withoutAResponderTheRequesterGivesUp() {
        assertNull(new Requester(connectionFactory).ask("Grande scène"));
    }
}
