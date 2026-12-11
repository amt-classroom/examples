package ch.heigvd.amt.remote;

import jakarta.enterprise.context.ApplicationScoped;

/**
 * L'encyclopédie en ligne qui tient les biographies. Elle appartient à un tiers : chaque appel
 * traverse le réseau et coûte 300 ms.
 */
@ApplicationScoped
public class Encyclopedia {

    public String biography(String artist) {
        Network.roundTrip(300);
        return artist + " has played on every stage of the festival.";
    }
}
