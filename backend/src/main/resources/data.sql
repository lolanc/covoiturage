-- Utilisateur
CREATE TABLE IF NOT EXISTS utilisateur (
    id INTEGER PRIMARY KEY,
    nom TEXT NOT NULL,
    prenom TEXT NOT NULL,
    email TEXT NOT NULL
);

-- Annonce
CREATE TABLE IF NOT EXISTS annonce (
    id INTEGER PRIMARY KEY,
    id_conducteur INTEGER NOT NULL,
    lieu_depart TEXT NOT NULL,
    lieu_arrivee TEXT NOT NULL,
    date_heure_depart TEXT NOT NULL,
    nombre_places_total INTEGER NOT NULL,
    nombre_places_restantes INTEGER NOT NULL,
    prix_par_place REAL NOT NULL,
    date_heure_creation TEXT NOT NULL,
    FOREIGN KEY (id_conducteur) REFERENCES utilisateur(id)
);

-- Reservation
CREATE TABLE IF NOT EXISTS reservation (
    id_reservation INTEGER PRIMARY KEY,
    id_annonce INTEGER NOT NULL,
    id_passager INTEGER NOT NULL,
    statut TEXT NOT NULL,
    nombre_places INTEGER NOT NULL,
    date_heure_reservation TEXT NOT NULL,
    FOREIGN KEY (id_annonce) REFERENCES annonce(id),
    FOREIGN KEY (id_passager) REFERENCES utilisateur(id)
);
INSERT OR IGNORE INTO utilisateur (id, nom, prenom, email) VALUES (1, 'Desjardins', 'Olivier', 'olivier@gmail.com');
INSERT OR IGNORE INTO utilisateur (id, nom, prenom, email) VALUES (2, 'Mbaye', 'Ramatoulaye', 'Rama@gmail.com');
INSERT OR IGNORE INTO utilisateur (id, nom, prenom, email) VALUES (3, 'Nguyen', 'Annie', 'annie.nguyen@hotmail.com');

INSERT OR IGNORE INTO annonce (id, id_conducteur, lieu_depart, lieu_arrivee, date_heure_depart, nombre_places_total, nombre_places_restantes, prix_par_place, date_heure_creation) 
VALUES (1, 1, 'Montréal', 'Québec', '2026-03-01 08:00:00', 4, 3, 25.0, '2026-02-18 22:00:00');
INSERT OR IGNORE INTO annonce (id, id_conducteur, lieu_depart, lieu_arrivee, date_heure_depart, nombre_places_total, nombre_places_restantes, prix_par_place, date_heure_creation) 
VALUES (2, 2, 'Laval', 'Trois-Rivières', '2026-03-02 10:00:00', 3, 2, 25.0, '2026-02-18 23:00:00');

INSERT OR IGNORE INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation)
VALUES (1, 1, 2, 'EN ATTENTE', 1, '2026-02-18 23:00:00');
INSERT OR IGNORE INTO reservation (id_reservation, id_annonce, id_passager, statut, nombre_places, date_heure_reservation)
VALUES (2, 2, 3, 'EN ATTENTE', 1, '2026-02-18 23:30:00');
