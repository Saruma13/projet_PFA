-- ===========================================================================
--  Schema de reference (SQLite) - Plateforme de depot de livrables (ENSIAS)
--  Genere a partir du MLD / MCD / diagramme de classes UML.
--
--  NOTE : ce script est fourni a titre de DOCUMENTATION et d'initialisation
--  manuelle. En execution, c'est Hibernate (spring.jpa.hibernate.ddl-auto)
--  qui cree/maintient automatiquement ces tables a partir des entites JPA.
--  TOUTES les tables de la plateforme sont desormais implementees.
-- ===========================================================================

PRAGMA foreign_keys = ON;

-- ---------------------------------------------------------------------------
--  PROMOTION                                                       (etape 1)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS promotion (
    id                TEXT PRIMARY KEY,                 -- UUID
    libelle           VARCHAR(100) NOT NULL,
    annee_academique  INTEGER      NOT NULL
);

-- ---------------------------------------------------------------------------
--  UTILISATEUR                                                     (etape 1)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS utilisateur (
    id                 TEXT PRIMARY KEY,                -- UUID
    email              VARCHAR(150) NOT NULL UNIQUE,
    mot_de_passe_hash  VARCHAR(255) NOT NULL,           -- BCrypt
    nom                VARCHAR(80)  NOT NULL,
    prenom             VARCHAR(80)  NOT NULL,
    role               VARCHAR(20)  NOT NULL,           -- ADMIN | ENCADRANT | ETUDIANT
    actif              BOOLEAN      NOT NULL DEFAULT 1,
    date_creation      TIMESTAMP    NOT NULL,
    promotion_id       TEXT,
    projet_id          TEXT,
    CONSTRAINT fk_utilisateur_promotion
        FOREIGN KEY (promotion_id) REFERENCES promotion (id),
    CONSTRAINT fk_utilisateur_projet
        FOREIGN KEY (projet_id) REFERENCES projet (id)
);

-- ---------------------------------------------------------------------------
--  PROJET                                                          (etape 1)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS projet (
    id            TEXT PRIMARY KEY,
    nom           VARCHAR(150) NOT NULL,
    description   TEXT,
    date_debut    DATE,
    date_fin      DATE,
    statut        VARCHAR(20)  NOT NULL,                -- EN_COURS | TERMINE | ARCHIVE
    promotion_id  TEXT,
    encadrant_id  TEXT,
    CONSTRAINT fk_projet_promotion FOREIGN KEY (promotion_id) REFERENCES promotion (id),
    CONSTRAINT fk_projet_encadrant FOREIGN KEY (encadrant_id) REFERENCES utilisateur (id)
);

-- Rattachement etudiant <-> projet (un etudiant appartient a un projet)
-- Dans l'entite Utilisateur, on ajoutera projet_id lors de l'etape "projets".

-- ---------------------------------------------------------------------------
--  LIVRABLE_ATTENDU                                                (etape 1)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS livrable_attendu (
    id                      TEXT PRIMARY KEY,
    nom                     VARCHAR(150) NOT NULL,
    date_limite             DATE,
    types_fichier_acceptes  VARCHAR(200),
    projet_id               TEXT,
    CONSTRAINT fk_livrable_projet FOREIGN KEY (projet_id) REFERENCES projet (id)
);

-- ---------------------------------------------------------------------------
--  SOUMISSION_LIVRABLE                                             (etape 1)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS soumission_livrable (
    id                   TEXT PRIMARY KEY,
    fichier_url          VARCHAR(500),
    numero_version       INTEGER      NOT NULL DEFAULT 1,
    date_depot           TIMESTAMP,
    statut               VARCHAR(20)  NOT NULL,         -- EN_ATTENTE | SOUMIS | EN_REVISION | REJETE | VALIDE
    motif_rejet          TEXT,
    commentaire_etudiant TEXT,
    livrable_attendu_id  TEXT,
    etudiant_id          TEXT,
    CONSTRAINT fk_soumission_livrable  FOREIGN KEY (livrable_attendu_id) REFERENCES livrable_attendu (id),
    CONSTRAINT fk_soumission_etudiant  FOREIGN KEY (etudiant_id)         REFERENCES utilisateur (id)
);

-- ---------------------------------------------------------------------------
--  COMMENTAIRE                                                     (etape 1)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS commentaire (
    id             TEXT PRIMARY KEY,
    contenu        TEXT NOT NULL,
    date_creation  TIMESTAMP NOT NULL,
    encadrant_id   TEXT,
    soumission_id  TEXT,
    CONSTRAINT fk_commentaire_encadrant  FOREIGN KEY (encadrant_id)  REFERENCES utilisateur (id),
    CONSTRAINT fk_commentaire_soumission FOREIGN KEY (soumission_id) REFERENCES soumission_livrable (id)
);

-- ---------------------------------------------------------------------------
--  ISSUE                                                           (etape 1)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS issue (
    id               TEXT PRIMARY KEY,
    titre            VARCHAR(200) NOT NULL,
    description      TEXT,
    type             VARCHAR(50),
    priorite         VARCHAR(20),                       -- LOW | MEDIUM | HIGH | CRITICAL
    statut           VARCHAR(20),                       -- OPEN | IN_PROGRESS | BLOCKED | DONE
    date_creation    TIMESTAMP,
    date_resolution  TIMESTAMP,
    projet_id        TEXT,
    declarant_id     TEXT,
    CONSTRAINT fk_issue_projet    FOREIGN KEY (projet_id)    REFERENCES projet (id),
    CONSTRAINT fk_issue_declarant FOREIGN KEY (declarant_id) REFERENCES utilisateur (id)
);

-- ---------------------------------------------------------------------------
--  NOTIFICATION                                                    (etape 1)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS notification (
    id               TEXT PRIMARY KEY,
    message          TEXT,
    type_evenement   VARCHAR(80),
    date_envoi       TIMESTAMP,
    est_lue          BOOLEAN NOT NULL DEFAULT 0,
    destinataire_id  TEXT,
    CONSTRAINT fk_notification_destinataire FOREIGN KEY (destinataire_id) REFERENCES utilisateur (id)
);

-- ---------------------------------------------------------------------------
--  JOURNAL_ACTIVITE                                                (etape 1)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS journal_activite (
    id              TEXT PRIMARY KEY,
    action          VARCHAR(200),
    date            TIMESTAMP,
    details         TEXT,
    utilisateur_id  TEXT,
    CONSTRAINT fk_journal_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur (id)
);
