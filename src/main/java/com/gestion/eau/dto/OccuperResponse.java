package com.gestion.eau.dto;

import java.time.LocalDate;

public class OccuperResponse {
    private Integer idAppartement;
    private String numeroAppartement;
    private Integer idLocataire;
    private String nomLocataire;
    private String prenomLocataire;
    private String contactLocataire;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private boolean actif;

    public OccuperResponse() {
    }

    public OccuperResponse(Integer idAppartement, String numeroAppartement,
                           Integer idLocataire, String nomLocataire, String prenomLocataire,
                           String contactLocataire, LocalDate dateDebut, LocalDate dateFin,
                           boolean actif) {
        this.idAppartement = idAppartement;
        this.numeroAppartement = numeroAppartement;
        this.idLocataire = idLocataire;
        this.nomLocataire = nomLocataire;
        this.prenomLocataire = prenomLocataire;
        this.contactLocataire = contactLocataire;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.actif = actif;
    }

    public Integer getIdAppartement() {
        return idAppartement;
    }

    public void setIdAppartement(Integer idAppartement) {
        this.idAppartement = idAppartement;
    }

    public String getNumeroAppartement() {
        return numeroAppartement;
    }

    public void setNumeroAppartement(String numeroAppartement) {
        this.numeroAppartement = numeroAppartement;
    }

    public Integer getIdLocataire() {
        return idLocataire;
    }

    public void setIdLocataire(Integer idLocataire) {
        this.idLocataire = idLocataire;
    }

    public String getNomLocataire() {
        return nomLocataire;
    }

    public void setNomLocataire(String nomLocataire) {
        this.nomLocataire = nomLocataire;
    }

    public String getPrenomLocataire() {
        return prenomLocataire;
    }

    public void setPrenomLocataire(String prenomLocataire) {
        this.prenomLocataire = prenomLocataire;
    }

    public String getContactLocataire() {
        return contactLocataire;
    }

    public void setContactLocataire(String contactLocataire) {
        this.contactLocataire = contactLocataire;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}
