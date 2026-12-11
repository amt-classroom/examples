package ch.heigvd.amt.load;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiPredicate;
import java.util.function.IntFunction;
import java.util.regex.Pattern;

/**
 * Le test de charge. Pour chaque point d'accès, des utilisateurs simultanés envoient requête
 * sur requête pendant dix secondes. Le drapeau est gagné si chaque réponse est juste et si 95 %
 * des requêtes tiennent le budget.
 */
public final class LoadTest {

    static final String URL = System.getProperty("url", "http://localhost:8080");
    static final String ONLY = System.getProperty("flag", "");

    static final Duration WARM_UP = Duration.ofSeconds(2);
    static final Duration MEASURE = Duration.ofSeconds(10);

    /** Le temps accordé à 95 % des requêtes, en millisecondes. */
    static final int BUDGET = 100;

    static final HttpClient CLIENT = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();

    /** Les numéros de billets déjà reçus : la caisse ne doit jamais rendre deux fois le même. */
    static final Set<String> NUMBERS = ConcurrentHashMap.newKeySet();

    /**
     * Un point d'accès sous charge. Chaque requête tire un nombre au hasard, dont dépendent ce
     * qu'elle demande et la réponse juste.
     */
    record Scenario(String name, int users, IntFunction<HttpRequest> request, BiPredicate<Integer, String> correct) {
    }

    static final List<Scenario> SCENARIOS = List.of(
        // Chaque acheteur a 4 billets.
        new Scenario("1  GET /tickets?buyer=", 20,
            n -> get("/tickets?buyer=" + buyer(n)),
            (n, body) -> count(body, "\"buyer\":\"" + buyer(n) + "\"") == 4),
        // Chaque scène a 1000 concerts.
        new Scenario("2  GET /stages/{stage}/programme", 20,
            n -> get("/stages/" + (n % 10 + 1) + "/programme"),
            (n, body) -> count(body, "\"artist\":\"Artist ") == 1000),
        // Le public demande surtout les 50 têtes d'affiche.
        new Scenario("3  GET /artists/{id}", 20,
            n -> get("/artists/" + (n % 50 + 1)),
            (n, body) -> body.contains("\"biography\":\"Artist " + (n % 50 + 1) + " has played")),
        // Tout le monde veut le même concert.
        new Scenario("4  POST /sales/{concert}", 50,
            n -> HttpRequest.newBuilder(URI.create(URL + "/sales/1")).POST(BodyPublishers.noBody()).build(),
            (n, body) -> NUMBERS.add(body)));

    /** Ce qu'un scénario a mesuré : les réponses fausses et la durée de chaque requête, triée. */
    record Result(int wrong, long[] millis) {

        long percentile(int p) {
            return millis[(millis.length * p + 99) / 100 - 1];
        }
    }

    private LoadTest() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.printf("%-34s %5s %7s %8s %8s %8s%n", "", "users", "req/s", "p50", "p95", "p99");
        for (Scenario scenario : SCENARIOS) {
            if (scenario.name().startsWith(ONLY)) {
                report(scenario, run(scenario));
            }
        }
    }

    static Result run(Scenario scenario) throws InterruptedException {
        Queue<Long> millis = new ConcurrentLinkedQueue<>();
        AtomicInteger wrong = new AtomicInteger();
        long measured = System.nanoTime() + WARM_UP.toNanos();
        long end = measured + MEASURE.toNanos();

        // close() attend que chaque utilisateur ait reçu sa dernière réponse.
        try (var users = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int user = 0; user < scenario.users(); user++) {
                users.submit(() -> {
                    while (System.nanoTime() < end) {
                        int n = ThreadLocalRandom.current().nextInt(1_000_000);
                        long sent = System.nanoTime();
                        var response = CLIENT.send(scenario.request().apply(n), BodyHandlers.ofString());
                        long received = System.nanoTime();

                        if (response.statusCode() != 200 || !scenario.correct().test(n, response.body())) {
                            wrong.incrementAndGet();
                        }
                        if (received > measured) {
                            millis.add((received - sent) / 1_000_000);
                        }
                    }
                    return null;
                });
            }
        }
        return new Result(wrong.get(), millis.stream().mapToLong(Long::longValue).sorted().toArray());
    }

    static void report(Scenario scenario, Result result) {
        if (result.millis().length == 0) {
            System.out.printf("%-34s no answer from %s%n", scenario.name(), URL);
            return;
        }
        String verdict = result.wrong() > 0 ? result.wrong() + " wrong answers"
            : result.percentile(95) > BUDGET ? "too slow"
            : "FLAG";
        System.out.printf("%-34s %5d %7d %5d ms %5d ms %5d ms   %s%n",
            scenario.name(), scenario.users(), result.millis().length / MEASURE.toSeconds(),
            result.percentile(50), result.percentile(95), result.percentile(99), verdict);
    }

    static HttpRequest get(String path) {
        return HttpRequest.newBuilder(URI.create(URL + path)).build();
    }

    static String buyer(int n) {
        return "buyer" + n % 500_000 + "@example.com";
    }

    /** Le nombre de fois que le texte cherché apparaît dans la réponse. */
    static int count(String body, String sought) {
        return body.split(Pattern.quote(sought), -1).length - 1;
    }
}
