-- Données d'exemple pour tests manuels
-- Mot de passe de l'administrateur par défaut : admin123 (hashé en BCrypt)
-- $2a$10$wZJ4eZ1e1LhF.66bHhHhOOBbY5o72u.mJ4FqJ3mYF80v0uQ1dO.g2

INSERT IGNORE INTO Appartement (idAppartement, numero, description) VALUES
(1, 'A101', 'T2 - 1er étage côté cour'),
(2, 'A102', 'Studio - 1er étage côté rue'),
(3, 'B201', 'T3 - 2ème étage avec balcon');

INSERT IGNORE INTO Locataire (idLocataire, nom, prenom, contact) VALUES
(1, 'Dupont', 'Jean', '0601020304'),
(2, 'Martin', 'Sophie', '0611223344'),
(3, 'Bernard', 'Thomas', '0655667788');

INSERT IGNORE INTO Occuper (idAppartement, idLocataire, date_debut, date_fin) VALUES
(1, 1, '2025-01-01', NULL),
(2, 2, '2025-02-01', NULL),
(3, 3, '2025-03-01', NULL);
