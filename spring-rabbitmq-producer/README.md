# spring-rabbitmq-producer — Mini-projet 1 (Producer)

Projet réalisé par **Faz** dans le cadre du TP RabbitMQ (messagerie entre microservices avec Spring Boot et AMQP).

Ce projet est le **Producer** du mini-projet 1 : il expose une API REST qui publie des notifications au format JSON dans RabbitMQ. Le **Consumer** associé est dans le dossier `spring-rabbitmq-consumer`.

## Architecture

```
POST :8101/api/notifications/envoyer
        │
        ▼
   Producer (8101) ──► [faz.notif.exchange (topic)]
                              │ routing key : faz.notif.key
                              ▼
                       [faz.notif.queue] ──► Consumer ──► console
```

## Technologies

- Java 17, Spring Boot 3.5.8, Maven
- Spring Web, Spring for RabbitMQ (AMQP), Lombok
- RabbitMQ 3.12 (conteneur Docker `rabbit-server`)

## Prérequis

- RabbitMQ lancé (AMQP sur le port **5672**, interface web sur **15672**, compte `guest` / `guest`)
- JDK 17 ou supérieur

## Structure du projet

```
spring-rabbitmq-producer/
├── pom.xml
└── src/main/
    ├── java/com/faz/springrabbitmqproducer/
    │   ├── SpringRabbitmqProducerApplication.java
    │   ├── NotificationConfig.java
    │   ├── Notification.java
    │   └── NotificationController.java
    └── resources/application.properties
```

## 1. Création du projet

Le projet est créé avec Spring Initializr dans IntelliJ (Maven, Java 17, groupe `com.faz`).

![Création du projet](imggg/3.png)

*Fenêtre New Project : nom `spring-rabbitmq-producer`, type Maven, groupe `com.faz`.*

Dépendances ajoutées : **Spring Web** (API REST), **Spring for RabbitMQ** (AMQP) et **Lombok** (moins de code répétitif).

![Dépendances](imggg/4.png)

*Choix des dépendances Spring Web, Spring for RabbitMQ et Lombok.*

## 2. Structure du projet

![Structure du projet Producer](imggg/5.png)

*Arborescence du Producer : configuration RabbitMQ, modèle de message et contrôleur REST.*

## 3. Configuration et code

### `application.properties`

```properties
server.port=8101
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest
```

Le Producer écoute sur le port 8101 et se connecte à RabbitMQ sur le port AMQP **5672**. Le port 15672 est celui de l'interface web, l'application ne l'utilise pas.

### `NotificationConfig.java`

```java
package com.faz.springrabbitmqproducer;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NotificationConfig {

    public static final String QUEUE = "faz.notif.queue";
    public static final String EXCHANGE = "faz.notif.exchange";
    public static final String ROUTING_KEY = "faz.notif.key";

    @Bean
    public Queue notifQueue() {
        return new Queue(QUEUE, true);
    }

    @Bean
    public TopicExchange notifExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Binding notifBinding(Queue notifQueue, TopicExchange notifExchange) {
        return BindingBuilder.bind(notifQueue).to(notifExchange).with(ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
```

Cette classe déclare la queue, l'exchange de type *topic* et le *binding* avec la clé de routage. Le convertisseur Jackson transforme les objets Java en JSON.

### `Notification.java`

```java
package com.faz.springrabbitmqproducer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {
    private String id;
    private String expediteur;
    private String contenu;
    private LocalDateTime dateEnvoi;
}
```

### `NotificationController.java`

```java
package com.faz.springrabbitmqproducer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final RabbitTemplate rabbitTemplate;

    public NotificationController(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @PostMapping("/envoyer")
    public String envoyer(@RequestBody Notification notification) {
        notification.setId(UUID.randomUUID().toString());
        notification.setDateEnvoi(LocalDateTime.now());
        rabbitTemplate.convertAndSend(
                NotificationConfig.EXCHANGE,
                NotificationConfig.ROUTING_KEY,
                notification);
        return "Notification envoyée par Faz : " + notification.getId();
    }
}
```

Le contrôleur complète l'identifiant et la date côté serveur, puis publie le message dans l'exchange avec la clé de routage.

## 4. Lancement

Démarrer RabbitMQ, puis lancer `SpringRabbitmqProducerApplication`.

![Logs de démarrage du Producer](imggg/6.png)

*Logs de démarrage : Tomcat démarre sur le port 8101.*

## 5. Test avec Postman

**POST** `http://localhost:8101/api/notifications/envoyer`

```json
{
  "expediteur": "Faz",
  "contenu": "Premier message"
}
```

![Requête Postman](imggg/postman.png)

*Requête envoyée depuis Postman. La réponse `Notification envoyée par Faz : <uuid>` confirme la publication.*

## 6. Vérification dans l'interface RabbitMQ

L'interface est disponible sur http://localhost:15672.

![Exchange faz.notif.exchange](imggg/7.png)

*Onglet Exchanges : l'exchange `faz.notif.exchange` a été créé par l'application.*

![Binding vers la queue](imggg/8.png)

*Détail de l'exchange : binding vers `faz.notif.queue` avec la clé de routage `faz.notif.key`.*

![Messages en attente dans la queue](imggg/ready0.png)

*Tant que le Consumer est arrêté, les messages restent en état Ready dans `faz.notif.queue`.*

![Lecture du message avec Get messages](imggg/22.png)

*Fonction « Get messages » : le payload JSON contient `id`, `expediteur`, `contenu` et `dateEnvoi`.*

## 7. Réception côté Consumer

Une fois le Consumer lancé (projet `spring-rabbitmq-consumer`), il consomme les messages de la queue.

![Premier message reçu par le Consumer](imggg/consommer%20.png)

*Console du Consumer : affichage de l'objet `Notification` reçu.*

![Plusieurs messages reçus](imggg/consummer2.png)

*Plusieurs messages reçus à la suite : la queue est vidée (Ready = 0).*

## Résumé

| Élément | Valeur |
|---|---|
| Port du Producer | 8101 |
| Endpoint | `POST /api/notifications/envoyer` |
| Exchange (topic) | `faz.notif.exchange` |
| Queue | `faz.notif.queue` |
| Routing key | `faz.notif.key` |
| Format des messages | JSON (Jackson) |