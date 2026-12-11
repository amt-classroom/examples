package ch.heigvd.amt.festival;

import java.util.HashMap;
import java.util.Map;

import ch.heigvd.amt.remote.PaymentGateway;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/** La caisse : elle encaisse chaque billet et numérote les billets de chaque concert. */
@ApplicationScoped
public class BoxOffice {

    static final int PRICE = 80;

    @Inject
    PaymentGateway gateway;

    private final Map<Long, Integer> sold = new HashMap<>();

    /** Vend un billet du concert et rend son numéro : 1 pour le premier, 2 pour le suivant. */
    public synchronized int sell(long concert) {
        gateway.charge(PRICE);
        return sold.merge(concert, 1, Integer::sum);
    }
}
