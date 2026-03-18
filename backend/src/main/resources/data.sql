-- Nettoie d'abord tout
DELETE FROM trajet;
DELETE FROM reservation;
DELETE FROM annonce;
DELETE FROM utilisateur;

-- ========== UTILISATEURS ==========

-- Mot de passe utilisé pour tous les utilisateurs : "test123" (hashé avec BCrypt) --
INSERT OR IGNORE INTO utilisateur (id, nom, prenom, email, mot_de_passe, nom_utilisateur) VALUES (1, 'Desjardins', 'Olivier', 'olivier@gmail.com', '$2a$10$azCVNAtFneGtU9B59mQDo.ZRZPADfzjnbtDiksdKFcrac2wSMC/7O', 'olivier');
INSERT OR IGNORE INTO utilisateur (id, nom, prenom, email, mot_de_passe, nom_utilisateur) VALUES (2, 'Mbaye', 'Ramatoulaye', 'rama@gmail.com', '$2a$10$azCVNAtFneGtU9B59mQDo.ZRZPADfzjnbtDiksdKFcrac2wSMC/7O', 'rama');
INSERT OR IGNORE INTO utilisateur (id, nom, prenom, email, mot_de_passe, nom_utilisateur) VALUES (3, 'Nguyen', 'Annie', 'annie.nguyen@hotmail.com', '$2a$10$azCVNAtFneGtU9B59mQDo.ZRZPADfzjnbtDiksdKFcrac2wSMC/7O', 'annie');
INSERT OR IGNORE INTO utilisateur (id, nom, prenom, email, mot_de_passe, nom_utilisateur) VALUES (4, 'Tremblay', 'Marie', 'marie.tremblay@outlook.com', '$2a$10$azCVNAtFneGtU9B59mQDo.ZRZPADfzjnbtDiksdKFcrac2wSMC/7O', 'marie');
INSERT OR IGNORE INTO utilisateur (id, nom, prenom, email, mot_de_passe, nom_utilisateur) VALUES (5, 'Gagnon', 'Pierre', 'pierre.gagnon@yahoo.com', '$2a$10$azCVNAtFneGtU9B59mQDo.ZRZPADfzjnbtDiksdKFcrac2wSMC/7O', 'pierre');

-- ========== ANNONCES ==========

-- Annonces d'Olivier (Conducteur ID=1)
INSERT INTO annonce (id, id_conducteur, lieu_depart, lieu_arrivee, date_heure_depart, nombre_places_total, nombre_places_restantes, prix_par_place, date_heure_creation, description)
VALUES (1, 1, 'Montréal', 'Québec', '2026-03-01 08:00:00', 4, 2, 25.0, '2026-02-18 22:00:00', 'Trajet direct par l''autoroute 20. Départ ponctuel.');

INSERT INTO annonce (id, id_conducteur, lieu_depart, lieu_arrivee, date_heure_depart, nombre_places_total, nombre_places_restantes, prix_par_place, date_heure_creation, description) 
VALUES (2, 1, 'Laval', 'Trois-Rivières', '2026-04-02 10:00:00', 3, 2, 28.0, '2026-02-18 23:00:00', 'Arrêt possible à Berthierville. Bagages légers seulement.');

-- Annonce de Marie (Conducteur ID=4)
INSERT INTO annonce (id, id_conducteur, lieu_depart, lieu_arrivee, date_heure_depart, nombre_places_total, nombre_places_restantes, prix_par_place, date_heure_creation, description) 
VALUES (3, 4, 'Québec', 'Montréal', '2026-04-03 09:00:00', 3, 2, 30.0, '2026-02-19 10:00:00', 'Véhicule climatisé. Musique au choix des passagers.');

-- ========== RÉSERVATIONS POUR OLIVIER (Conducteur ID=1) ==========

-- ANNONCE 1 : Montréal → Québec (4 places, 1 restante)
-- EN ATTENTE (1)
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation) 
VALUES (1, 1, 2, 'EN ATTENTE', 1, '2026-04-18 23:00:00');

-- ACCEPTÉES (2)
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision) 
VALUES (3, 1, 5, 'ACCEPTEE', 2, '2026-02-19 08:00:00', '2026-02-19 09:00:00');

INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision) 
VALUES (6, 1, 3, 'ACCEPTEE', 1, '2026-02-20 14:00:00', '2026-02-20 15:00:00');

-- ANNONCE 2 : Laval → Trois-Rivières (3 places, 0 restante = COMPLET)
-- EN ATTENTE (2) - Ces réservations NE PEUVENT PAS être acceptées car COMPLET
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation) 
VALUES (2, 2, 2, 'EN ATTENTE', 1, '2026-02-18 23:30:00');

INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation) 
VALUES (13, 2, 4, 'EN ATTENTE', 1, '2026-02-19 09:00:00');

INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation) 
VALUES (14, 2, 4, 'EN ATTENTE', 1, '2026-02-19 09:00:00');

-- ACCEPTÉES (1)
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision) 
VALUES (4, 2, 3, 'ACCEPTEE', 3, '2026-02-19 10:00:00', '2026-02-19 11:00:00');

-- ========== RÉSERVATIONS POUR MARIE (Conducteur ID=4) ==========

-- ANNONCE 3 : Québec → Montréal (3 places, 2 restantes)
-- EN ATTENTE (1)
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation) 
VALUES (5, 3, 2, 'EN ATTENTE', 1, '2026-02-20 12:00:00');

-- ACCEPTÉES (0)

-- ========== RÉCAPITULATIF ==========

-- Ramatoulaye (ID=2) comme passager :
-- - EN ATTENTE : Annonce 1 (Olivier), Annonce 2 (Olivier - ne peut pas être acceptée, COMPLET), Annonce 3 (Marie)
-- - ACCEPTÉE : Annonce 1 (Olivier)

-- Annie (ID=3) comme passager :
-- - EN ATTENTE : (aucune)
-- - ACCEPTÉE : Annonce 1 (Olivier), Annonce 2 (Olivier)

-- Pierre (ID=5) comme passager :
-- - EN ATTENTE : (aucune)
-- - ACCEPTÉE : Annonce 1 (Olivier)

-- Olivier (ID=1) :
-- - Conducteur de 2 annonces
-- - Passager : (aucune réservation)

-- Marie (ID=4) :
-- - Conducteur de 1 annonce
-- - Passager : EN ATTENTE sur Annonce 2 (Olivier - ne peut pas être acceptée, COMPLET)
INSERT OR IGNORE INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation)
VALUES (1, 1, 2, 'EN ATTENTE', 1, '2026-02-18 23:00:00');
INSERT OR IGNORE INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation)
VALUES (2, 2, 3, 'EN ATTENTE', 1, '2026-02-18 23:30:00');

-- ========== TRAJETS ==========

INSERT OR IGNORE INTO trajet (id, id_reservation_acceptee, statut_trajet, evaluation_note_conducteur, evaluation_commentaire_conducteur, evaluation_note_passager, evaluation_commentaire_passager) VALUES (1, 3, 'EN_COURS', 5, 'Olivier était un excellent conducteur, très ponctuel et courtois.', 5, null);

INSERT OR IGNORE INTO trajet (id, id_reservation_acceptee, statut_trajet, evaluation_note_conducteur, evaluation_commentaire_conducteur, evaluation_note_passager, evaluation_commentaire_passager) VALUES (2, 4, 'EN_COURS', null, null, null, null);

INSERT OR IGNORE INTO trajet (id, id_reservation_acceptee, statut_trajet, evaluation_note_conducteur, evaluation_commentaire_conducteur, evaluation_note_passager, evaluation_commentaire_passager) VALUES (3, 6, 'EN_COURS', 5, null, 3, null);


