package ch.heigvd.amt.remote;

import jakarta.enterprise.context.ApplicationScoped;

/**
 * Le prestataire de paiement. Il appartient à un tiers : chaque appel traverse le réseau et
 * coûte 20 ms.
 */
@ApplicationScoped
public class PaymentGateway {

    public void charge(int amount) {
        Network.roundTrip(20);
    }
}
