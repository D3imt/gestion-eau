# 💧 Application de Gestion et Facturation d'Eau (Appartements Locatifs)

Application complète de gestion et de facturation d'eau pour des appartements locatifs construite avec **Spring Boot 3.x**, **MySQL**, **Spring Security 6 (JWT)**, et génération de factures PDF avec **iText 7**.

---

## 📋 Table des Matières
1. [Contexte et Logique Métier](#-1-contexte-et-logique-métier)
2. [Stack Technique](#-2-stack-technique)
3. [Schéma de la Base de Données MySQL](#-3-schéma-de-la-base-de-données-mysql)
4. [Architecture du Projet](#-4-architecture-du-projet)
5. [Installation et Démarrage](#-5-installation-et-démarrage)
6. [Authentification et Sécurité (JWT)](#-6-authentification-et-sécurité-jwt)
7. [Endpoints de l'API REST](#-7-endpoints-de-lapi-rest)
8. [Interface Web & Documentation Swagger](#-8-interface-web--documentation-swagger)
9. [Tests Automatisés](#-9-tests-automatisés)

---

## 🎯 1. Contexte et Logique Métier

Un propriétaire gère un ensemble d'appartements locatifs. Chaque mois, une facture globale d'eau arrive.

L'application assure les 5 étapes du cycle de facturation :
1. **Enregistrement de la facture globale mensuelle** :
   - Mois (`mois` : 1 à 12) et Année (`annee`)
   - Prix unitaire du m³ (`prix_m3`)
   - Montant fixe d'abonnement / redevance (`montantloc_compteur_tva` : location de compteur + TVA)
2. **Saisie des index de compteur par appartement** :
   - Ancien index (`ancien_index`) et Nouvel index (`nouvel_index`)
   - Validation stricte : `nouvel_index >= ancien_index`
   - Pré-remplissage automatique possible depuis le relevé précédent.
3. **Calcul automatique de la consommation** :
   $$\text{Consommation } (m^3) = \text{nouvel\_index} - \text{ancien\_index}$$
4. **Calcul automatique de la facture individuelle de chaque locataire** :
   $$\text{Montant Total } (€) = (\text{Consommation} \times \text{Prix du } m^3) + \text{Montant Fixe (TVA + location compteur)}$$
   - Génération automatique du libellé : `"Facture d'eau MM/YYYY - Appartement [numero]"`
   - Date de génération automatique (`LocalDate.now()`)
   - Statut initial : `'generee'` (modifiable en `'archivee'`)
5. **Génération et téléchargement PDF (iText 7)** :
   - Mise en page soignée au format A4
   - Libellé, en-tête de gestion locative, numéro de facture unique
   - Destinataire (Nom, prénom, contact du locataire actif pour cet appartement)
   - Caractéristiques de l'appartement (numéro, description)
   - Tableau des index (ancien index, nouvel index, consommation en m³)
   - Décompte financier détaillé (part variable, redevance fixe, montant total TTC)
   - Statut et mentions de paiement

---

## 🛠 2. Stack Technique

- **Langage :** Java 17 / 21
- **Framework Backend :** Spring Boot 3.3.4
- **ORM & Persistance :** Spring Data JPA / Hibernate 6
- **Base de données :** MySQL (nom : `gestion_eau`)
- **Sécurité :** Spring Security 6 + JSON Web Token (`jjwt` 0.12.6) + `BCryptPasswordEncoder`
- **Moteur PDF :** iText 7 (v7.2.5 : `kernel`, `io`, `layout`)
- **Documentation API :** Springdoc OpenAPI / Swagger UI (v2.6.0)
- **Interface Utilisateur :** Interface moderne intégrée (Bootstrap 5, Icons, responsive SPA)
- **Outil de Build :** Maven 3.9+ & Maven Wrapper (`./mvnw`)

---

## 🗄 3. Schéma de Base de Données MySQL

Le schéma fourni est **strictement respecté**, avec correspondance exacte des types et clés étrangères :

```sql
CREATE DATABASE IF NOT EXISTS gestion_eau;
USE gestion_eau;

CREATE TABLE Appartement (
    idAppartement INT PRIMARY KEY AUTO_INCREMENT,
    numero VARCHAR(10) NOT NULL,
    description VARCHAR(100)
);

CREATE TABLE Locataire (
    idLocataire INT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(50) NOT NULL,
    prenom VARCHAR(50) NOT NULL,
    contact VARCHAR(20)
);

CREATE TABLE Occuper (
    idAppartement INT NOT NULL,
    idLocataire INT NOT NULL,
    date_debut DATE NOT NULL,
    date_fin DATE,
    PRIMARY KEY (idAppartement, idLocataire, date_debut),
    FOREIGN KEY (idAppartement) REFERENCES Appartement(idAppartement),
    FOREIGN KEY (idLocataire) REFERENCES Locataire(idLocataire)
);

CREATE TABLE Facture_Globale (
    idFac_globale INT PRIMARY KEY AUTO_INCREMENT,
    mois TINYINT NOT NULL,
    annee YEAR NOT NULL,
    prix_m3 DECIMAL(10,2) NOT NULL,
    montantloc_compteur_tva DECIMAL(10,2) NOT NULL
);

CREATE TABLE Releve_Index (
    idReleve INT PRIMARY KEY AUTO_INCREMENT,
    idAppartement INT NOT NULL,
    idFac_globale INT NOT NULL,
    ancien_index DECIMAL(10,2) NOT NULL,
    nouvel_index DECIMAL(10,2) NOT NULL,
    consommation DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (idAppartement) REFERENCES Appartement(idAppartement),
    FOREIGN KEY (idFac_globale) REFERENCES Facture_Globale(idFac_globale)
);

CREATE TABLE Facture_Loc (
    idFacture_loc INT PRIMARY KEY AUTO_INCREMENT,
    idReleve INT NOT NULL UNIQUE,
    libelle VARCHAR(100) NOT NULL,
    montant_total DECIMAL(10,2) NOT NULL,
    statut ENUM('generee', 'archivee') DEFAULT 'generee',
    date_generation DATE NOT NULL,
    FOREIGN KEY (idReleve) REFERENCES Releve_Index(idReleve)
);

CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);
```

---

## 📁 4. Architecture du Projet

```text
gestion-eau/
├── pom.xml
├── mvnw / mvnw.cmd
├── src/
│   ├── main/
│   │   ├── java/com/gestion/eau/
│   │   │   ├── GestionEauApplication.java
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java         # Configuration Spring Security 6 & CORS
│   │   │   │   ├── OpenApiConfig.java          # Configuration Swagger OpenAPI 3
│   │   │   │   └── DataInitializer.java        # Initialisation admin & données de démo
│   │   │   ├── entity/
│   │   │   │   ├── Appartement.java
│   │   │   │   ├── Locataire.java
│   │   │   │   ├── Occuper.java / OccuperId.java
│   │   │   │   ├── FactureGlobale.java
│   │   │   │   ├── ReleveIndex.java
│   │   │   │   ├── FactureLoc.java / FactureStatut.java
│   │   │   │   └── User.java
│   │   │   ├── repository/
│   │   │   │   ├── AppartementRepository.java
│   │   │   │   ├── LocataireRepository.java
│   │   │   │   ├── OccuperRepository.java
│   │   │   │   ├── FactureGlobaleRepository.java
│   │   │   │   ├── ReleveIndexRepository.java
│   │   │   │   ├── FactureLocRepository.java
│   │   │   │   └── UserRepository.java
│   │   │   ├── dto/                            # Objets de transfert & validations
│   │   │   ├── service/
│   │   │   │   ├── FactureService.java         # Calculs métier d'eau & consommations
│   │   │   │   ├── PdfGeneratorService.java    # Moteur de génération PDF iText 7
│   │   │   │   ├── AppartementService.java
│   │   │   │   ├── LocataireService.java
│   │   │   │   ├── OccuperService.java
│   │   │   │   └── AuthService.java
│   │   │   ├── controller/                     # Contrôleurs REST
│   │   │   ├── security/                       # Filtre JWT, UserDetails & TokenProvider
│   │   │   └── exception/                      # Gestion globale des erreurs HTTP (400, 404, 500)
│   │   └── resources/
│   │       ├── application.properties          # Configuration MySQL & JWT
│   │       ├── schema.sql                      # DDL MySQL officiel
│   │       ├── data.sql                        # Données d'exemple
│   │       └── static/
│   │           └── index.html                  # Interface Web SPA complète
│   └── test/
│       ├── java/com/gestion/eau/
│       │   ├── FactureCalculTest.java          # Tests unitaires des calculs de factures
│       │   ├── PdfGeneratorTest.java           # Tests de génération du document PDF
│       │   └── FactureIntegrationTest.java     # Tests d'intégration de bout en bout
│       └── resources/
│           └── application-test.properties     # Profil de test sur base H2 mémoire
```

---

## 🚀 5. Installation et Démarrage

### Prérequis
- Java 17 ou supérieur (`java -version`)
- MySQL Server (créer la base `gestion_eau` ou laisser Spring Boot la créer automatiquement)

### Option A : Avec MySQL (Recommandé en production)
Si vous utilisez MySQL sur Ubuntu, le compte `root` utilise souvent `auth_socket` par défaut. Pour autoriser l'accès avec mot de passe :

```bash
# 1. Ouvrir le terminal MySQL
sudo mysql
```

```sql
-- 2. Créer la base et configurer l'utilisateur
CREATE DATABASE IF NOT EXISTS gestion_eau;
ALTER USER 'root'@'localhost' IDENTIFIED BY 'root';
FLUSH PRIVILEGES;
EXIT;
```

Puis lancez l'application :
```bash
./mvnw spring-boot:run
```

*(Si vous utilisez un autre utilisateur ou mot de passe : `DB_USERNAME=votre_user DB_PASSWORD=votre_pass ./mvnw spring-boot:run`)*

---

### Option B : Démarrage Immédiat (Profil Dev Autonome)
Si votre serveur MySQL n'est pas encore configuré, vous pouvez tester l'application immédiatement grâce au profil autonome persistant :

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```
L'application démarre immédiatement sur `http://localhost:8080/` avec persistance locale dans `./data/gestion_eau.db` !

Au démarrage, l'application crée automatiquement le compte propriétaire par défaut s'il n'existe pas encore :
- **Identifiant :** `admin`
- **Mot de passe :** `admin123`

---

## 🔐 6. Authentification et Sécurité (JWT)

L'API est protégée par Spring Security 6 avec jeton **Bearer JWT** :

1. **Connexion :** `POST /api/auth/login`
   ```json
   {
     "nom": "admin",
     "password": "admin123"
   }
   ```
   **Réponse :**
   ```json
   {
     "token": "eyJhbGciOiJIUzI1NiJ9...",
     "tokenType": "Bearer",
     "nom": "admin"
   }
   ```
2. **Utilisation :**
   Ajoutez le header HTTP suivant à chaque requête protégée :
   ```http
   Authorization: Bearer <votre_token_jwt>
   ```

---

## 📡 7. Endpoints de l'API REST

| Méthode | URL | Description |
| :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Connexion du propriétaire (obtention du token JWT) |
| `POST` | `/api/auth/register` | Création d'un nouvel utilisateur propriétaire |
| `GET` | `/api/auth/me` | Informations sur l'utilisateur connecté |
| **Appartements** | | |
| `GET` | `/api/appartements` | Lister tous les appartements |
| `POST` | `/api/appartements` | Créer un appartement (`numero`, `description`) |
| `GET` | `/api/appartements/{id}` | Consulter un appartement |
| `PUT` | `/api/appartements/{id}` | Modifier un appartement |
| `DELETE`| `/api/appartements/{id}` | Supprimer un appartement |
| `GET` | `/api/appartements/{id}/dernier-index` | Obtenir le dernier index relevé |
| **Locataires & Occupations** | | |
| `GET` | `/api/locataires` | Lister tous les locataires |
| `POST` | `/api/locataires` | Créer un locataire (`nom`, `prenom`, `contact`) |
| `POST` | `/api/occupations` | Assigner un locataire à un appartement |
| `POST` | `/api/occupations/liberer` | Clôturer une occupation |
| **Factures Globales** | | |
| `GET` | `/api/factures-globales` | Lister les factures globales mensuelles |
| `POST` | `/api/factures-globales` | Enregistrer une facture globale (`mois`, `annee`, `prixM3`, `montantlocCompteurTva`) |
| `PUT` | `/api/factures-globales/{id}` | Mettre à jour une facture globale (recalcule automatiquement les factures locataires) |
| `DELETE`| `/api/factures-globales/{id}` | Supprimer une facture globale |
| **Relevés d'Index** | | |
| `POST` | `/api/releves` | Saisir les index d'un appartement (`ancienIndex`, `nouvelIndex`) et calculer consommation + facture |
| `POST` | `/api/releves/batch` | Saisie groupée des index pour plusieurs appartements |
| `GET` | `/api/releves/facture-globale/{idFacGlobale}` | Lister les relevés d'une période |
| **Factures Individuelles Locataires & PDF** | | |
| `GET` | `/api/factures-locataires` | Lister toutes les factures individuelles avec montants détaillés |
| `GET` | `/api/factures-locataires/{id}` | Détails complets d'une facture individuelle |
| `POST` | `/api/factures-locataires/generer/{idReleve}` | Calculer/recalculer la facture d'un relevé |
| `POST` | `/api/factures-locataires/generer-globale/{idFacGlobale}` | Calculer en bloc toutes les factures d'une facture globale |
| `PATCH`| `/api/factures-locataires/{id}/statut` | Modifier le statut (`generee` ou `archivee`) |
| `GET` | `/api/factures-locataires/{id}/pdf` | **Générer et télécharger la facture PDF iText 7** |

---

## 💻 8. Interface Web & Documentation Swagger

### 1. Interface Web Clé en Main
Une fois l'application lancée, ouvrez votre navigateur à l'adresse :
👉 **`http://localhost:8080/`**

L'interface permet de :
- Se connecter avec le compte propriétaire (`admin` / `admin123`).
- Gérer les appartements et locataires.
- Enregistrer la facture globale du mois en cours.
- Saisir les index des compteurs avec pré-remplissage et aperçu instantané du calcul de consommation.
- Consulter le tableau de bord avec décomposition des montants (part variable + part fixe).
- **Télécharger en 1 clic les factures PDF générées par iText 7**.

### 2. Documentation Interactive Swagger UI
Pour explorer et tester l'ensemble des endpoints directement :
👉 **`http://localhost:8080/swagger-ui.html`**

---

## 🧪 9. Tests Automatisés

Le projet inclut une suite de tests unitaires et d'intégration exécutables via base H2 en mémoire :

```bash
./mvnw test
```

- `FactureCalculTest` : Vérification rigoureuse des calculs de consommation ($nouvel - ancien$) et de facture ($(conso \times prix) + fixe$), ainsi que des validations métiers.
- `PdfGeneratorTest` : Vérification de la création du binaire PDF iText 7 avec en-têtes valides (`%PDF-`).
- `FactureIntegrationTest` : Test d'intégration complet du flux : authentification JWT $\rightarrow$ création globale $\rightarrow$ relevé d'index $\rightarrow$ calcul de facture $\rightarrow$ téléchargement du PDF.
