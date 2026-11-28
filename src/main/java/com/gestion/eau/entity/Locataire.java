package com.gestion.eau.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Locataire")
public class Locataire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idLocataire")
    private Integer idLocataire;

    @Column(name = "nom", nullable = false, length = 50)
    private String nom;

    @Column(name = "prenom", nullable = false, length = 50)
    private String prenom;

    @Column(name = "contact", length = 20)
    private String contact;

    public Locataire() {
    }

    public Locataire(Integer idLocataire, String nom, String prenom, String contact) {
        this.idLocataire = idLocataire;
        this.nom = nom;
        this.prenom = prenom;
        this.contact = contact;
    }

    public Integer getIdLocataire() {
        return idLocataire;
    }

    public void setIdLocataire(Integer idLocataire) {
        this.idLocataire = idLocataire;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }
}
