package ch.heigvd.amt.observability;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import ch.heigvd.amt.Postgres;
import io.helidon.microprofile.testing.AddConfig;
import io.helidon.microprofile.testing.junit5.HelidonTest;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.sdk.trace.data.SpanData;
import jakarta.inject.Inject;
import jakarta.ws.rs.client.WebTarget;

/** Ce que l'application répond, et la trace qu'une requête laisse derrière elle. */
@ExtendWith(Postgres.class)
@HelidonTest
@AddConfig(key = "otel.traces.exporter", value = "memory")
@AddConfig(key = "otel.metrics.exporter", value = "none")
@AddConfig(key = "otel.logs.exporter", value = "none")
// Un span est exporté dès qu'il se termine, sans attendre le prochain lot.
@AddConfig(key = "otel.bsp.schedule.delay", value = "10")
class GreetingTest {

    @Inject
    WebTarget target;

    @Test
    void theApplicationGreets() {
        assertEquals("Hello from Helidon", target.path("/hello").request().get(String.class));
    }

    @Test
    void thePersonOfTheSchemaIsFound() {
        assertEquals("1 John Doe", target.path("/hello/person/1").request().get(String.class));
    }

    @Test
    void anUnknownPersonIsNotFound() {
        assertEquals(404, target.path("/hello/person/0").request().get().getStatus());
    }

    @Test
    void aRequestIsATraceAndItsQueryAChildSpan() throws InterruptedException {
        target.path("/hello/person").request().post(null, String.class);

        SpanData request = span("POST /hello/person");
        SpanData query = span("INSERT festival.person");

        assertEquals(SpanKind.SERVER, request.getKind());
        assertEquals(SpanKind.CLIENT, query.getKind());
        assertEquals(request.getTraceId(), query.getTraceId());
        assertEquals(request.getSpanId(), query.getParentSpanId());
    }

    /** Le span de ce nom, attendu le temps que le SDK l'exporte. */
    private static SpanData span(String name) throws InterruptedException {
        for (int attempt = 0; attempt < 100; attempt++) {
            List<SpanData> found = MemoryExporter.SPANS.getFinishedSpanItems().stream()
                .filter(span -> span.getName().equals(name))
                .toList();
            if (!found.isEmpty()) {
                return found.getFirst();
            }
            Thread.sleep(50);
        }
        throw new AssertionError("no span named " + name);
    }
}
