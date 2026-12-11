package ch.heigvd.amt.remote;

/** Le réseau qui sépare l'application d'un service distant. */
final class Network {

    private Network() {
    }

    /** Attend le temps d'un aller-retour. */
    static void roundTrip(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}
