package ch.heigvd.amt.injection;

import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Named;
import jakarta.jms.ConnectionFactory;

/** Le seul endroit qui connaît le broker : le reste de l'application injecte l'interface. */
@ApplicationScoped
public class Messaging {
    @Produces
    @ApplicationScoped
    @Named("artemis")
    ConnectionFactory connectionFactory(
            @ConfigProperty(name = "broker.url") String url) {
        return new ActiveMQConnectionFactory(url);
    }
}
