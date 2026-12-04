package ch.heigvd.amt.injection;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import ch.heigvd.amt.Broker;
import ch.heigvd.amt.BrokerExtension;
import io.helidon.microprofile.config.ConfigCdiExtension;
import io.helidon.microprofile.testing.AddBean;
import io.helidon.microprofile.testing.AddConfig;
import io.helidon.microprofile.testing.AddExtension;
import io.helidon.microprofile.testing.DisableDiscovery;
import io.helidon.microprofile.testing.junit5.HelidonTest;
import jakarta.inject.Inject;
import jakarta.jms.ConnectionFactory;

/** Helidon injecte la ConnectionFactory ; la configuration désigne le broker. */
@ExtendWith(BrokerExtension.class)
@HelidonTest
@DisableDiscovery
@AddExtension(ConfigCdiExtension.class)
@AddBean(Messaging.class)
@AddBean(TicketService.class)
@AddConfig(key = "broker.url", value = Broker.URL)
class InjectionTest {
    @Inject TicketService tickets;
    @Inject ConnectionFactory connectionFactory;

    @Test
    void theServiceSendsThroughTheInjectedFactory() {
        tickets.send("Ada");
        try (var context = connectionFactory.createContext()) {
            var queue = context.createQueue("tickets");
            assertEquals("Ada",
                    context.createConsumer(queue).receiveBody(String.class, 1000));
        }
    }
}
