package ch.heigvd.amt.loadtest;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Un test de charge fermé : chaque utilisateur attend sa réponse avant d'envoyer la requête
 * suivante. Quand le serveur ralentit, le test ralentit avec lui.
 */
public final class ClosedTest {

    private ClosedTest() {
    }

    /** Fait tourner {@code users} utilisateurs pendant {@code length}, chacun sur son thread. */
    public static Report run(URI uri, int users, Duration pause, Duration length) {
        Instant end = Instant.now().plus(length);
        Queue<Duration> latencies = new ConcurrentLinkedQueue<>();
        try (ExecutorService threads = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int user = 0; user < users; user++) {
                threads.submit(() -> {
                    while (Instant.now().isBefore(end)) {
                        latencies.add(Request.time(uri));
                        Thread.sleep(pause);
                    }
                    return null;
                });
            }
        } // La fermeture attend la dernière réponse de chaque utilisateur.
        return new Report(latencies.stream().toList());
    }
}
