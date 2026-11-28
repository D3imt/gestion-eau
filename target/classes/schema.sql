-- Script SQL officiel de création de la base et des tables pour la gestion d'eau
CREATE DATABASE IF NOT EXISTS gestion_eau;
USE gestion_eau;

CREATE TABLE IF NOT EXISTS Appartement (
    idAppartement INT PRIMARY KEY AUTO_INCREMENT,
    numero VARCHAR(10) NOT NULL,
    description VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS Locataire (
    idLocataire INT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(50) NOT NULL,
    prenom VARCHAR(50) NOT NULL,
    contact VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS Occuper (
    idAppartement INT NOT NULL,
    idLocataire INT NOT NULL,
    date_debut DATE NOT NULL,
    date_fin DATE,
    PRIMARY KEY (idAppartement, idLocataire, date_debut),
    FOREIGN KEY (idAppartement) REFERENCES Appartement(idAppartement),
    FOREIGN KEY (idLocataire) REFERENCES Locataire(idLocataire)
);

CREATE TABLE IF NOT EXISTS Facture_Globale (
    idFac_globale INT PRIMARY KEY AUTO_INCREMENT,
    mois TINYINT NOT NULL,
    annee YEAR NOT NULL,
    prix_m3 DECIMAL(10,2) NOT NULL,
    montantloc_compteur_tva DECIMAL(10,2) NOT NULL,
    devise VARCHAR(10) DEFAULT 'EUR'
);

CREATE TABLE IF NOT EXISTS Releve_Index (
    idReleve INT PRIMARY KEY AUTO_INCREMENT,
    idAppartement INT NOT NULL,
    idFac_globale INT NOT NULL,
    ancien_index DECIMAL(10,2) NOT NULL,
    nouvel_index DECIMAL(10,2) NOT NULL,
    consommation DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (idAppartement) REFERENCES Appartement(idAppartement),
    FOREIGN KEY (idFac_globale) REFERENCES Facture_Globale(idFac_globale)
);

CREATE TABLE IF NOT EXISTS Facture_Loc (
    idFacture_loc INT PRIMARY KEY AUTO_INCREMENT,
    idReleve INT NOT NULL UNIQUE,
    idLocataire INT,
    nom_locataire VARCHAR(100),
    prenom_locataire VARCHAR(100),
    contact_locataire VARCHAR(50),
    libelle VARCHAR(100) NOT NULL,
    montant_total DECIMAL(10,2) NOT NULL,
    statut ENUM('generee', 'archivee') DEFAULT 'generee',
    date_generation DATE NOT NULL,
    FOREIGN KEY (idReleve) REFERENCES Releve_Index(idReleve),
    FOREIGN KEY (idLocataire) REFERENCES Locataire(idLocataire)
);

CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
