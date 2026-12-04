package ch.heigvd.amt.reactive;

import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.eclipse.microprofile.reactive.messaging.Outgoing;

import jakarta.enterprise.context.ApplicationScoped;

/** Reçoit un paiement d'un canal et rend un billet, que le framework envoie à un autre. */
@ApplicationScoped
public class TicketIssuer {
    @Incoming("payments")
    @Outgoing("issued")
    public String issue(String payment) {
        return "Ticket for " + payment;
    }
}
