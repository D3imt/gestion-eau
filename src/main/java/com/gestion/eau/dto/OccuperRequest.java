package com.gestion.eau.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class OccuperRequest {

    @NotNull(message = "L'appartement est obligatoire")
    private Integer idAppartement;

    @NotNull(message = "Le locataire est obligatoire")
    private Integer idLocataire;

    @NotNull(message = "La date de début est obligatoire")
    private LocalDate dateDebut;

    private LocalDate dateFin;

    public OccuperRequest() {
    }

    public OccuperRequest(Integer idAppartement, Integer idLocataire, LocalDate dateDebut, LocalDate dateFin) {
        this.idAppartement = idAppartement;
        this.idLocataire = idLocataire;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
    }

    public Integer getIdAppartement() {
        return idAppartement;
    }

    public void setIdAppartement(Integer idAppartement) {
        this.idAppartement = idAppartement;
    }

    public Integer getIdLocataire() {
        return idLocataire;
    }

    public void setIdLocataire(Integer idLocataire) {
        this.idLocataire = idLocataire;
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
}
