# 10 - Performance et optimisation : le test de charge

Deux façons d'envoyer la charge à un serveur, écrites avec le JDK seul, et ce que chacune
mesure quand le serveur se fige un instant.

- Un test **fermé** simule des utilisateurs : chacun envoie une requête, attend sa réponse,
  puis recommence. Quand le serveur ralentit, le test ralentit avec lui.
- Un test **ouvert** suit un horaire : une requête part à chaque période, quoi que fasse le
  serveur. Quand le serveur ralentit, les requêtes s'accumulent.

Le trafic réel est ouvert : un utilisateur n'attend pas que les autres soient servis pour
cliquer.

## L'expérience

`ClosedAndOpenTest` mesure le même serveur des deux façons. Les deux tests visent une requête
toutes les 200 ms pendant 2,4 s, soit douze requêtes. Le serveur se fige de 0,9 s à 1,7 s : une
requête reçue pendant le gel attend qu'il se termine.

```text
closed: 9 requests, p50 1 ms, p75 1 ms, max 685 ms
open: 12 requests, p50 1 ms, p75 101 ms, max 697 ms
```

Le test fermé envoie une seule requête pendant le gel, puis attend : les trois suivantes ne
partent jamais. Il compte une requête lente sur neuf, et son p75 reste à 1 ms. Le test ouvert
envoie les quatre requêtes du gel à l'heure : quatre requêtes lentes sur douze, et un p75 de
100 ms.

Les deux tests voient le même maximum. Le test fermé n'a pas mesuré les requêtes qui auraient
été lentes : ses percentiles décrivent un serveur plus rapide qu'il ne l'est.

Les durées changent un peu d'une machine à l'autre, les comptes non.

## Le code

Sous `ch.heigvd.amt.loadtest` :

| Notion | Code |
| --- | --- |
| Le test fermé : un thread par utilisateur, qui attend chaque réponse | `ClosedTest` |
| Le test ouvert : un horaire fixé d'avance, un thread par requête | `OpenTest` |
| La latency d'une requête, de l'envoi à la réponse | `Request` |
| Ce qu'un test rapporte : un nombre de requêtes, des percentiles | `Report` |
| Le serveur mesuré, et son gel | `FreezingServer` |
| L'échauffement : des requêtes envoyées avant la mesure, et écartées | `ClosedAndOpenTest` |

```bash
../mvnw verify
cat target/surefire-reports/ch.heigvd.amt.loadtest.ClosedAndOpenTest-output.txt
```

Les deux tests prennent une adresse : ils mesurent n'importe quel serveur HTTP, pas seulement
celui de l'expérience.

## Ce que le module laisse de côté

- La vérification des réponses. Un serveur en erreur répond vite : un vrai test de charge
  compte les mauvaises réponses à part.
- Une cible. Un test de charge sert à dire si un objectif est tenu, par exemple un p95 sous
  100 ms à 20 utilisateurs.
- Le test et le serveur tournent dans la même JVM et se disputent le processeur. Une vraie
  mesure les sépare.
- Les outils. k6 ou Gatling proposent les deux modèles, des scénarios et des rapports.
