# TP2 JMS : communication asynchrone avec JMS et ActiveMQ

Une API Spring Boot dépose des messages dans un broker ActiveMQ et répond immédiatement.
Le traitement est fait ensuite par des consommateurs JMS.

## Architecture

```mermaid
flowchart LR
    C[Client HTTP] --> A[CommandeController]
    A --> P[CommandeProducer]
    P --> Q[(Queue jms.command)]
    P --> T[(Topic notifications.topic)]
    Q --> C1[Consommateur 1]
    Q --> C2[Consommateur 2]
    Q --> C3[Consommateur 3]
    Q -. échecs répétés .-> D[(ActiveMQ.DLQ)]
    T --> E[Abonné Email]
    T --> S[Abonné SMS]
```

- **Queue** : chaque commande est traitée par un seul consommateur. Spring en ouvre un au départ, puis jusqu'à trois selon la charge.
- **Topic** : chaque abonné actif reçoit une copie de la notification.
- **DLQ** : une commande en échec est relivrée, puis mise de côté.

## Technologies

Java 17, Spring Boot 4.1.3, Spring JMS, Apache ActiveMQ Classic (Docker), Jackson.

## Structure

| Classe | Rôle |
|---|---|
| `config/JmsConfig` | Conversion JSON, envoi vers la queue et le topic |
| `model/Commande` | Message échangé |
| `producer/CommandeProducer` | Envoi des commandes et des notifications |
| `consumer/CommandeConsumer` | Traitement des commandes, échec si le montant est négatif |
| `consumer/NotificationConsumer` | Abonnés Email et SMS |
| `controller/CommandeController` | API REST |

## Lancement

1. Démarrer ActiveMQ :

   ```powershell
   docker run -d --name activemq -p 127.0.0.1:61616:61616 -p 127.0.0.1:8161:8161 apache/activemq:latest
   ```

2. Lancer `SpringCloudTp3Application` depuis l'IDE. L'API écoute sur le port 8081.

Console ActiveMQ : http://localhost:8161/admin/ (`admin` / `admin`).

Si la console répond 403, c'est que l'adresse du réseau Docker n'est pas autorisée. Pour l'ajouter :

```powershell
docker exec activemq sed -i 's#<Item>::1</Item>#&<Item>172.16.0.0/12</Item><Item>192.168.0.0/16</Item>#' /opt/apache-activemq/conf/jetty/jetty-security.xml
docker restart activemq
```

## API

| Méthode | Endpoint | Destination |
|---|---|---|
| POST | `/api/commandes` | Queue `jms.command` |
| POST | `/api/notifications?message=...` | Topic `notifications.topic` |

## Tests fonctionnels

```powershell
powershell -ExecutionPolicy Bypass -File .\tests.ps1
```

### 1. Queue : une commande valide

La commande est reçue et traitée par un seul consommateur.

![Queue](screens/01-queue.png)

### 2. Competing consumers

Six commandes sont réparties entre les consommateurs. Le nom du thread identifie chacun d'eux.

![Competing consumers](screens/02-competing-consumers.png)

### 3. Relivraison

Un montant négatif provoque une exception, donc un rollback. Avec la politique par défaut d'ActiveMQ,
le message est livré une première fois, puis relivré six fois.

![Relivraison](screens/03-redelivery.png)

### 4. Dead Letter Queue

Après le dernier échec, le message se trouve dans `ActiveMQ.DLQ`.

![DLQ](screens/04-dlq.png)

### 5. Topic

Une seule notification publiée, reçue par les abonnés Email et SMS.

![Topic](screens/05-topic.png)
