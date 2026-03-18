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
INSERT INTO annonce (id, id_conducteur, lieu_depart, lieu_arrivee, date_heure_depart, nombre_places_total, nombre_places_restantes, prix_par_place, date_heure_creation, description)
VALUES (1, 1, 'Montréal', 'Québec', '2026-01-10 08:00:00', 4, 0, 25.0, '2026-01-01 10:00:00', 'Trajet direct par l autoroute 20.');

INSERT INTO annonce (id, id_conducteur, lieu_depart, lieu_arrivee, date_heure_depart, nombre_places_total, nombre_places_restantes, prix_par_place, date_heure_creation, description)
VALUES (2, 1, 'Laval', 'Trois-Rivières', '2026-01-15 10:00:00', 3, 0, 28.0, '2026-01-05 10:00:00', 'Arrêt possible à Berthierville.');

INSERT INTO annonce (id, id_conducteur, lieu_depart, lieu_arrivee, date_heure_depart, nombre_places_total, nombre_places_restantes, prix_par_place, date_heure_creation, description)
VALUES (3, 4, 'Québec', 'Montréal', '2026-01-20 09:00:00', 3, 0, 30.0, '2026-01-10 10:00:00', 'Véhicule climatisé.');

-- ========== RÉSERVATIONS ACCEPTÉES ==========
-- Annonce 1 (Olivier conducteur)
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision)
VALUES (1, 1, 2, 'ACCEPTEE', 1, '2026-01-02 10:00:00', '2026-01-02 11:00:00');

INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision)
VALUES (2, 1, 3, 'ACCEPTEE', 1, '2026-01-02 12:00:00', '2026-01-02 13:00:00');

INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision)
VALUES (3, 1, 5, 'ACCEPTEE', 1, '2026-01-02 14:00:00', '2026-01-02 15:00:00');

-- Annonce 2 (Olivier conducteur)
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision)
VALUES (4, 2, 3, 'ACCEPTEE', 1, '2026-01-06 10:00:00', '2026-01-06 11:00:00');

INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision)
VALUES (5, 2, 5, 'ACCEPTEE', 1, '2026-01-06 12:00:00', '2026-01-06 13:00:00');

-- Annonce 3 (Marie conducteur)
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision)
VALUES (6, 3, 1, 'ACCEPTEE', 1, '2026-01-11 10:00:00', '2026-01-11 11:00:00');

INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision)
VALUES (7, 3, 2, 'ACCEPTEE', 1, '2026-01-11 12:00:00', '2026-01-11 13:00:00');

-- ========== TRAJETS ==========
-- Annonce 1 - Ramatoulaye : évaluation des deux côtés déjà faite
INSERT INTO trajet (id, id_reservation_acceptee, statut_trajet, evaluation_note_conducteur, evaluation_commentaire_conducteur, evaluation_note_passager, evaluation_commentaire_passager)
VALUES (1, 1, 'TERMINE', 5, 'Excellent conducteur, très ponctuel.', 5, 'Passagère très agréable.');

-- Annonce 1 - Annie : conducteur évalué, passager PAS encore évalué → Olivier peut évaluer Annie
INSERT INTO trajet (id, id_reservation_acceptee, statut_trajet, evaluation_note_conducteur, evaluation_commentaire_conducteur, evaluation_note_passager, evaluation_commentaire_passager)
VALUES (2, 2, 'TERMINE', 4, 'Bon conducteur.', null, null);

-- Annonce 1 - Pierre : aucune évaluation → les deux peuvent évaluer
INSERT INTO trajet (id, id_reservation_acceptee, statut_trajet, evaluation_note_conducteur, evaluation_commentaire_conducteur, evaluation_note_passager, evaluation_commentaire_passager)
VALUES (3, 3, 'TERMINE', null, null, null, null);

-- Annonce 2 - Annie : passager évalué, conducteur PAS encore évalué → Annie peut évaluer Olivier
INSERT INTO trajet (id, id_reservation_acceptee, statut_trajet, evaluation_note_conducteur, evaluation_commentaire_conducteur, evaluation_note_passager, evaluation_commentaire_passager)
VALUES (4, 4, 'TERMINE', null, null, 4, 'Trajet confortable.');

-- Annonce 2 - Pierre : aucune évaluation → les deux peuvent évaluer
INSERT INTO trajet (id, id_reservation_acceptee, statut_trajet, evaluation_note_conducteur, evaluation_commentaire_conducteur, evaluation_note_passager, evaluation_commentaire_passager)
VALUES (5, 5, 'TERMINE', null, null, null, null);

-- Annonce 3 - Olivier passager chez Marie : aucune évaluation → les deux peuvent évaluer
INSERT INTO trajet (id, id_reservation_acceptee, statut_trajet, evaluation_note_conducteur, evaluation_commentaire_conducteur, evaluation_note_passager, evaluation_commentaire_passager)
VALUES (6, 6, 'TERMINE', null, null, null, null);

-- Annonce 3 - Ramatoulaye passager chez Marie : conducteur évalué, passager PAS encore évalué
INSERT INTO trajet (id, id_reservation_acceptee, statut_trajet, evaluation_note_conducteur, evaluation_commentaire_conducteur, evaluation_note_passager, evaluation_commentaire_passager)
VALUES (7, 7, 'TERMINE', 3, 'Conductrice correcte.', null, null);