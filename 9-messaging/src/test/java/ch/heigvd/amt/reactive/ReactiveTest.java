package ch.heigvd.amt.reactive;

import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import ch.heigvd.amt.Broker;
import ch.heigvd.amt.BrokerExtension;
import io.helidon.microprofile.testing.AddBean;
import io.helidon.microprofile.testing.AddConfig;
import io.helidon.microprofile.testing.junit5.HelidonTest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.jms.ConnectionFactory;

/** Le framework relie les méthodes annotées aux files que la configuration désigne. */
@ExtendWith(BrokerExtension.class)
@HelidonTest
@AddConfig(key = "broker.url", value = Broker.URL)
@AddBean(ReactiveTest.Consumers.class)
// Le canal audit lit les billets à la place de TicketPrinter.
@AddConfig(key = "mp.messaging.incoming.tickets.destination", value = "unused")
@AddConfig(key = "mp.messaging.incoming.audit.connector", value = "helidon-jms")
@AddConfig(key = "mp.messaging.incoming.audit.destination", value = "tickets")
@AddConfig(key = "mp.messaging.incoming.fragile.connector", value = "helidon-jms")
@AddConfig(key = "mp.messaging.incoming.fragile.destination", value = "fragile")
@AddConfig(key = "mp.messaging.incoming.robust.connector", value = "helidon-jms")
@AddConfig(key = "mp.messaging.incoming.robust.destination", value = "robust")
@AddConfig(key = "mp.messaging.incoming.robust.nack-log-only", value = "true")
class ReactiveTest {
    static final BlockingQueue<String> AUDIT = new LinkedBlockingQueue<>();
    static final BlockingQueue<String> FRAGILE = new LinkedBlockingQueue<>();
    static final BlockingQueue<String> ROBUST = new LinkedBlockingQueue<>();

    @Inject PaymentProducer payments;
    @Inject ConnectionFactory connectionFactory;

    @ApplicationScoped
    public static class Consumers {
        @Incoming("audit")
        public void audit(String text) {
            AUDIT.add(text);
        }

        @Incoming("fragile")
        public void fragile(String text) {
            FRAGILE.add(failOnAda(text));
        }

        @Incoming("robust")
        public void robust(String text) {
            ROBUST.add(failOnAda(text));
        }

        private static String failOnAda(String text) {
            if (text.equals("Ada")) {
                throw new IllegalStateException("Printer is out of paper");
            }
            return text;
        }
    }

    @Test
    void theIssuerLinksTwoQueues() throws InterruptedException {
        payments.send("Ada");
        assertEquals("Ticket for Ada", AUDIT.poll(5, SECONDS));
    }

    /** Le piège : un échec ferme le canal, et les messages suivants ne sont plus traités. */
    @Test
    void aFailureClosesTheChannel() throws InterruptedException {
        send("fragile", "Grace");
        assertEquals("Grace", FRAGILE.poll(5, SECONDS));

        send("fragile", "Ada");
        send("fragile", "Alan");
        assertNull(FRAGILE.poll(1500, MILLISECONDS));
    }

    /** Le canal continue, mais le message qui a échoué est abandonné. */
    @Test
    void withLogOnlyTheChannelGoesOn() throws InterruptedException {
        send("robust", "Ada");
        send("robust", "Alan");
        assertEquals("Alan", ROBUST.poll(5, SECONDS));
    }

    private void send(String queue, String text) {
        try (var context = connectionFactory.createContext()) {
            context.createProducer().send(context.createQueue(queue), text);
        }
    }
}
