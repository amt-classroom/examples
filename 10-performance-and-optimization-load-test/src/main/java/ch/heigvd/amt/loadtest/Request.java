package ch.heigvd.amt.loadtest;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;

/** Une requête chronométrée. */
final class Request {

    /** Un seul client pour toutes les requêtes : il garde ses connexions ouvertes. */
    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    private Request() {
    }

    /** Envoie un GET et attend sa réponse : la durée entre les deux est la latency. */
    static Duration time(URI uri) throws IOException, InterruptedException {
        long sent = System.nanoTime();
        CLIENT.send(HttpRequest.newBuilder(uri).build(), BodyHandlers.discarding());
        return Duration.ofNanos(System.nanoTime() - sent);
    }
}
