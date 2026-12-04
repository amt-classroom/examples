# 9 - Messaging

Des exemples exécutables sur Jakarta Messaging (JMS) : les modèles de communication, le filtrage
des messages et ce qui les empêche de se perdre. Chaque exemple est un test JUnit.

Les exemples restent dans le festival : des billets à produire dans une file, des changements de
programme publiés sur un topic.

Le broker est Artemis 2.57. Il démarre dans la JVM des tests : le module n'a besoin ni de Docker
ni d'un broker installé.

## Exécuter

```bash
./mvnw -pl 9-messaging verify
```

## Les exemples

Les paquets sont sous `ch.heigvd.amt`.

| Notion                                           | Code                                             | Test                  |
| ------------------------------------------------ | ------------------------------------------------ | --------------------- |
| La file : un seul consommateur par message       | `queue.TicketProducer`, `queue.TicketConsumer`   | `QueueTest`           |
| Le listener qui échoue, la nouvelle livraison    | `queue.TicketConsumer`                           | `QueueTest`           |
| Le topic : une copie par abonné                  | `topic.ProgrammeProducer`, `ProgrammeConsumer`   | `TopicTest`           |
| L'abonnement durable                             | `topic.DurableConsumer`                          | `TopicTest`           |
| La requête et la réponse                         | `request.Requester`, `request.Responder`         | `RequestTest`         |
| Les propriétés et les sélecteurs                 | `selector.Orders`                                | `SelectorTest`        |
| L'acquittement par le client                     | `acknowledgement.ClientAcknowledge`              | `AcknowledgementTest` |
| `receive` acquitte avant le traitement            | `AUTO_ACKNOWLEDGE`                               | `AcknowledgementTest` |
| Le consommateur idempotent                       | `idempotence.IdempotentConsumer`                 | `IdempotenceTest`     |
| La session transactionnelle                      | `transaction.PaymentProcessor`                   | `TransactionTest`     |
| Le message persistant et le redémarrage          | `Broker.onDisk`                                  | `PersistenceTest`     |
| La `ConnectionFactory` injectée                  | `injection.Messaging`, `injection.TicketService` | `InjectionTest`       |
| Les canaux : `@Incoming`, `@Outgoing`            | `reactive.PaymentProducer`, `TicketIssuer`, `TicketPrinter` | `ReactiveTest`      |
| Le canal qu'un échec ferme, et `nack-log-only`   | `ReactiveTest.Consumers`                         | `ReactiveTest`        |

## Ce qui sert à faire tourner les exemples

- **`Broker`.** Il démarre Artemis dans la JVM, en mémoire ou sur disque. Les clients le joignent
  par `vm://0`. Une application joint un broker par le réseau, comme `tcp://localhost:61616`.
- **`BrokerExtension`.** Helidon ouvre ses canaux à son démarrage : l'extension démarre le broker
  avant lui.
- **Le `handler`.** Les consommateurs reçoivent le traitement en paramètre : un test y collecte
  les messages, ou y simule un échec.

## Ce que le module laisse de côté

- La file des messages morts, et les clés du consommateur idempotent gardées dans une base : elles
  sont en mémoire.
- La transaction qui couvre le broker et une base de données, et l'outbox.
- Un pool de connexions : chaque envoi ouvre la sienne.
- L'acquittement manuel et la file des messages morts du connecteur JMS de Helidon.
- La panne brutale du broker : le test l'arrête proprement.
