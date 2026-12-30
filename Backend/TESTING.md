# Guide de test — PeerLearn (MS1 à MS9, gateway, Eureka, Config Server, Keycloak)

Prérequis : JDK 17+, Maven 3.9+, Docker Desktop. Tout se lance depuis le dossier `Backend/`.

## 1. Tests automatiques (sans Docker, bases H2 en mémoire)
```bash
for m in eureka-server api-gateway ms1-auth ms2-profile ms6-analytics; do (cd $m && mvn -q test) || echo "ÉCHEC $m"; done
```
Attendu : aucun « ÉCHEC ». MS2 = 31 tests (7 endpoints + événements). Sous Windows PowerShell, lancer `mvn test` dans chaque dossier.

Les autres services sont testés par GitHub Actions (`../.github/workflows/ci.yml`). MS3 et MS4 ont besoin de MySQL,
MS7 (Node.js) et MS9 (Python) de MongoDB. MS8 (Python) n'a besoin d'aucune base : l'IA y est remplacée par de fausses réponses.
```bash
(cd ms7-forum-node && npm ci && npm test)
(cd ms8-ai && pip install -r requirements-dev.txt && python -m pytest -q)
(cd ms9-notification && pip install -r requirements-dev.txt && python -m pytest -q)
```

## 2. Pile complète
```bash
docker compose -f docker-compose.yml -f docker-compose.sans-xampp.yml up -d --build
docker compose ps                      # tout doit être Up (mysql, mongodb, rabbitmq et keycloak : healthy)
```
Sans le deuxième fichier, MS5 cherche sa base dans XAMPP (port 3306), qui doit alors être démarré.

Eureka http://localhost:8761 doit lister **API-GATEWAY, AUTH, PROFILE, COURSE-RESOURCE, TUTORING, ASSESSMENT (2 exemplaires), ANALYTICS, FORUM-CHAT, AI, NOTIFICATION** (≈ 1 min).
Config Server : http://localhost:8888/auth/docker doit afficher les réglages de MS1.
RabbitMQ http://localhost:15672 (guest/guest) → onglet Queues : `profile.account-registered`, `profile.session-rated`,
`analytics.session-events`, `analytics.quiz-submitted`, `analytics.post-created`, `assessment.course-created`,
`forum.course-created`, `notification.events`.

## 3. Scénario de bout en bout (via la gateway :8080)
```bash
G=http://localhost:8080; J='Content-Type: application/json'

# 3.1 MS1 : inscription (déclenche AccountRegistered) puis login
curl -s -X POST $G/api/auth/register -H "$J" -d '{"email":"tuteur@esprit.tn","password":"secret123","fullName":"Tuteur Un","role":"STUDENT"}'
TOKEN=$(curl -s -X POST $G/api/auth/login -H "$J" -d '{"email":"tuteur@esprit.tn","password":"secret123"}' | jq -r .accessToken)
ACC=$(curl -s $G/api/auth/me -H "Authorization: Bearer $TOKEN" | jq -r .id)
A="Authorization: Bearer $TOKEN"

# 3.2 MS2 : le profil a été créé AUTOMATIQUEMENT par l'événement (attendre 1-2 s)
PID=$(curl -s $G/api/profiles/by-account/$ACC -H "$A" | jq -r .id); echo "profil=$PID"      # 200, fullName "Tuteur Un"

# 3.3 MS2 : matière maîtrisée + disponibilité + tuteurs
curl -s -X POST $G/api/profiles/$PID/subjects -H "$A" -H "$J" -d '{"courseId":10,"type":"STRENGTH"}'          # 201
curl -s -X POST $G/api/profiles/$PID/availabilities -H "$A" -H "$J" -d '{"dayOfWeek":"MONDAY","startTime":"14:00","endTime":"16:00"}'   # 201
curl -s "$G/api/profiles/tutors?courseId=10" -H "$A" | jq '.[].fullName'                                     # ["Tuteur Un"]

# 3.4 MS2 + MS6 : événement SessionRated publié comme le ferait MS4
pub(){ curl -s -u guest:guest -H 'content-type:application/json' -X POST \
  http://localhost:15672/api/exchanges/%2F/peerlearn.events/publish \
  -d "{\"properties\":{\"content_type\":\"application/json\"},\"routing_key\":\"$1\",\"payload\":$(jq -Rn --arg p "$2" '$p'),\"payload_encoding\":\"string\"}"; }
pub SessionRated "{\"sessionId\":1,\"tutorId\":$PID,\"rating\":5,\"ratedAt\":\"2026-12-07T10:00:00\"}"      # {"routed":true}
pub SessionRated "{\"sessionId\":1,\"tutorId\":$PID,\"rating\":1,\"ratedAt\":\"2026-12-07T10:00:00\"}"      # rejoué : ignoré
pub SessionRated "{\"sessionId\":2,\"tutorId\":$PID,\"rating\":4,\"ratedAt\":\"2026-12-07T11:00:00\"}"
sleep 2
curl -s $G/api/profiles/$PID/reputation -H "$A"      # rating 4.5, ratingCount 2  (la session 1 n'est comptée qu'une fois)

# 3.5 MS6 : séance terminée + tableau de bord (compte enseignant créé par le seed MS1)
pub SessionCompleted "{\"sessionId\":1,\"tutorId\":$PID,\"studentId\":99,\"courseId\":10,\"durationMin\":60,\"completedAt\":\"2026-12-07T10:00:00\"}"
sleep 2
curl -s "$G/api/analytics/top-tutors" | jq
T=$(curl -s -X POST $G/api/auth/login -H "$J" -d '{"email":"teacher@peerlearn.tn","password":"teacher123"}' | jq -r .accessToken)
curl -s $G/api/analytics/dashboard -H "Authorization: Bearer $T" | jq                                           # 200
curl -s -o /dev/null -w "%{http_code}\n" $G/api/analytics/dashboard -H "$A"                                   # 403 (STUDENT)
```

## 4. Cas d'erreur attendus
| Requête | Code |
|---|---|
| `GET $G/api/profiles/$PID` sans jeton | 401 |
| `POST /api/profiles` même compte deux fois | 409 |
| `POST /api/profiles/{id}/subjects` avec `"type":"X"` | 400 |
| `POST /api/profiles/{id}/availabilities` fin < début ou jour invalide | 400 |
| `GET /api/profiles/999999` ou `/999999/reputation` | 404 |
| `GET /api/profiles/tutors` sans `courseId` | 400 |
| `curl -H 'X-User-Role: ADMIN' $G/api/analytics/dashboard` (en-tête forgé, sans jeton) | 403 (la gateway supprime les `X-User-*` sans Bearer) |
| MS1 : email déjà pris / compte désactivé / non-ADMIN sur `/accounts` | 409 / 403 / 403 |

Note : les comptes du seed MS1 (`student1@peerlearn.tn`…) sont insérés **sans** événement ; ils n'ont donc pas de profil MS2
(créez-le avec `POST /api/profiles`). Utilisez `/api/auth/register` pour tester le flux événementiel.

## 5. Keycloak
- Console : http://localhost:8180 (identifiants `KEYCLOAK_ADMIN*` dans `docker-compose.yml`), realm **peerlearn**.
- Le realm (rôles STUDENT, TEACHER, ADMIN et client `peerlearn-app`) est importé depuis `keycloak/peerlearn-realm.json` au premier démarrage.
- `POST /api/auth/login` renvoie un jeton signé par Keycloak (RS256). La gateway **et chaque service** vérifient sa signature, son émetteur et sa date.
- En mode Keycloak, les en-têtes `X-User-*` ne sont plus acceptés à la place d'un jeton, même en appelant un service directement.
- Un compte créé avant Keycloak, ou un compte du seed, est ajouté à Keycloak à sa première connexion. Il n'apparaît donc pas dans la console avant.
- Sans Docker, `AUTH_KEYCLOAK_ENABLED` vaut `false` : MS1 signe lui-même des jetons HS256.

## 6. MS7 forum-chat
Endpoints, règles et chat : voir `ms7-forum-node/README.md`. Une question créée doit apparaître dans MS6 (queue `analytics.post-created`).

## 7. MS8 assistant IA et MS9 notifications
- MS8 : `POST $G/api/ai/chat`, à essayer depuis Swagger (http://localhost:8080/swagger-ui.html, « MS8 - Assistant IA »).
  Sans `GEMINI_API_KEY`, il répond avec des règles simples, sans IA.
- MS9 : après l'inscription du § 3.1, `curl -s $G/api/notifications -H "$A"` doit contenir « Bienvenue sur PeerLearn ! ».
  Sans jeton : 401.

## 8. Arrêt
`docker compose down`. Attention : ajouter `-v` efface toutes les données (MySQL, MongoDB et Keycloak).
