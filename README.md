
# MS2 - Profils (ms2-profile)

Microservice de PeerLearn qui gère les profils, les disponibilités et les notes.

**Responsable :** Nour Elhouda Charni

## Informations

| Élément | Valeur |
|---|---|
| Port | 8082 |
| Base de données | MySQL |
| Technologies | Java 17, Spring Boot 3 |

## Événements reçus (RabbitMQ)

| Événement | Envoyé par | Signification |
|---|---|---|
| AccountRegistered | MS1 | Un compte a été créé |
| SessionRated | MS4 | Une séance a été notée |

## Lancer le service

Démarrer Docker Desktop, puis depuis la racine du dépôt :

```bash
cd Backend
docker compose up -d --build ms2-profile
```

Pour utiliser toute la plateforme :

```bash
docker compose up -d --build
```

## Vérifier

- Swagger : http://localhost:8082/swagger-ui.html
- Eureka : http://localhost:8761

## Sécurité

Le service vérifie la signature du jeton JWT et le rôle (STUDENT, TEACHER, ADMIN).

## Tests

Depuis la racine du dépôt :

```bash
cd Backend/ms2-profile
mvn test
```
