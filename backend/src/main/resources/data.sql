DELETE FROM trajet;
DELETE FROM reservation;
DELETE FROM annonce;
DELETE FROM utilisateur;

-- ========== UTILISATEURS ==========
-- Mot de passe mis à jour par DataLoader en profil non-test (mot de passe réel : "test123")
INSERT INTO utilisateur (id, nom, prenom, email, mot_de_passe, nom_utilisateur) VALUES (1, 'Desjardins', 'Olivier', 'olivier@gmail.com', 'placeholder', 'olivier');
INSERT INTO utilisateur (id, nom, prenom, email, mot_de_passe, nom_utilisateur) VALUES (2, 'Mbaye', 'Ramatoulaye', 'rama@gmail.com', 'placeholder', 'rama');
INSERT INTO utilisateur (id, nom, prenom, email, mot_de_passe, nom_utilisateur) VALUES (3, 'Nguyen', 'Annie', 'annie.nguyen@hotmail.com', 'placeholder', 'annie');
INSERT INTO utilisateur (id, nom, prenom, email, mot_de_passe, nom_utilisateur) VALUES (4, 'Tremblay', 'Marie', 'marie.tremblay@outlook.com', 'placeholder', 'marie');
INSERT INTO utilisateur (id, nom, prenom, email, mot_de_passe, nom_utilisateur) VALUES (5, 'Gagnon', 'Pierre', 'pierre.gagnon@yahoo.com', 'placeholder', 'pierre');

-- ========== ANNONCES ==========
INSERT INTO annonce (id, id_conducteur, lieu_depart, lieu_arrivee, date_heure_depart, nombre_places_total, nombre_places_restantes, prix_par_place, date_heure_creation, description)
VALUES (1, 1, 'Montréal', 'Québec', '2026-01-10 08:00:00', 4, 0, 25.0, '2026-01-01 10:00:00', 'Trajet direct par l autoroute 20.');

INSERT INTO annonce (id, id_conducteur, lieu_depart, lieu_arrivee, date_heure_depart, nombre_places_total, nombre_places_restantes, prix_par_place, date_heure_creation, description)
VALUES (2, 1, 'Laval', 'Trois-Rivières', '2026-04-15 10:00:00', 3, 0, 28.0, '2026-01-05 10:00:00', 'Arrêt possible à Berthierville.');

INSERT INTO annonce (id, id_conducteur, lieu_depart, lieu_arrivee, date_heure_depart, nombre_places_total, nombre_places_restantes, prix_par_place, date_heure_creation, description)
VALUES (3, 4, 'Québec', 'Montréal', '2026-04-20 09:00:00', 3, 0, 30.0, '2026-01-10 10:00:00', 'Véhicule climatisé.');

-- ========== RÉSERVATIONS ACCEPTÉES ==========
-- Annonce 1 (Olivier conducteur)
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision)
VALUES (1, 1, 2, 'ACCEPTEE', 1, '2026-05-02 10:00:00', '2026-01-02 11:00:00');

INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision)
VALUES (2, 1, 3, 'ACCEPTEE', 1, '2026-05-02 12:00:00', '2026-01-02 13:00:00');

INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision)
VALUES (3, 1, 5, 'ACCEPTEE', 1, '2026-05-02 14:00:00', '2026-01-02 15:00:00');

-- Annonce 2 (Olivier conducteur)
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision)
VALUES (4, 2, 3, 'ACCEPTEE', 1, '2026-06-06 10:00:00', '2026-05-06 11:00:00');

INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision)
VALUES (5, 2, 5, 'ACCEPTEE', 1, '2026-05-06 12:00:00', '2026-05-06 13:00:00');

-- Annonce 3 (Marie conducteur)
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision)
VALUES (6, 3, 1, 'ACCEPTEE', 1, '2026-07-11 10:00:00', '2026-05-11 11:00:00');

INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision)
VALUES (7, 3, 2, 'ACCEPTEE', 1, '2026-08-11 12:00:00', '2026-05-11 13:00:00');

-- ========== ANNONCES FUTURES (pour Mes annonces / Recherche / Mes réservations) ==========

-- Annonce 4 : Olivier conducteur, Montréal → Québec, 5 avril (1 place restante sur 4)
INSERT INTO annonce (id, id_conducteur, lieu_depart, lieu_arrivee, date_heure_depart, nombre_places_total, nombre_places_restantes, prix_par_place, date_heure_creation, description)
VALUES (4, 1, 'Montréal', 'Québec', '2026-05-05 08:00:00', 4, 1, 25.0, '2026-03-20 10:00:00', 'Trajet direct autoroute 20. Départ ponctuel.');

-- Annonce 5 : Olivier conducteur, Montréal → Sherbrooke, 12 avril (2 places restantes sur 3)
INSERT INTO annonce (id, id_conducteur, lieu_depart, lieu_arrivee, date_heure_depart, nombre_places_total, nombre_places_restantes, prix_par_place, date_heure_creation, description)
VALUES (5, 1, 'Montréal', 'Sherbrooke', '2026-05-12 09:30:00', 3, 2, 20.0, '2026-03-21 08:00:00', 'Arrêt possible à Magog sur demande.');

-- Annonce 6 : Marie conductrice, Québec → Montréal, 8 avril (2 places restantes sur 4)
INSERT INTO annonce (id, id_conducteur, lieu_depart, lieu_arrivee, date_heure_depart, nombre_places_total, nombre_places_restantes, prix_par_place, date_heure_creation, description)
VALUES (6, 4, 'Québec', 'Montréal', '2026-05-08 07:30:00', 4, 2, 28.0, '2026-03-22 09:00:00', 'Véhicule climatisé. Musique douce.');

-- Annonce 7 : Pierre conducteur, Laval → Ottawa, 20 avril (3 places disponibles)
INSERT INTO annonce (id, id_conducteur, lieu_depart, lieu_arrivee, date_heure_depart, nombre_places_total, nombre_places_restantes, prix_par_place, date_heure_creation, description)
VALUES (7, 5, 'Laval', 'Ottawa', '2026-05-20 06:00:00', 3, 3, 35.0, '2026-03-22 14:00:00', 'Départ très tôt. Bagages limités.');



-- ========== RÉSERVATIONS FUTURES ==========
-- Annonce 4 (Olivier conducteur) — Annie, Pierre et Marie acceptées, Ramatoulaye en attente
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision)
VALUES (8, 4, 3, 'ACCEPTEE', 1, '2026-03-21 10:00:00', '2026-03-21 11:00:00');

INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision)
VALUES (9, 4, 5, 'ACCEPTEE', 1, '2026-03-21 12:00:00', '2026-03-21 13:00:00');

INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision)
VALUES (10, 4, 4, 'ACCEPTEE', 1, '2026-03-21 14:00:00', '2026-03-21 15:00:00');

INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision)
VALUES (11, 4, 2, 'EN_ATTENTE', 1, '2026-03-22 08:00:00', null);

-- Annonce 5 (Olivier conducteur) — Ramatoulaye acceptée
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision)
VALUES (12, 5, 2, 'ACCEPTEE', 1, '2026-03-22 09:00:00', '2026-03-22 10:00:00');

-- Annonce 6 (Marie conductrice) — Olivier et Annie acceptés, Pierre en attente
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision)
VALUES (13, 6, 1, 'ACCEPTEE', 1, '2026-03-22 10:00:00', '2026-03-22 11:00:00');

INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision)
VALUES (14, 6, 3, 'ACCEPTEE', 1, '2026-03-22 11:00:00', '2026-03-22 12:00:00');

INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision)
VALUES (15, 6, 5, 'EN_ATTENTE', 1, '2026-03-22 13:00:00', null);

-- Annonce 7 (Pierre conducteur) — Ramatoulaye en attente
INSERT INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation, date_heure_decision)
VALUES (16, 7, 2, 'EN_ATTENTE', 1, '2026-03-22 15:00:00', null);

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