package ch.heigvd.amt.reactive;

import org.eclipse.microprofile.reactive.messaging.Incoming;

import jakarta.enterprise.context.ApplicationScoped;

/** Traite chaque message du canal, sans nommer JMS. */
@ApplicationScoped
public class TicketPrinter {
    @Incoming("tickets")
    public void onMessage(String text) {
        System.out.println(text);
    }
}
