# PeerLearn - Site web

Le site de PeerLearn, écrit avec **React** et **Vite**.
Il appelle toujours l'API Gateway, jamais un microservice directement.

## Les pages

| Page | Dossier | Service utilisé |
|---|---|---|
| Accueil | `src/home` | plusieurs |
| Connexion, inscription, mot de passe oublié | `src/auth` | MS1, Keycloak |
| Cours | `src/courses` | MS3 |
| Quiz | `src/quiz` | MS5 |
| Tutorat | `src/tutoring` | MS4 |
| Forum et chat | `src/forum` | MS7 |
| Statistiques | `src/analytics` | MS6 |
| Profil et tuteurs | `src/profiles` | MS2 |
| Comptes (administrateur seulement) | `src/accounts` | MS1 |
| Assistant IA | `src/assistant` | MS8 |
| Notifications | `src/notifications` | MS9 |

## Les fichiers importants

| Fichier | Rôle |
|---|---|
| `src/App.jsx` | Liste des pages et session de l'utilisateur |
| `src/services/api.js` | Ajoute le jeton à chaque demande et traduit les erreurs |
| `src/services/keycloakService.js` | Connexion par la page de Keycloak |
| `src/common` | Petits éléments réutilisés partout |
| `nginx.conf` | Dans Docker : envoie `/api` et `/ws` vers la gateway |

## Lancer

Avec tout le projet : voir le [README principal](../README.md). Le site est sur http://localhost:5173.

Pour développer, il faut Node.js 22 et un backend démarré. Le port 5173 doit être libre :
arrêter d'abord le conteneur `peerlearn-frontend`.

```bash
npm ci
npm run dev
```

## Vérifier

```bash
npm run lint    # cherche les erreurs dans le code
npm run build   # construit le site
```

GitHub Actions lance aussi ces deux commandes (`.github/workflows/ci.yml`).
