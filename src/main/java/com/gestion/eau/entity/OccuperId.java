package com.gestion.eau.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

@Embeddable
public class OccuperId implements Serializable {

    @Column(name = "idAppartement")
    private Integer idAppartement;

    @Column(name = "idLocataire")
    private Integer idLocataire;

    @Column(name = "date_debut")
    private LocalDate dateDebut;

    public OccuperId() {
    }

    public OccuperId(Integer idAppartement, Integer idLocataire, LocalDate dateDebut) {
        this.idAppartement = idAppartement;
        this.idLocataire = idLocataire;
        this.dateDebut = dateDebut;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OccuperId that = (OccuperId) o;
        return Objects.equals(idAppartement, that.idAppartement) &&
                Objects.equals(idLocataire, that.idLocataire) &&
                Objects.equals(dateDebut, that.dateDebut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idAppartement, idLocataire, dateDebut);
    }
}
