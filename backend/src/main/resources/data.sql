-- Nettoie d'abord tout
DELETE FROM reservation;
DELETE FROM annonce;
DELETE FROM utilisateur;

-- Utilisateurs
INSERT INTO utilisateur (id, nom, prenom, email) VALUES (1, 'Desjardins', 'Olivier', 'olivier@gmail.com');
INSERT INTO utilisateur (id, nom, prenom, email) VALUES (2, 'Mbaye', 'Ramatoulaye', 'Rama@gmail.com');
INSERT INTO utilisateur (id, nom, prenom, email) VALUES (3, 'Nguyen', 'Annie', 'annie.nguyen@hotmail.com');
INSERT INTO utilisateur (id, nom, prenom, email) VALUES (4, 'Tremblay', 'Marie', 'marie.tremblay@outlook.com');
INSERT INTO utilisateur (id, nom, prenom, email) VALUES (5, 'Gagnon', 'Pierre', 'pierre.gagnon@yahoo.com');

-- Annonces d'Olivier
INSERT INTO annonce (id, id_conducteur, lieu_depart, lieu_arrivee, date_heure_depart, nombre_places_total, nombre_places_restantes, prix_par_place, date_heure_creation) 
VALUES (1, 1, 'Montréal', 'Québec', '2026-03-01 08:00:00', 4, 2, 25.0, '2026-02-18 22:00:00');

INSERT INTO annonce (id, id_conducteur, lieu_depart, lieu_arrivee, date_heure_depart, nombre_places_total, nombre_places_restantes, prix_par_place, date_heure_creation) 
VALUES (2, 1, 'Laval', 'Trois-Rivières', '2026-03-02 10:00:00', 3, 1, 28.0, '2026-02-18 23:00:00');

-- Annonce de Marie
INSERT INTO annonce (id, id_conducteur, lieu_depart, lieu_arrivee, date_heure_depart, nombre_places_total, nombre_places_restantes, prix_par_place, date_heure_creation) 
VALUES (3, 4, 'Québec', 'Montréal', '2026-03-03 09:00:00', 3, 3, 30.0, '2026-02-19 10:00:00');

-- RÉSERVATIONS POUR CONDUCTEUR OLIVIER (ID=1)
-- EN ATTENTE (2)
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation) 
VALUES (1, 1, 2, 'EN ATTENTE', 1, '2026-02-18 23:00:00');

INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation) 
VALUES (2, 2, 3, 'EN ATTENTE', 1, '2026-02-18 23:30:00');

-- ACCEPTÉES (2)
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision) 
VALUES (3, 1, 5, 'ACCEPTEE', 2, '2026-02-19 08:00:00', '2026-02-19 09:00:00');

INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision) 
VALUES (4, 2, 4, 'ACCEPTEE', 2, '2026-02-19 10:00:00', '2026-02-19 11:00:00');

-- RÉSERVATIONS FAITES PAR RAMATOULAYE (Passager ID=2)
-- EN ATTENTE (1)
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation) 
VALUES (5, 3, 2, 'EN ATTENTE', 1, '2026-02-20 12:00:00');

-- ACCEPTÉE (1) ← ATTENTION : Statut ACCEPTEE
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision) 
VALUES (6, 1, 2, 'ACCEPTEE', 1, '2026-02-20 14:00:00', '2026-02-20 15:00:00');