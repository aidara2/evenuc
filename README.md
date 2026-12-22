# ÉvénUC

Application de gestion des inscriptions aux activités de l'Association étudiante du Collège Universel.

Le projet contient trois dossiers :

| Dossier | Contenu |
|---|---|
| `evenuc-bd/` | PostgreSQL dans Docker : `docker-compose.yml`, `schema.sql`, `insert.sql` |
| `evenuc-api/` | API REST Spring Boot (Java 17+, JPA, Spring Security, JWT, BCrypt, Bean Validation) |
| `evenuc-android/` | Application Android (Java, XML, Retrofit + Gson) |

## Prérequis

- Docker Desktop
- Java 17 ou plus récent (`java -version`)
- Android Studio (Ladybug 2024.2 ou plus récent) avec un émulateur
- Maven n'est **pas** nécessaire : `mvnw.cmd` le télécharge automatiquement.
- Le port **8080** doit être libre (sous Windows, arrêter le service `Oracle...TNSListener` s'il est installé).

## 1. Lancer la base de données

```
cd evenuc-bd
copy .env.example .env        (puis choisir DB_PASSWORD dans .env)
docker compose up -d
```

Au premier démarrage, `schema.sql` puis `insert.sql` sont exécutés automatiquement.
Pour repartir de zéro (recharger les données de test) : `docker compose down -v` puis `docker compose up -d`.

## 2. Lancer l'API

Les secrets (mot de passe de la BD, clé JWT) sont lus dans un fichier `.env` ou dans des variables d'environnement. Ils ne sont jamais écrits dans le code.

```
cd evenuc-api
copy .env.example .env        (mettre le même DB_PASSWORD que dans evenuc-bd/.env)
mvnw.cmd spring-boot:run
```

| Variable | Rôle | Défaut |
|---|---|---|
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER` | Connexion PostgreSQL | `localhost`, `5432`, `evenuc`, `evenuc` |
| `DB_PASSWORD` | Mot de passe de la BD | (obligatoire) |
| `JWT_SECRET` | Clé de signature des jetons, 32 caractères min. | (obligatoire) |
| `JWT_EXPIRATION_MS` | Durée de vie du jeton | `86400000` (24 h) |

Vérification : `curl http://localhost:8080/api/evenements` renvoie la liste des événements en JSON.

## 3. Lancer l'application Android

1. Android Studio → **File → Open** → choisir le dossier `evenuc-android`.
2. Attendre la synchronisation Gradle.
3. Démarrer un émulateur, puis cliquer sur **Run ▶**.

L'émulateur joint l'API à l'adresse `http://10.0.2.2:8080/` (l'API doit être démarrée).

## Comptes de test

Tous les comptes ont le mot de passe **`motdepasse123`**.

| Courriel | Rôle | Nom |
|---|---|---|
| techno@uc.ca | ORGANISATEUR | Club Techno |
| sport@uc.ca | ORGANISATEUR | Club Sportif |
| lea@uc.ca | ETUDIANT | Léa Roy |
| samuel@uc.ca | ETUDIANT | Samuel Tremblay |
| amira@uc.ca | ETUDIANT | Amira Haddad |
| kevin@uc.ca | ETUDIANT | Kevin Nguyen |

Données initiales : 5 catégories, 8 événements (dont l'Atelier Python complet, l'Atelier Git passé et le Match de basket annulé) et 10 inscriptions dans des statuts variés.

## Règles d'affaires (dans la couche Service de l'API)

| Règle | Où | Code HTTP |
|---|---|---|
| R1 Capacité | `InscriptionService.changerStatut` | 409 |
| R2 Doublon | `InscriptionService.demander` + contrainte `UNIQUE` en BD | 409 |
| R3 Événement annulé, terminé ou commencé | `InscriptionService.demander` | 400 |
| R4 Transitions de statut | `InscriptionService.TRANSITIONS` | 400 |
| R5 Annulation d'événement (`@Transactional`) | `EvenementService.annuler` | 200 |
| R6 Propriété | `EvenementService.verifierProprietaire`, `InscriptionService.changerStatut` | 403 |
| R7 Places restantes | `EvenementService.versDto` | — |

Transitions permises : `EN_ATTENTE → CONFIRMEE / REFUSEE / ANNULEE` et `CONFIRMEE → ANNULEE / PRESENT / ABSENT`.
