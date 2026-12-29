# MS2 – Profiling (GeniusLab)

Microservice **Spring Boot 3.3 / Java 17 / MySQL / RabbitMQ**, port **8082**.
Responsabilité : profils étudiants, réponses au questionnaire, import CSV.

## Ouvrir dans IntelliJ
1. `File > Open` → sélectionner le dossier `ms2-profiling` (le `pom.xml`) → *Open as Project*.
2. Attendre l'import Maven. Vérifier `File > Project Structure > SDK = JDK 17+`.
3. Lancer l'infra locale : `docker compose -f docker-compose.dev.yml up -d` (MySQL, RabbitMQ, Keycloak).
4. Lancer `ProfilingApplication` (flèche verte). Swagger : http://localhost:8082/swagger-ui.html
5. Tester avec `samples/requests.http` (IntelliJ HTTP Client) – remplacer `@token`.

> Eureka (8761) et Config Server (8888) sont **optionnels** en dev : l'appli démarre sans eux
> (un warning de connexion Eureka s'affiche, c'est normal).

## Endpoints
| Verbe | Endpoint | Codes | Rôle requis |
|---|---|---|---|
| POST | /api/profiles | 201, 400, 409 | authentifié |
| GET | /api/profiles | 200, 403 | TEACHER, ADMIN |
| GET | /api/profiles/{id} | 200, 404 | authentifié (appelé en Feign par MS3, MS4) |
| GET | /api/profiles/by-account/{accountId} | 200, 404 | authentifié |
| PUT | /api/profiles/{id} | 200, 400, 404 | authentifié |
| POST | /api/profiles/{id}/answers | 201, 400, 404 | authentifié |
| POST | /api/imports (multipart `file`) | 202, 400, 415 | TEACHER, ADMIN |
| GET | /api/imports/{id} | 200, 404 | TEACHER, ADMIN |

## Format du CSV
`firstname,lastname` obligatoires ; `email`, `level` optionnels ; **toute autre colonne devient une réponse (Answer)**
(ex. `skills`, `gpa`, `language`) → exploitable par MS4 pour le clustering. Séparateur `,` ou `;`.

## Messagerie (exchange topic `studygroup.events`)
| Sens | Événement | Routing key | Queue | Autre service |
|---|---|---|---|---|
| Consomme | AccountRegistered | `account.registered` | `profiling.account-registered` | MS1 (producteur) |
| Produit | ProfileImported | `profile.imported` | `clustering.profile-imported` (déclarée par MS4) | MS4 (consommateur) |

**Contrat JSON à donner à vos camarades**
```json
// MS1 doit publier :
{ "accountId": 12, "keycloakId": "uuid", "email": "a@b.tn", "role": "STUDENT" }
// MS2 publie :
{ "importId": 3, "profileIds": [1,2,3], "occurredAt": "2026-04-14T09:00:00Z" }
```
MS4 doit déclarer la queue `clustering.profile-imported` liée à `profile.imported`.

## Sécurité
Resource server JWT (Keycloak, realm `studygroup`, issuer `http://localhost:8180/realms/studygroup`).
Les rôles sont lus dans `realm_access.roles` : créer les rôles **STUDENT, TEACHER, ADMIN** dans le realm.

## Docker
```
mvn clean package -DskipTests
docker build -t geniuslab/ms2-profiling .
```
Pour le `docker-compose.yml` global, utiliser les variables : `DB_URL`, `DB_USER`, `DB_PASSWORD`,
`RABBIT_HOST`, `EUREKA_URL`, `KEYCLOAK_ISSUER` (voir `application.yml`).
