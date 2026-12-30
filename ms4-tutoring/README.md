# PeerLearn - MS4 Tutorat (`ms4-tutoring`)

Un étudiant demande de l'aide, choisit un tuteur, planifie une séance, puis la note.

**Responsable :** Mohamed Koussay Elkar

| Élément | Valeur |
|---|---|
| Port | 8084 |
| Nom dans Eureka | `tutoring` |
| Base de données | MySQL, `tutoring_db` |
| Technologies | Java 17, Spring Boot 3.3, Spring Data JPA, Spring Security, OpenFeign, Resilience4j, RabbitMQ |

## Le parcours

```mermaid
flowchart LR
    A[Demande OPEN] -->|tuteur choisi| B[Demande MATCHED<br/>Séance PLANNED]
    B -->|terminée| C[Séance DONE]
    B -->|annulée| D[Séance CANCELLED]
    C -->|note de 1 à 5| E[Séance notée]
```

## Les données

| Table | Contenu |
|---|---|
| `help_request` | étudiant, cours, sujet, statut (`OPEN`, `MATCHED`) |
| `tutoring_session` | tuteur, date, durée, statut (`PLANNED`, `DONE`, `CANCELLED`), note, demande liée |

- `studentId` est le numéro du **compte** (MS1).
- `tutorId` est le numéro du **profil** (MS2), pas celui du compte.
- `courseId` est le numéro du cours (MS3).

## L'API

Toutes les adresses commencent par `/api/tutoring` et demandent un jeton (sinon **401**).

| Verbe | Adresse | Rôles | Action | Codes |
|---|---|---|---|---|
| POST | `/requests` | STUDENT, ADMIN | Créer une demande d'aide | 201, 400, 403 |
| GET | `/requests/{id}/tutors` | tous | Lister les tuteurs du cours | 200, 404 |
| POST | `/requests/{id}/accept` | tous | Choisir un tuteur et planifier la séance | 201, 400, 403, 404, 409, 503 |
| GET | `/sessions` | tous | Voir ses séances (toutes pour ADMIN) | 200 |
| PATCH | `/sessions/{id}/status` | tous | Terminer ou annuler | 200, 400, 403, 404, 409 |
| POST | `/sessions/{id}/rating` | STUDENT, ADMIN | Noter le tuteur | 200, 400, 403, 404 |

Exemples de données envoyées :

```json
POST  /requests                { "studentId": 4, "courseId": 1, "topic": "Comprendre les classes" }
POST  /requests/{id}/accept    { "tutorId": 1, "scheduledAt": "2027-01-15T14:00:00", "durationMin": 60 }
PATCH /sessions/{id}/status    { "status": "DONE" }
POST  /sessions/{id}/rating    { "rating": 5 }
```

## Les règles

- L'étudiant d'une demande vient du **jeton**. Le `studentId` envoyé ne sert qu'à l'administrateur.
- On ne peut pas être son propre tuteur (403).
- Seuls l'auteur de la demande, le tuteur choisi ou l'administrateur peuvent planifier la séance (403).
- Un tuteur ne peut pas avoir deux séances prévues à la même heure de début (409).
- La date doit être dans le futur et la durée d'au moins 15 minutes (400).
- Seuls les participants, ou l'administrateur, peuvent terminer ou annuler une séance (403).
- Une séance terminée ou annulée ne change plus de statut (409).
- Seul l'étudiant de la séance, ou l'administrateur, peut la noter : une seule fois, et après `DONE`.

## Communication avec les autres services

### Synchrone : MS2, avec Feign

| Appel | Pourquoi |
|---|---|
| `GET /api/profiles/tutors?courseId=` | Proposer les tuteurs d'un cours |
| `GET /api/profiles/{id}` | Connaître le compte du tuteur, pour contrôler les droits |

Un **disjoncteur** (Resilience4j) protège ces appels. À partir de 3 appels, si la moitié échoue, il arrête d'appeler MS2
pendant 10 secondes. `ProfileClientFallback` donne alors une réponse de secours : la liste des tuteurs est vide,
et planifier une séance répond 503.

### Asynchrone : RabbitMQ, échange `peerlearn.events`

| Événement | Envoyé quand | Contenu |
|---|---|---|
| `SessionCompleted` | la séance passe à `DONE` | sessionId, tutorId, studentId, courseId, durationMin, completedAt |
| `SessionRated` | la séance est notée | sessionId, tutorId, rating, ratedAt |

MS2 met à jour la note du tuteur, MS6 les statistiques et MS9 les notifications.

## Les fichiers importants

| Fichier | Rôle |
|---|---|
| `controller/TutoringController.java` | Reçoit les demandes HTTP |
| `service/TutoringService.java` | Contient les règles |
| `repository/` | Lit et écrit dans MySQL |
| `client/ProfileClient.java` | Appelle MS2 avec Feign |
| `messaging/EventPublisher.java` | Envoie les événements à RabbitMQ |
| `config/SecurityConfig.java` | Donne les droits de chaque rôle |
| `config/PlatformAuthFilter.java` | Lit et vérifie le jeton |

## Selon la branche

| | `projet-complet` (version finale) | `main` |
|---|---|---|
| Dossier | `Backend/ms4-tutoring` | `ms4-tutoring` |
| Jeton | signé par Keycloak | signé par MS1 |
| Réglages | Config Server (`tutoring.properties`), ou valeurs locales s'il est arrêté | valeurs locales |
| Demande déjà acceptée | refusée (409), même si deux personnes acceptent en même temps | non contrôlé |

## Lancer et essayer

Dans la branche `projet-complet` :

```bash
cd Backend
docker compose -f docker-compose.yml -f docker-compose.sans-xampp.yml up -d --build
```

1. Ouvrir http://localhost:8080/swagger-ui.html.
2. Choisir « MS1 - Comptes », se connecter avec `POST /api/auth/login` et copier `accessToken`.
3. Choisir « MS4 - Tutorat », cliquer sur **Authorize** et coller le jeton.

Dans Docker, le port 8084 n'est pas ouvert sur le PC : on passe toujours par la gateway.

## Tests

`mvn test` demande un MySQL démarré (port 3307 par défaut, à changer avec `DB_URL`).
Dans `projet-complet`, `AcceptRequestTest` vérifie qu'une demande n'est acceptée qu'une seule fois.

## Limite connue

Si RabbitMQ est arrêté, la séance est bien enregistrée mais l'événement est perdu : l'erreur est seulement écrite dans les journaux.
Amélioration possible : garder l'événement dans la base et le renvoyer plus tard (pattern Outbox).
