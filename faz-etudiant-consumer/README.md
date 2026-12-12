# faz-etudiant-consumer — Mini-projet 2 (Consumer + MySQL)

Projet réalisé par **Faz** dans le cadre du TP RabbitMQ.

Ce projet est le **Consumer** du mini-projet 2 : il écoute la queue `faz.etudiant.queue`, reçoit des messages JSON décrivant des étudiants, et les **enregistre dans MySQL** avec Spring Data JPA. Le **Producer** associé est dans le dossier `faz-etudiant-producer`.

## Architecture

```
Postman ──► Producer (8201) ──► [faz.etudiant.exchange (direct)]
                                        │ routing key : faz.etudiant.key
                                        ▼
                                [faz.etudiant.queue]
                                        │
                                        ▼
                         Consumer ──► JPA ──► MySQL : studentdb_faz.etudiants
```

## Technologies

- Java 17, Spring Boot 3.5.8, Maven
- Spring for RabbitMQ (AMQP), Spring Data JPA, MySQL Driver, Lombok
- RabbitMQ 3.12 (Docker) et MySQL (XAMPP, port 3306)

## Prérequis

- RabbitMQ lancé (port AMQP **5672**, compte `guest` / `guest`)
- MySQL lancé, avec la base **`studentdb_faz`** créée dans phpMyAdmin (la table `etudiants` est créée automatiquement par Hibernate)
- JDK 17 ou supérieur

## Structure du projet

```
faz-etudiant-consumer/
├── pom.xml
└── src/main/
    ├── java/com/faz/fazetudiantconsumer/
    │   ├── FazEtudiantConsumerApplication.java
    │   ├── config/RabbitConfig.java
    │   ├── dto/EtudiantMessage.java
    │   ├── entity/Etudiant.java
    │   ├── repository/EtudiantRepository.java
    │   └── service/EtudiantConsumerService.java
    └── resources/application.yml
```

## 1. Création du projet

Le projet est créé avec Spring Initializr dans IntelliJ (Maven, Java 17, groupe `com.faz`). Dépendances : **Spring for RabbitMQ**, **Spring Data JPA**, **MySQL Driver** et **Lombok**.

![Création du projet et dépendances](imgggg/4.png)

*Création du projet `faz-etudiant-consumer` avec ses dépendances.*

## 2. Structure du projet

![Structure du projet Consumer](imgggg/mini-projet2.png)

*Arborescence du Consumer : `config`, `dto`, `entity`, `repository` et `service`.*

## 3. Configuration et code

### `application.yml`

```yaml
spring:
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest

  datasource:
    url: jdbc:mysql://localhost:3306/studentdb_faz?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
    username: root
    password:
    driver-class-name: com.mysql.cj.jdbc.Driver

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true

faz:
  rabbit:
    exchange: faz.etudiant.exchange
    queue: faz.etudiant.queue
    routing-key: faz.etudiant.key
```

La propriété `ddl-auto: update` laisse Hibernate créer et mettre à jour la table `etudiants` automatiquement.

### `config/RabbitConfig.java`

```java
package com.faz.fazetudiantconsumer.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Value("${faz.rabbit.exchange}")
    private String exchange;

    @Value("${faz.rabbit.queue}")
    private String queue;

    @Value("${faz.rabbit.routing-key}")
    private String routingKey;

    @Bean
    public DirectExchange etudiantExchange() {
        return ExchangeBuilder.directExchange(exchange).durable(true).build();
    }

    @Bean
    public Queue etudiantQueue() {
        return QueueBuilder.durable(queue).build();
    }

    @Bean
    public Binding etudiantBinding() {
        return BindingBuilder.bind(etudiantQueue()).to(etudiantExchange()).with(routingKey);
    }

    // Le Producer et le Consumer sont dans des packages différents :
    // le Consumer utilise son propre type EtudiantMessage.
    @Bean
    public MessageConverter jsonConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        DefaultJackson2JavaTypeMapper mapper = new DefaultJackson2JavaTypeMapper();
        mapper.setTypePrecedence(Jackson2JavaTypeMapper.TypePrecedence.INFERRED);
        mapper.setTrustedPackages("*");
        converter.setJavaTypeMapper(mapper);
        return converter;
    }
}
```

Exchange *direct* durable, queue durable et binding avec la clé `faz.etudiant.key`. Le convertisseur JSON est configuré pour utiliser le type local `EtudiantMessage`.

### `dto/EtudiantMessage.java`

```java
package com.faz.fazetudiantconsumer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EtudiantMessage {
    private String matricule;
    private String nom;
    private String filiere;
}
```

### `entity/Etudiant.java`

```java
package com.faz.fazetudiantconsumer.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "etudiants")
public class Etudiant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String matricule;

    private String nom;
    private String filiere;
}
```

### `repository/EtudiantRepository.java`

```java
package com.faz.fazetudiantconsumer.repository;

import com.faz.fazetudiantconsumer.entity.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
}
```

### `service/EtudiantConsumerService.java`

```java
package com.faz.fazetudiantconsumer.service;

import com.faz.fazetudiantconsumer.dto.EtudiantMessage;
import com.faz.fazetudiantconsumer.entity.Etudiant;
import com.faz.fazetudiantconsumer.repository.EtudiantRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class EtudiantConsumerService {

    private static final Logger log = LoggerFactory.getLogger(EtudiantConsumerService.class);
    private final EtudiantRepository repository;

    public EtudiantConsumerService(EtudiantRepository repository) {
        this.repository = repository;
    }

    @RabbitListener(queues = "${faz.rabbit.queue}")
    public void recevoir(EtudiantMessage message) {
        log.info("Message reçu : {}", message);
        Etudiant etudiant = new Etudiant(null, message.getMatricule(),
                message.getNom(), message.getFiliere());
        Etudiant sauvegarde = repository.save(etudiant);
        log.info("Étudiant enregistré en base : {}", sauvegarde);
    }
}
```

La méthode annotée `@RabbitListener` est appelée à chaque message de la queue : elle convertit le message en entité `Etudiant` et l'enregistre dans MySQL.

## 4. Lancement

Ordre de démarrage : MySQL, RabbitMQ, puis le Consumer, puis le Producer (`faz-etudiant-producer`, port 8201).

![Logs de démarrage du Consumer](imgggg/mini-projet22.png)

*Logs de démarrage : connexion à MySQL (HikariPool) et à RabbitMQ (`localhost:5672`), puis `Started FazEtudiantConsumerApplication`.*

## 5. Test avec Postman

**POST** `http://localhost:8201/api/etudiants/envoyer`

```json
{ "matricule": "E001", "nom": "Faz", "filiere": "DSI" }
```

![Requête Postman vers le Producer](imgggg/mini-projet23.png)

*Requête envoyée au Producer. Trois étudiants ont été envoyés (E001, E002, E003).*

## 6. Réception et enregistrement

![Console du Consumer](imgggg/mini-projet244.png)

*Console du Consumer : `Message reçu` puis `Étudiant enregistré en base`.*

## 7. Vérification dans MySQL

![Table etudiants dans phpMyAdmin](imgggg/mini-projet-mysql.png)

*phpMyAdmin, base `studentdb_faz` : la table `etudiants` contient les étudiants envoyés par le Producer.*

## Résumé

| Élément | Valeur |
|---|---|
| Producer | `faz-etudiant-producer` (port 8201) |
| Exchange (direct) | `faz.etudiant.exchange` |
| Queue | `faz.etudiant.queue` |
| Routing key | `faz.etudiant.key` |
| Base de données | MySQL `studentdb_faz`, table `etudiants` |