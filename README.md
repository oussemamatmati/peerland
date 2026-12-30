# PeerLearn

Plateforme d'entraide entre étudiants : cours, quiz, tutorat, forum, chat, statistiques et notifications.
Mini-projet ESPRIT MT-41, 2026-2027.

Le projet est découpé en **9 microservices**. Le site ne parle qu'à une seule adresse : l'**API Gateway**.

## Architecture

```mermaid
flowchart LR
    Site[Site React :5173] --> GW[API Gateway :8080]
    Site -. page de connexion .-> KC[Keycloak :8180]
    GW --> MS[Microservices MS1 à MS9]
    MS --> DB[(MySQL / MongoDB)]
    MS <-- événements --> MQ[[RabbitMQ]]
    GW -. trouve les services .-> EU[Eureka :8761]
    MS -. s'inscrivent .-> EU
    CFG[Config Server :8888] -. réglages .-> GW
    CFG -. réglages .-> MS
    PR[Prometheus :9090] -. mesures .-> MS
    GR[Grafana :3001] --> PR
```

## Les microservices

| Service | Rôle | Port | Technologie | Base | Responsable |
|---|---|---|---|---|---|
| MS1 `ms1-auth` | Comptes, connexion, mot de passe oublié | 8081 | Java 17, Spring Boot | MySQL | Malek Nasri |
| MS2 `ms2-profile` | Profils, disponibilités, notes des tuteurs | 8082 | Java 17, Spring Boot | MySQL | Nour Elhouda Charni |
| MS3 `ms3-course-resource` | Modules, cours, ressources | 8083 | Java 17, Spring Boot | MySQL | Zaineb Ben Ayed |
| MS4 `ms4-tutoring` | Demandes d'aide et séances | 8084 (interne) | Java 17, Spring Boot | MySQL | Mohamed Koussay Elkar |
| MS5 `ms5-assessment` | Quiz et correction automatique | 8085 et 8095 | Java 17, Spring Boot | MySQL | Ahmed Mokhtar |
| MS6 `ms6-analytics` | Statistiques | 8086 | Java 17, Spring Boot | MySQL | Oussema Matmati |
| MS7 `ms7-forum-node` | Forum et chat en direct | 8087 | **Node.js**, Express | **MongoDB** | Commun |
| MS8 `ms8-ai` | Assistant IA | 8088 | **Python** | aucune | Commun |
| MS9 `ms9-notification` | Notifications | 8089 | **Python** | **MongoDB** | Commun |

MS7 a aussi une ancienne version en Java, gardée dans `Backend/ms7-forum-chat`.

## Les briques communes

| Brique | À quoi elle sert | Où |
|---|---|---|
| Eureka | L'annuaire : chaque service s'y inscrit, les autres le retrouvent par son nom | `Backend/eureka-server` |
| Config Server | Les réglages communs, à un seul endroit | `Backend/config-server`, `Backend/config-repo` |
| API Gateway | La porte d'entrée : envoie chaque demande au bon service | `Backend/api-gateway` |
| Keycloak | La connexion, les jetons et les rôles | `Backend/keycloak`, `Backend/keycloak-theme` |
| RabbitMQ | La poste : transporte les événements entre services | `Backend/docker-compose.yml` |

## Communication entre les services

### Synchrone, avec Feign (on attend la réponse)

| Qui appelle | Qui répond | Pourquoi |
|---|---|---|
| MS4 | MS2 | Lister les tuteurs d'un cours |
| MS4 | MS2 | Lire le profil du tuteur pour accepter une demande ou contrôler les droits sur une séance |
| MS5 | MS3 | Vérifier que le cours existe avant de créer ou modifier un quiz |

Fichiers : `ProfileClient.java` (MS4) et `CourseClient.java` (MS5).
Si MS2 est en panne, MS4 utilise une réponse de secours (`ProfileClientFallback.java`).
MS7 est en Node.js : il interroge MS3 en HTTP simple, sans Feign.

### Asynchrone, avec RabbitMQ (on envoie sans attendre)

| Événement | Envoyé par | Reçu par |
|---|---|---|
| `AccountRegistered` : compte créé | MS1 | MS2, MS9 |
| `CourseCreated` : cours créé | MS3 | MS5, MS7, MS9 |
| `QuizSubmitted` : quiz rendu | MS5 | MS6, MS9 |
| `SessionCompleted` : séance terminée | MS4 | MS6, MS9 |
| `SessionRated` : séance notée | MS4 | MS2, MS6, MS9 |
| `PostCreated` : question posée | MS7 | MS6, MS9 |

Tous passent par l'échange `peerlearn.events`.

## Sécurité

1. L'utilisateur se connecte. Keycloak lui donne un **jeton signé** qui contient son rôle.
2. Le site envoie ce jeton avec chaque demande.
3. La gateway vérifie le jeton. S'il est faux ou expiré, elle répond **401**.
4. Le microservice vérifie de nouveau le jeton, puis le **rôle** : `STUDENT`, `TEACHER` ou `ADMIN`.

Une demande sans jeton traverse la gateway, qui efface toute identité falsifiée.
C'est ensuite le microservice qui refuse (401 ou 403), sauf pour ses adresses publiques.

La page de connexion de Keycloak reprend les couleurs du site.
Pour la voir, cliquer sur « Se connecter avec Keycloak ».

## Démarrer

Il faut Docker Desktop, avec environ 6 Go de mémoire libre.

```bash
cd Backend
docker compose -f docker-compose.yml -f docker-compose.sans-xampp.yml up -d --build
```

Attendre que tous les services soient inscrits dans Eureka.

> **Attention**
> - Avec `docker compose up -d` seul, MS5 cherche sa base dans **XAMPP**, qui doit alors être démarré (port 3306).
> - `docker compose down -v` **efface toutes les données**.

Pour ajouter des données de démonstration (Node.js 22 nécessaire) : `node demo/remplir.mjs`, depuis `Backend`.

L'assistant IA a besoin d'une clé Gemini (`GEMINI_API_KEY`, voir `Backend/.env.example`).
Sans clé, il répond avec des règles simples.

## Adresses

| Quoi | Adresse | Identifiants |
|---|---|---|
| Site | http://localhost:5173 | voir ci-dessous |
| Swagger de tous les services | http://localhost:8080/swagger-ui.html | |
| Eureka | http://localhost:8761 | |
| Keycloak | http://localhost:8180 | admin / admin |
| RabbitMQ | http://localhost:15672 | guest / guest |
| Grafana | http://localhost:3001 | aucun |
| Prometheus | http://localhost:9090 | aucun |
| E-mails de test (Mailpit) | http://localhost:8026 | aucun |

Comptes de démonstration, pour un usage local seulement :

| Rôle | E-mail | Mot de passe |
|---|---|---|
| Administrateur | admin@peerlearn.tn | admin123 |
| Enseignant | teacher@peerlearn.tn | teacher123 |
| Étudiant | student1@peerlearn.tn | student123 |

## Démonstration proposée

1. **Eureka** : montrer les services inscrits.
2. **Site** : se connecter comme enseignant avec le bouton Keycloak.
3. **Asynchrone** : créer un cours, puis montrer la notification « Nouveau cours » (`CourseCreated`).
4. **Synchrone** : créer un quiz ; MS5 demande à MS3 si le cours existe.
5. **Rôles** : se connecter comme étudiant ; il ne peut plus créer de cours ni de quiz.
   Se connecter comme administrateur ; lui seul voit la page « Comptes ».
6. **Swagger centralisé**, puis **Grafana**.

## Valeurs ajoutées

- Surveillance avec Prometheus et Grafana : `Backend/monitoring`.
- Swagger de tous les services sur la gateway.
- Répartition de charge : MS5 tourne en 2 exemplaires.
- Disjoncteur sur les appels de MS4 vers MS2 (Resilience4j).
- Tests automatiques avec GitHub Actions : `.github/workflows/ci.yml`.
- Assistant IA (MS8) et notifications (MS9).

## Tests et autres documents

- Guide de test : [Backend/TESTING.md](Backend/TESTING.md)
- Site : [Frontend/README.md](Frontend/README.md)
- Services : [MS1](Backend/ms1-auth/README.md), [MS2](Backend/ms2-profile/README.md),
  [MS3](Backend/ms3-course-resource/README.md), [MS5](Backend/ms5-assessment/README.md),
  [MS6](Backend/ms6-analytics/README.md), [MS7](Backend/ms7-forum-node/README.md)

## Organisation des dossiers

- `Backend/` : les microservices et les briques communes.
- `Frontend/` : le site React.
- `api-gateway/`, `eureka-server/` et `ms6-analytics/`, à la racine : **anciennes copies**, non utilisées.
  Les versions actuelles sont dans `Backend/`.
