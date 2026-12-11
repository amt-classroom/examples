package ch.heigvd.amt.observability;

import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.SimpleFormatter;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.logs.Logger;
import io.opentelemetry.api.logs.Severity;

/** Le pont entre java.util.logging et OpenTelemetry : chaque ligne du journal devient un log. */
class LogBridge extends Handler {

    private final Logger logs;
    private final SimpleFormatter formatter = new SimpleFormatter();

    LogBridge(OpenTelemetry telemetry) {
        this.logs = telemetry.getLogsBridge().get("java.util.logging");
    }

    @Override
    public void publish(LogRecord line) {
        // Le SDK ajoute de lui-même la trace et le span en cours.
        logs.logRecordBuilder()
            .setTimestamp(line.getInstant())
            .setSeverity(severity(line.getLevel()))
            .setSeverityText(line.getLevel().getName())
            .setBody(formatter.formatMessage(line))
            .emit();
    }

    private static Severity severity(Level level) {
        if (level.intValue() >= Level.SEVERE.intValue()) {
            return Severity.ERROR;
        }
        if (level.intValue() >= Level.WARNING.intValue()) {
            return Severity.WARN;
        }
        return level.intValue() >= Level.INFO.intValue() ? Severity.INFO : Severity.DEBUG;
    }

    @Override
    public void flush() {
    }

    @Override
    public void close() {
    }
}
