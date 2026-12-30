# PeerLearn

Plateforme de tutorat entre étudiants, en microservices.
Mini-projet ESPRIT MT-41, 2026-2027.

> **Deux branches**
> - `main` (ici) : l'historique du travail de l'équipe et les premiers services intégrés.
> - [`projet-complet`](https://github.com/oussemamatmati/peerland/tree/projet-complet) : la **version finale**,
>   avec tous les services, le site, Keycloak, le Config Server et la surveillance.

## Contenu de cette branche

| Dossier | Port | Rôle | Responsable |
|---|---|---|---|
| `ms1-auth` | 8081 | Comptes et connexion | Malek Nasri |
| `ms3-course-resource` | 8083 | Modules, cours et ressources | Zaineb Ben Ayed |
| `ms4-tutoring` | 8084 | Demandes d'aide et séances | Mohamed Koussay Elkar |
| `ms6-analytics` | 8086 | Statistiques | Oussema Matmati |
| `api-gateway` | 8080 | Porte d'entrée : envoie chaque demande au bon service | Commun |
| `eureka-server` | 8761 | Annuaire des services | Commun |

Les autres services sont dans la branche `projet-complet` :

| Service | Port | Rôle | Responsable |
|---|---|---|---|
| `ms2-profile` | 8082 | Profils et notes | Nour Elhouda Charni |
| `ms5-assessment` | 8085 | Quiz et scores | Ahmed Mokhtar |
| `ms7-forum-node` | 8087 | Forum et chat | Commun |

La gateway a déjà les routes de ces trois services, mais leur code n'est pas dans `main`.

## Technologies de cette branche

Java 17, Spring Boot, Spring Cloud (Gateway, Eureka, OpenFeign), RabbitMQ, MySQL et Docker Compose.

## Communication entre les services

**Synchrone, avec Feign** (on attend la réponse) : MS4 demande à MS2 les tuteurs d'un cours et le profil d'un tuteur.
Si MS2 ne répond pas, une réponse de secours est utilisée (`ProfileClientFallback.java`).

**Asynchrone, avec RabbitMQ** (on envoie sans attendre), par l'échange `peerlearn.events` :

| Événement | Envoyé par | Reçu dans cette branche par |
|---|---|---|
| `AccountRegistered` : compte créé | MS1 | aucun (MS2 dans `projet-complet`) |
| `CourseCreated` : cours créé | MS3 | aucun (MS5 et MS7 dans `projet-complet`) |
| `SessionCompleted` : séance terminée | MS4 | MS6 |
| `SessionRated` : séance notée | MS4 | MS6 |

## Sécurité

MS1 donne un jeton JWT signé, qui contient le rôle : `STUDENT`, `TEACHER` ou `ADMIN`.
La gateway vérifie le jeton, puis chaque service contrôle le rôle.

Dans cette branche, Keycloak démarre avec Docker Compose mais il n'est pas encore utilisé (`AUTH_KEYCLOAK_ENABLED: "false"`).
La connexion avec Keycloak est dans `projet-complet`.

## Lancer cette branche

Prérequis : Docker Desktop, avec le port 3306 libre (arrêter MySQL dans XAMPP).

```bash
docker compose up -d --build
```

Les deux branches utilisent les mêmes noms de conteneurs et les mêmes ports : ne pas les lancer en même temps.

MS4 n'est pas dans le `docker-compose.yml` de `main`. Il se lance à part, avec Java 17 et Maven (Git Bash) :

```bash
cd ms4-tutoring
DB_URL="jdbc:mysql://127.0.0.1:3306/tutoring_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true" mvn spring-boot:run
```

## Lancer la version finale

```bash
git checkout projet-complet
```

Puis suivre le `README.md` de cette branche.

## Adresses

| Outil | Adresse |
|---|---|
| Gateway | http://localhost:8080 |
| Eureka | http://localhost:8761 |
| RabbitMQ | http://localhost:15672 (guest / guest) |
| Swagger de MS1 | http://localhost:8081/swagger-ui.html |
| Swagger de MS3 | http://localhost:8083/swagger-ui.html |
| Swagger de MS4 | http://localhost:8084/swagger-ui.html |
| Swagger de MS6 | http://localhost:8086/swagger-ui.html |

## Documentation des services

[MS1](ms1-auth/README.md), [MS3](ms3-course-resource/README.md) et [MS6](ms6-analytics/README.md).
