-- ============================================================
-- EvenUC - Donnees de test
-- Tous les comptes ont le mot de passe : motdepasse123
-- ============================================================

-- Utilisateurs : 2 organisateurs (id 1-2) + 4 etudiants (id 3-6)
INSERT INTO utilisateur (nom, courriel, mot_de_passe, role) VALUES
('Club Techno',   'techno@uc.ca',  '$2a$10$a62SgdOxi2UztBHxIBfZcuDGHLET8g0f5AF27ZIGsR0/Yctw52cke', 'ORGANISATEUR'),
('Club Sportif',  'sport@uc.ca',   '$2a$10$a62SgdOxi2UztBHxIBfZcuDGHLET8g0f5AF27ZIGsR0/Yctw52cke', 'ORGANISATEUR'),
('Léa Roy',       'lea@uc.ca',     '$2a$10$a62SgdOxi2UztBHxIBfZcuDGHLET8g0f5AF27ZIGsR0/Yctw52cke', 'ETUDIANT'),
('Samuel Tremblay','samuel@uc.ca', '$2a$10$a62SgdOxi2UztBHxIBfZcuDGHLET8g0f5AF27ZIGsR0/Yctw52cke', 'ETUDIANT'),
('Amira Haddad',  'amira@uc.ca',   '$2a$10$a62SgdOxi2UztBHxIBfZcuDGHLET8g0f5AF27ZIGsR0/Yctw52cke', 'ETUDIANT'),
('Kevin Nguyen',  'kevin@uc.ca',   '$2a$10$a62SgdOxi2UztBHxIBfZcuDGHLET8g0f5AF27ZIGsR0/Yctw52cke', 'ETUDIANT');

-- Categories (id 1-5)
INSERT INTO categorie (nom) VALUES
('Conférence'), ('Atelier'), ('Sport'), ('Social'), ('Carrière');

-- Evenements (id 1-8)
INSERT INTO evenement (titre, description, lieu, date_debut, date_fin, capacite, statut, organisateur_id, categorie_id) VALUES
-- 1 : evenement PASSE (deja termine)
('Atelier Git', 'Initiation à Git et GitHub.', 'Labo A-110',
 '2026-11-20 13:00', '2026-11-20 15:00', 20, 'TERMINE', 1, 2),
-- 2 : evenement COMPLET (capacite 2, 2 confirmes plus bas)
('Atelier Python', 'Petit groupe, places limitées.', 'Labo A-112',
 '2026-12-17 10:00', '2026-12-17 12:00', 2, 'PUBLIE', 1, 2),
-- 3
('Tournoi de soccer', 'Tournoi amical entre étudiants.', 'Gymnase',
 '2026-12-19 18:00', '2026-12-19 21:00', 30, 'PUBLIE', 2, 3),
-- 4
('Soirée de fin de session', 'Musique et collations.', 'Café étudiant',
 '2026-12-20 19:00', '2026-12-20 23:00', 80, 'PUBLIE', 2, 4),
-- 5
('Salon de l''emploi', 'Rencontre avec des employeurs.', 'Agora',
 '2027-01-15 09:00', '2027-01-15 16:00', 100, 'PUBLIE', 1, 5),
-- 6 : evenement ANNULE
('Match de basket', 'Annulé faute de salle.', 'Gymnase',
 '2026-12-22 18:00', '2026-12-22 20:00', 20, 'ANNULE', 2, 3),
-- 7 : la Conference IA du scenario
('Conférence IA', 'Introduction aux modèles de langage et démonstrations.', 'Salle B-204',
 '2026-12-18 13:00', '2026-12-18 15:00', 40, 'PUBLIE', 1, 1),
-- 8
('Yoga du midi', 'Séance de détente.', 'Salle C-010',
 '2027-01-20 12:00', '2027-01-20 13:00', 15, 'PUBLIE', 2, 3);

-- Inscriptions (10, statuts varies)
INSERT INTO inscription (etudiant_id, evenement_id, statut) VALUES
(3, 1, 'PRESENT'),     -- Lea etait a l'atelier Git
(4, 1, 'ABSENT'),      -- Samuel n'est pas venu
(5, 2, 'CONFIRMEE'),   -- atelier Python : 1/2
(6, 2, 'CONFIRMEE'),   -- atelier Python : 2/2 -> COMPLET
(3, 2, 'EN_ATTENTE'),  -- Lea attend (mais c'est complet)
(4, 3, 'CONFIRMEE'),
(5, 3, 'REFUSEE'),
(6, 4, 'EN_ATTENTE'),
(3, 6, 'ANNULEE'),     -- annulee car l'evenement est annule
(4, 7, 'CONFIRMEE');
