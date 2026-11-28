package com.gestion.eau.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LocataireDto {
    private Integer idLocataire;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 50, message = "Le nom ne peut excéder 50 caractères")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(max = 50, message = "Le prénom ne peut excéder 50 caractères")
    private String prenom;

    @Size(max = 20, message = "Le contact ne peut excéder 20 caractères")
    private String contact;

    public LocataireDto() {
    }

    public LocataireDto(Integer idLocataire, String nom, String prenom, String contact) {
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
