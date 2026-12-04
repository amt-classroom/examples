package ch.heigvd.amt;

import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/** Démarre le broker avant Helidon, qui s'y connecte à son propre démarrage. */
public class BrokerExtension implements BeforeAllCallback, AfterAllCallback {
    private Broker broker;

    @Override
    public void beforeAll(ExtensionContext context) throws Exception {
        broker = Broker.inMemory();
    }

    @Override
    public void afterAll(ExtensionContext context) {
        broker.close();
    }
}
