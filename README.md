# PeerLearn

Plateforme de tutorat entre étudiants, en microservices.
Mini-projet ESPRIT MT-41, 2026-2027.

## Technologies

Java 17, Spring Boot 3, Node.js 22, Spring Cloud, Keycloak, RabbitMQ, MySQL, MongoDB, Docker Compose, React 19 + Vite.

## Services

| Service | Port | Rôle | Responsable |
|---|---|---|---|
| ms1-auth | 8081 | Comptes et connexion | Malek Nasri |
| ms2-profile | 8082 | Profils et notes | Nour Elhouda Charni |
| ms3-course-resource | 8083 | Cours et ressources | Zaineb Ben Ayed |
| ms4-tutoring | 8084 (interne) | Tutorat | Mohamed Koussay Elkar |
| ms5-assessment | 8085 | Quiz et scores | Ahmed Mokhtar |
| ms6-analytics | 8086 | Statistiques | Oussema Matmati |
| ms7-forum-node | 8087 | Forum et chat | Commun |

## Lancer le projet

Prérequis : Docker Desktop, XAMPP (MySQL port 3306, `root` sans mot de passe) et Node.js 22.

Démarrer Docker Desktop et MySQL dans XAMPP, puis :

```bash
cd Backend
docker compose up -d --build
node demo/remplir.mjs
```

La dernière commande ajoute les données de démonstration. Attendez que tous les services apparaissent dans Eureka avant de la lancer.

Sans XAMPP :

```bash
docker compose -f docker-compose.yml -f docker-compose.sans-xampp.yml up -d --build
```

## Adresses

| Outil | Adresse |
|---|---|
| Site | http://localhost:5173 |
| Swagger | http://localhost:8080/swagger-ui.html |
| Eureka | http://localhost:8761 |
| Keycloak | http://localhost:8180 |
| RabbitMQ | http://localhost:15672 |
| Mailpit | http://localhost:8026 |
| Grafana | http://localhost:3001 |

## Tests

Voir [TESTING.md](Backend/TESTING.md).
