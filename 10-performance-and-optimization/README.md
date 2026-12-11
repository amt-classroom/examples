# 10 - Performance et optimisation

Une application Helidon MP 4.5 lente à dessein, et le test de charge qui la mesure. C'est la
billetterie d'un festival : 10 000 artistes, un concert chacun sur l'une des 10 scènes, et
2 millions de billets dans une vraie base PostgreSQL 18.

L'application a quatre points d'accès, et chacun est lent pour une raison différente. Le test
de charge accorde un drapeau par point d'accès. Un drapeau est gagné quand :

- chaque réponse est juste ;
- 95 % des requêtes reçoivent leur réponse en moins de 100 ms.

Au départ, aucun drapeau n'est gagné. Trouvez pourquoi chaque point d'accès est lent, puis
corrigez-le.

## Démarrer

Docker doit tourner.

```bash
docker compose up -d          # la base, remplie en une quinzaine de secondes
../mvnw compile exec:exec     # l'application, sur http://localhost:8080
../mvnw exec:exec@load        # le test de charge, dans un autre terminal
```

Le test de charge dure une minute et écrit une ligne par drapeau :

```text
                                   users   req/s      p50      p95      p99
1  GET /tickets?buyer=                20      42   421 ms   927 ms  1241 ms   too slow
2  GET /stages/{stage}/programme      20      35   602 ms   721 ms   782 ms   too slow
3  GET /artists/{id}                  20      34   614 ms   662 ms   665 ms   too slow
4  POST /sales/{concert}              50      46  1200 ms  1251 ms  1264 ms   too slow
```

Chaque ligne donne le nombre d'utilisateurs simultanés, le débit, puis la durée sous laquelle
passent 50 %, 95 % et 99 % des requêtes. Les durées changent d'une machine à l'autre, le
verdict non : `too slow`, `wrong answers` ou `FLAG`.

Pour ne mesurer qu'un drapeau :

```bash
../mvnw exec:exec@load -Dflag=3
```

## Les règles

- Ne modifiez ni le paquet `load` ni le paquet `remote`. Le test de charge est l'arbitre.
  L'encyclopédie et le prestataire de paiement appartiennent à des tiers : leur lenteur est
  une donnée.
- Un point d'accès garde son URL et sa réponse. `../mvnw verify` doit rester vert : ses tests
  vérifient les réponses, pas les durées.
- Mesurez avant de corriger, et mesurez après. Une optimisation que le test de charge ne voit
  pas n'en est pas une.

## Les quatre drapeaux

Le code est sous `ch.heigvd.amt.festival`.

| Drapeau | Requête                         | Réponse                                | Code                        |
| ------- | ------------------------------- | -------------------------------------- | --------------------------- |
| 1       | `GET /tickets?buyer={email}`    | les billets d'un acheteur              | `TicketResource`            |
| 2       | `GET /stages/{stage}/programme` | les concerts d'une scène, dans l'ordre | `ProgrammeResource`         |
| 3       | `GET /artists/{id}`             | le nom et la biographie d'un artiste   | `ArtistResource`            |
| 4       | `POST /sales/{concert}`         | le numéro du billet vendu              | `SaleResource`, `BoxOffice` |

Essayez-les à la main avant de lancer le test de charge :

```bash
curl "http://localhost:8080/tickets?buyer=buyer42@example.com"
curl http://localhost:8080/stages/1/programme
curl http://localhost:8080/artists/7
curl -X POST http://localhost:8080/sales/1
```

Chaque drapeau demande un outil de diagnostic différent. Les indices ci-dessous nomment
l'outil, pas la correction.

<details>
<summary>Indice pour le drapeau 1</summary>

Hibernate peut journaliser les requêtes SQL qui dépassent un seuil. Ajoutez cette ligne à
`src/main/resources/META-INF/microprofile-config.properties`, relancez l'application et
appelez le point d'accès :

```properties
hibernate.log_slow_query=20
```

Demandez ensuite à PostgreSQL comment il exécute la requête que le journal désigne :

```bash
docker compose exec database psql -U postgres festival
```

```sql
EXPLAIN ANALYZE SELECT * FROM ticket WHERE buyer = 'buyer42@example.com';
```

</details>

<details>
<summary>Indice pour le drapeau 2</summary>

Le journal des requêtes lentes ne dit rien ici : aucune requête n'est lente. Faites écrire à
Hibernate chaque requête qu'il envoie, puis comptez celles d'un seul appel :

```properties
hibernate.show_sql=true
```

</details>

<details>
<summary>Indice pour le drapeau 3</summary>

La base n'y est pour rien. Lisez ce que `ArtistResource` appelle, et chronométrez un appel
avec `curl -w "%{time_total}\n"`. La même biographie est demandée des milliers de fois : combien
de temps l'application peut-elle en garder une copie ?

</details>

<details>
<summary>Indice pour le drapeau 4</summary>

Un seul utilisateur est servi vite : `curl -X POST` répond en 25 ms environ. À 50 utilisateurs, le
débit ne monte pas. Regardez ce que font les threads du serveur pendant que le test de charge
tourne :

```bash
jcmd                                               # le numéro du processus io.helidon.microprofile.cdi.Main
jcmd <pid> Thread.dump_to_file -overwrite threads.txt
```

Helidon sert chaque requête sur un thread virtuel, que `jstack` ne montre pas. Le test de
charge refuse une correction qui perd des ventes : deux billets ne portent jamais le même
numéro.

</details>

## Ce qui sert à faire tourner l'application

- **La base.** `compose.yaml` démarre PostgreSQL, qui exécute les scripts de `db/` à sa
  création : le schéma, puis les données, calculées et donc identiques sur chaque machine. Un
  changement dans `db/` ne vaut que pour une base neuve :
  `docker compose down && docker compose up -d`.
- **Les services distants.** Le paquet `remote` simule l'encyclopédie et le prestataire de
  paiement : chaque appel attend le temps d'un aller-retour sur le réseau, 300 ms et 20 ms.
- **Le test de charge.** `load.LoadTest` n'utilise que le JDK. Chaque utilisateur est un
  thread virtuel qui envoie une requête, attend la réponse et recommence. Les deux premières
  secondes ne comptent pas : elles laissent la JVM du serveur se réchauffer.
- **Les tests.** `FestivalTest` démarre l'application sur une base créée par Testcontainers
  avec les mêmes scripts.

## Ce que le module laisse de côté

- Le test de charge et l'application tournent sur la même machine et s'y disputent le
  processeur. Une vraie mesure les sépare.
- Un utilisateur attend sa réponse avant d'envoyer la requête suivante. Quand le serveur
  ralentit, le test envoie donc moins de requêtes, ce qui flatte les durées mesurées.
- La caisse compte les billets vendus en mémoire : le compte repart de zéro au redémarrage.
