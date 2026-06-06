# Déploiement — Plateforme de dépôt de livrables (ENSIAS)

Ce document décrit comment construire, lancer et déployer la plateforme.

## Stack technique

- **Backend** : Spring Boot 3.4 (Java 17)
- **Base de données** : SQLite (fichier local)
- **Sécurité** : Spring Security + JWT (rôles ADMIN / ENCADRANT / ETUDIANT)
- **Frontend** : HTML / Bootstrap / JavaScript (servi par le backend)
- **Stockage fichiers** : répertoire serveur local
- **CI/CD** : GitHub Actions
- **Conteneurisation** : Docker

---

## 1. Lancement en local (développement)

Prérequis : JDK 17+ et Maven (ou le wrapper fourni).

```bash
cd backend
mvn spring-boot:run
```

Accès : http://localhost:8080/login.html

Comptes de démonstration créés au premier démarrage :

| Rôle      | Email                | Mot de passe   |
|-----------|----------------------|----------------|
| Admin     | admin@ensias.ma      | Admin@123      |
| Encadrant | encadrant@ensias.ma  | Encadrant@123  |
| Étudiant  | etudiant@ensias.ma   | Etudiant@123   |

---

## 2. Construire le JAR exécutable

```bash
cd backend
mvn clean package
```

Le JAR est généré dans `backend/target/livrables-0.0.1-SNAPSHOT.jar`.

Pour le lancer :

```bash
java -jar backend/target/livrables-0.0.1-SNAPSHOT.jar
```

---

## 3. Déploiement avec Docker (recommandé)

### Option A — docker compose (le plus simple)

Depuis la racine du projet :

```bash
docker compose up -d --build
```

L'application est disponible sur le port 8080. Les données (base SQLite +
fichiers téléversés) sont persistées dans le volume Docker `livrables-data`.

Pour arrêter :

```bash
docker compose down
```

### Option B — Docker seul

```bash
cd backend
docker build -t plateforme-livrables .
docker run -d -p 8080:8080 \
  -e JWT_SECRET="<votre-cle-base64>" \
  -e APP_SEED_ADMIN_PASSWORD="<mot-de-passe-admin>" \
  -v livrables-data:/app/data \
  --name plateforme-livrables \
  plateforme-livrables
```

---

## 4. Variables d'environnement (production)

| Variable                  | Rôle                                             | Défaut                  |
|---------------------------|--------------------------------------------------|-------------------------|
| `PORT`                    | Port d'écoute                                    | 8080                    |
| `JWT_SECRET`              | Clé de signature JWT (**Base64, à changer**)     | clé de démo             |
| `DB_URL`                  | URL JDBC de la base                              | `jdbc:sqlite:./data/livrables.db` |
| `STORAGE_LOCATION`        | Répertoire des fichiers téléversés               | `./data/uploads`        |
| `APP_SEED_ENABLED`        | Créer les comptes de démo au démarrage           | `true`                  |
| `APP_SEED_ADMIN_EMAIL`    | Email de l'admin initial                         | `admin@ensias.ma`       |
| `APP_SEED_ADMIN_PASSWORD` | Mot de passe de l'admin initial                  | `Admin@123`             |

### Générer une clé JWT sûre (Base64)

```bash
# Linux / macOS
openssl rand -base64 48
```

Mettez ensuite `APP_SEED_ENABLED=false` une fois la première initialisation
faite, pour ne pas recréer les comptes de démo.

---

## 5. Intégration continue (GitHub Actions)

Le workflow `.github/workflows/ci.yml` s'exécute à chaque push / pull request
sur `main` ou `master` :

1. **Build & Test** : compile le projet et lance les tests (`mvn verify`).
2. **Docker** : construit l'image Docker (sur push vers la branche principale).

La publication sur un registre (GitHub Container Registry, Docker Hub...) est
préparée en commentaire dans le workflow ; il suffit de la décommenter et de
configurer les secrets.

---

## 6. Sauvegarde des données

Toutes les données sont dans le répertoire `data/` (ou le volume Docker
`livrables-data`) :
- `livrables.db` : base de données SQLite
- `uploads/` : fichiers des livrables déposés

Pour sauvegarder, il suffit de copier ce répertoire / volume.

---

## 7. Migration future vers PostgreSQL (optionnel)

Comme indiqué dans le document d'architecture, SQLite convient à la phase
initiale. Pour passer à PostgreSQL plus tard :
1. Ajouter la dépendance `org.postgresql:postgresql` dans `pom.xml`.
2. Définir `DB_URL`, `spring.datasource.username` et `password`.
3. Changer `spring.jpa.database-platform` vers le dialecte PostgreSQL.

Les entités JPA n'ont pas besoin d'être modifiées.
