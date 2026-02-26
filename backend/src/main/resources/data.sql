DELETE FROM reservation;
DELETE FROM annonce;
DELETE FROM utilisateur;

-- ========== UTILISATEURS ==========
INSERT INTO utilisateur (id, nom, prenom, email) VALUES (1, 'Desjardins', 'Olivier', 'olivier@gmail.com');
INSERT INTO utilisateur (id, nom, prenom, email) VALUES (2, 'Mbaye', 'Ramatoulaye', 'rama@gmail.com');
INSERT INTO utilisateur (id, nom, prenom, email) VALUES (3, 'Nguyen', 'Annie', 'annie.nguyen@hotmail.com');
INSERT INTO utilisateur (id, nom, prenom, email) VALUES (4, 'Tremblay', 'Marie', 'marie.tremblay@outlook.com');
INSERT INTO utilisateur (id, nom, prenom, email) VALUES (5, 'Gagnon', 'Pierre', 'pierre.gagnon@yahoo.com');

-- ========== ANNONCES ==========

-- Annonces d'Olivier (Conducteur ID=1)
INSERT INTO annonce (id, id_conducteur, lieu_depart, lieu_arrivee, date_heure_depart, nombre_places_total, nombre_places_restantes, prix_par_place, date_heure_creation, description) 
VALUES (1, 1, 'Montréal', 'Québec', '2026-03-01 08:00:00', 4, 1, 25.0, '2026-02-18 22:00:00', 'Trajet direct par l''autoroute 20. Départ ponctuel.');

INSERT INTO annonce (id, id_conducteur, lieu_depart, lieu_arrivee, date_heure_depart, nombre_places_total, nombre_places_restantes, prix_par_place, date_heure_creation, description) 
VALUES (2, 1, 'Laval', 'Trois-Rivières', '2026-03-02 10:00:00', 3, 0, 28.0, '2026-02-18 23:00:00', 'Arrêt possible à Berthierville. Bagages légers seulement.');

-- Annonce de Marie (Conducteur ID=4)
INSERT INTO annonce (id, id_conducteur, lieu_depart, lieu_arrivee, date_heure_depart, nombre_places_total, nombre_places_restantes, prix_par_place, date_heure_creation, description) 
VALUES (3, 4, 'Québec', 'Montréal', '2026-03-03 09:00:00', 3, 1, 30.0, '2026-02-19 10:00:00', 'Véhicule climatisé. Musique au choix des passagers.');

-- Annonce de Pierre (Conducteur ID=5)
INSERT INTO annonce (id, id_conducteur, lieu_depart, lieu_arrivee, date_heure_depart, nombre_places_total, nombre_places_restantes, prix_par_place, date_heure_creation) 
VALUES (4, 5, 'Sherbrooke', 'Montréal', '2026-03-04 14:00:00', 4, 2, 22.0, '2026-02-20 08:00:00');

-- ========== RÉSERVATIONS POUR OLIVIER (Conducteur ID=1) ==========

-- ANNONCE 1 : Montréal → Québec (4 places, 1 restante)
-- EN ATTENTE (2)
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation) 
VALUES (1, 1, 2, 'EN ATTENTE', 1, '2026-02-18 23:00:00');

INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation) 
VALUES (2, 1, 3, 'EN ATTENTE', 1, '2026-02-19 08:00:00');

-- ACCEPTÉES (1)
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision) 
VALUES (3, 1, 5, 'ACCEPTEE', 2, '2026-02-19 10:00:00', '2026-02-19 11:00:00');

-- ANNONCE 2 : Laval → Trois-Rivières (3 places, 0 restante = COMPLET)
-- EN ATTENTE (1)
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation) 
VALUES (4, 2, 2, 'EN ATTENTE', 1, '2026-02-20 09:00:00');

-- ACCEPTÉES (3)
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision) 
VALUES (5, 2, 4, 'ACCEPTEE', 1, '2026-02-19 12:00:00', '2026-02-19 13:00:00');

INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision) 
VALUES (6, 2, 3, 'ACCEPTEE', 1, '2026-02-19 14:00:00', '2026-02-19 15:00:00');

INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision) 
VALUES (7, 2, 5, 'ACCEPTEE', 1, '2026-02-19 16:00:00', '2026-02-19 17:00:00');

-- ========== RÉSERVATIONS POUR MARIE (Conducteur ID=4) ==========

-- ANNONCE 3 : Québec → Montréal (3 places, 1 restante)
-- EN ATTENTE (2)
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation) 
VALUES (8, 3, 1, 'EN ATTENTE', 1, '2026-02-20 10:00:00');

INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation) 
VALUES (9, 3, 5, 'EN ATTENTE', 1, '2026-02-20 11:00:00');

-- ACCEPTÉES (1)
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision) 
VALUES (10, 3, 2, 'ACCEPTEE', 2, '2026-02-19 15:00:00', '2026-02-19 16:00:00');

-- ========== RÉSERVATIONS POUR PIERRE (Conducteur ID=5) ==========

-- ANNONCE 4 : Sherbrooke → Montréal (4 places, 2 restantes)
-- EN ATTENTE (1)
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation) 
VALUES (11, 4, 3, 'EN ATTENTE', 1, '2026-02-21 09:00:00');

-- ACCEPTÉES (1)
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision) 
VALUES (12, 4, 1, 'ACCEPTEE', 2, '2026-02-20 14:00:00', '2026-02-20 15:00:00');

-- ========== RÉSERVATIONS CÔTÉ PASSAGERS ==========

-- Ramatoulaye (ID=2) comme passager :
-- - EN ATTENTE : Annonce 1 (Olivier), Annonce 2 (Olivier)
-- - ACCEPTÉE : Annonce 3 (Marie)

-- Annie (ID=3) comme passager :
-- - EN ATTENTE : Annonce 1 (Olivier), Annonce 4 (Pierre)
-- - ACCEPTÉE : Annonce 2 (Olivier)

-- Pierre (ID=5) comme passager :
-- - EN ATTENTE : Annonce 3 (Marie)
-- - ACCEPTÉE : Annonce 1 (Olivier), Annonce 2 (Olivier)

-- Olivier (ID=1) comme passager :
-- - EN ATTENTE : Annonce 3 (Marie)
-- - ACCEPTÉE : Annonce 4 (Pierre)

-- Marie (ID=4) comme passager :
-- - EN ATTENTE : (aucune)
-- - ACCEPTÉE : Annonce 2 (Olivier)