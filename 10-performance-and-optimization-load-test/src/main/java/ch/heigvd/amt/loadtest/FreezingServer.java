package ch.heigvd.amt.loadtest;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.Executors;

import com.sun.net.httpserver.HttpServer;

/**
 * Un serveur HTTP qui répond aussitôt, sauf pendant un gel : une requête reçue pendant le gel
 * attend qu'il se termine. C'est ce que fait un serveur pendant une longue pause du ramasse-miettes.
 */
public final class FreezingServer implements AutoCloseable {

    private final HttpServer server;
    private volatile Instant frozenFrom = Instant.MAX;
    private volatile Instant frozenUntil = Instant.MAX;

    public FreezingServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.createContext("/", exchange -> {
            try {
                Instant now = Instant.now();
                if (!now.isBefore(frozenFrom) && now.isBefore(frozenUntil)) {
                    Thread.sleep(Duration.between(now, frozenUntil));
                }
                exchange.sendResponseHeaders(204, -1);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                exchange.close();
            }
        });
        server.start();
    }

    /** Fige le serveur dans {@code delay}, pour {@code length}. */
    public void freeze(Duration delay, Duration length) {
        frozenFrom = Instant.now().plus(delay);
        frozenUntil = frozenFrom.plus(length);
    }

    public URI uri() {
        return URI.create("http://localhost:" + server.getAddress().getPort() + "/");
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
