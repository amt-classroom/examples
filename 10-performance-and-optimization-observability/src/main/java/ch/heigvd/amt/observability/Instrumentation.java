package ch.heigvd.amt.observability;

import static jakarta.interceptor.Interceptor.Priority.PLATFORM_BEFORE;

import java.util.logging.Logger;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.instrumentation.jdbc.OpenTelemetryDriver;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;

/**
 * Ce que Helidon ne branche pas de lui-même sur OpenTelemetry : le journal et JDBC. Les requêtes
 * HTTP, elles, sont tracées sans une ligne de code.
 */
@ApplicationScoped
public class Instrumentation {

    /** Avant Hibernate, qui ouvre ses connexions au démarrage : le pilote doit déjà être prêt. */
    void start(@Observes @Priority(PLATFORM_BEFORE) @Initialized(ApplicationScoped.class) Object start,
            OpenTelemetry telemetry) {
        Logger.getLogger("").addHandler(new LogBridge(telemetry));
        OpenTelemetryDriver.install(telemetry);
    }
}
