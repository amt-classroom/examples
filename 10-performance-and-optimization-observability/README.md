# 10 - Performance et optimisation : l'observabilité

Une application Helidon MP 4.5 qui envoie ses metrics, ses logs et ses traces à un collector
OpenTelemetry, et Grafana pour les lire. L'application est minuscule, trois points d'accès et
une table : ce qui compte est ce qu'elle laisse voir d'elle-même.

## Démarrer

Docker doit tourner. La base et l'application prennent les ports 5432 et 8080, ceux du module
`10-performance-and-optimization` : arrêtez-le d'abord, avec `docker compose down` dans son
dossier.

```bash
docker compose up -d          # la base, et Grafana avec son collector
../mvnw compile exec:exec     # l'application, sur http://localhost:8080
```

Produisez un peu d'activité, dans un autre terminal :

```bash
curl http://localhost:8080/hello
curl -X POST http://localhost:8080/hello/person
curl http://localhost:8080/hello/person/1
curl http://localhost:8080/hello/person/0     # une personne qui n'existe pas : 404
```

Grafana est sur <http://localhost:3000>, sans mot de passe. Tout se lit dans **Explore** : on y
choisit une source de données, puis on écrit une requête. Les signaux arrivent en quelques
secondes.

## Les trois signaux

Le but est de relier ce que montre Grafana au code et aux requêtes que vous venez d'envoyer.

### Les metrics

Source de données : **Prometheus**.

```promql
greetings_total
```

C'est le counter que `GreetingResource` incrémente à chaque `GET /hello`. Appelez le point
d'accès, relancez la requête : la valeur monte. Un counter ne redescend jamais ; on en lit la
pente :

```promql
rate(greetings_total[1m])
```

Le débit et la durée de chaque point d'accès, eux, sont calculés à partir des traces :

```promql
sum by (span_name) (rate(traces_spanmetrics_calls_total{service="greeting"}[1m]))
histogram_quantile(0.95, sum by (le, span_name) (rate(traces_spanmetrics_latency_bucket{service="greeting"}[1m])))
```

### Les logs

Source de données : **Loki**.

```logql
{service_name="greeting"} |= "hello"
```

Ouvrez une ligne : elle porte un `trace_id` et un `span_id`. Le code n'écrit que
`LOG.info("hello")` ; c'est le SDK qui ajoute la trace en cours. De cette ligne, Grafana mène à
la trace de la requête qui l'a écrite.

### Les traces

Source de données : **Tempo**. Cherchez les traces du service `greeting`, ou écrivez une
requête TraceQL :

```traceql
{ name = "INSERT festival.person" }
{ span.http.status_code = 404 }
```

Ouvrez la trace d'un `POST /hello/person`. Elle a deux spans : la requête HTTP, et sous elle
l'`INSERT` envoyé à la base, avec son SQL. Quelle part de la durée de la requête la base
prend-elle ?

## Le code

Sous `ch.heigvd.amt.observability` :

| Notion | Code |
| --- | --- |
| Une metric : un counter créé à partir du SDK, incrémenté par requête | `GreetingResource` |
| Un log : une ligne du journal, sans rien d'OpenTelemetry | `GreetingResource` |
| Une trace : un span par requête HTTP, ouvert par Helidon | aucun code |
| Un span par requête SQL : un pilote JDBC qui enveloppe celui de PostgreSQL | `Instrumentation`, `microprofile-config.properties` |
| Le pont entre `java.util.logging` et OpenTelemetry | `LogBridge` |
| Où partent les signaux : un protocole, OTLP, et une adresse | `microprofile-config.properties` |

`GreetingTest` vérifie les réponses, et la forme de la trace d'une création : le span de
l'`INSERT` est l'enfant du span de la requête. Ses spans restent en mémoire, sans collector.

```bash
../mvnw verify                # Docker doit tourner : le test démarre PostgreSQL
```

## Ce qui sert à faire tourner l'application

- **La base.** `compose.yaml` démarre PostgreSQL, qui exécute `db/1-schema.sql` à sa création.
- **La télémétrie.** Le conteneur `telemetry` réunit un collector OpenTelemetry, Prometheus pour
  les metrics, Loki pour les logs, Tempo pour les traces, et Grafana. L'application ne connaît
  que le collector. Rien n'est conservé : `docker compose down` efface tout.

## Ce que le module laisse de côté

- Un seul service. Une trace prend son intérêt quand une requête en traverse plusieurs, et que
  l'identifiant de trace voyage avec elle d'un service à l'autre.
- L'échantillonnage. Chaque requête est tracée, ce qu'un service chargé ne peut pas se permettre.
- Les dashboards et les alertes. On interroge les signaux à la main.
- Un conteneur unique pour toute la télémétrie convient à un poste de développement, pas à la
  production.
