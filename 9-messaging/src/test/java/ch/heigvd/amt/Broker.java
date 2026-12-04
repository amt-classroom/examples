package ch.heigvd.amt;

import java.nio.file.Path;

import org.apache.activemq.artemis.api.core.QueueConfiguration;
import org.apache.activemq.artemis.api.core.RoutingType;
import org.apache.activemq.artemis.core.config.impl.ConfigurationImpl;
import org.apache.activemq.artemis.core.server.embedded.EmbeddedActiveMQ;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;

/** Un broker Artemis dans la JVM du test, joint par vm://0 plutôt que par le réseau. */
public final class Broker implements AutoCloseable {
    public static final String URL = "vm://0";

    private final EmbeddedActiveMQ server = new EmbeddedActiveMQ();

    private Broker(ConfigurationImpl configuration) throws Exception {
        configuration.setSecurityEnabled(false).addAcceptorConfiguration("vm", URL);
        server.setConfiguration(configuration);
        server.start();
    }

    /** Un broker qui garde ses messages en mémoire. */
    public static Broker inMemory() throws Exception {
        var configuration = new ConfigurationImpl();
        configuration.setPersistenceEnabled(false);
        return new Broker(configuration);
    }

    /** Un broker qui écrit ses messages persistants dans le dossier donné. */
    public static Broker onDisk(Path directory) throws Exception {
        var configuration = new ConfigurationImpl();
        configuration.setPersistenceEnabled(true)
                .setJournalDirectory(directory.resolve("journal").toString())
                .setBindingsDirectory(directory.resolve("bindings").toString())
                .setPagingDirectory(directory.resolve("paging").toString())
                .setLargeMessagesDirectory(directory.resolve("large").toString())
                // Une file que l'absence de consommateur n'efface pas.
                .addQueueConfiguration(QueueConfiguration.of("tickets")
                        .setRoutingType(RoutingType.ANYCAST)
                        .setDurable(true));
        return new Broker(configuration);
    }

    public ActiveMQConnectionFactory connectionFactory() {
        return new ActiveMQConnectionFactory(URL);
    }

    @Override
    public void close() {
        try {
            server.stop();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
