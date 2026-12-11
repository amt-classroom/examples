package ch.heigvd.amt.loadtest;

import java.time.Duration;
import java.util.List;

/** Ce qu'un test de charge a mesuré : la durée de chaque requête. */
public record Report(List<Duration> latencies) {

    public Report {
        latencies = latencies.stream().sorted().toList();
    }

    public int requests() {
        return latencies.size();
    }

    public long slowerThan(Duration limit) {
        return latencies.stream().filter(latency -> latency.compareTo(limit) > 0).count();
    }

    /** La durée sous laquelle passent {@code percent} % des requêtes. */
    public Duration percentile(int percent) {
        return latencies.get((int) Math.ceil(latencies.size() * percent / 100.0) - 1);
    }

    @Override
    public String toString() {
        return "%d requests, p50 %d ms, p75 %d ms, max %d ms".formatted(
            requests(), percentile(50).toMillis(), percentile(75).toMillis(), percentile(100).toMillis());
    }
}
