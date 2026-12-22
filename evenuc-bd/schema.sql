-- ============================================================
-- EvenUC - Schema de la base de donnees (4 tables)
-- ============================================================

-- 1) Les utilisateurs : etudiants et organisateurs
CREATE TABLE utilisateur (
    id            SERIAL PRIMARY KEY,
    nom           VARCHAR(100) NOT NULL,
    courriel      VARCHAR(150) NOT NULL UNIQUE,
    mot_de_passe  VARCHAR(100) NOT NULL,           -- hache avec BCrypt
    role          VARCHAR(20)  NOT NULL
                  CHECK (role IN ('ETUDIANT', 'ORGANISATEUR')),
    date_creation TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2) Les categories d'evenements
CREATE TABLE categorie (
    id  SERIAL PRIMARY KEY,
    nom VARCHAR(50) NOT NULL UNIQUE
);

-- 3) Les evenements
CREATE TABLE evenement (
    id              SERIAL PRIMARY KEY,
    titre           VARCHAR(150) NOT NULL,
    description     TEXT,
    lieu            VARCHAR(150) NOT NULL,
    date_debut      TIMESTAMP    NOT NULL,
    date_fin        TIMESTAMP    NOT NULL,
    capacite        INTEGER      NOT NULL CHECK (capacite > 0),
    statut          VARCHAR(20)  NOT NULL DEFAULT 'PUBLIE'
                    CHECK (statut IN ('PUBLIE', 'ANNULE', 'TERMINE')),
    organisateur_id INTEGER      NOT NULL REFERENCES utilisateur(id),
    categorie_id    INTEGER      NOT NULL REFERENCES categorie(id),
    CHECK (date_fin > date_debut)
);

-- 4) Les inscriptions (relie un etudiant a un evenement)
CREATE TABLE inscription (
    id           SERIAL PRIMARY KEY,
    etudiant_id  INTEGER     NOT NULL REFERENCES utilisateur(id),
    evenement_id INTEGER     NOT NULL REFERENCES evenement(id),
    statut       VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE'
                 CHECK (statut IN ('EN_ATTENTE', 'CONFIRMEE', 'REFUSEE',
                                   'ANNULEE', 'PRESENT', 'ABSENT')),
    date_demande TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (etudiant_id, evenement_id)               -- regle R2 : pas de doublon
);
