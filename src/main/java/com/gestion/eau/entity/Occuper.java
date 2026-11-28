package com.gestion.eau.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "Occuper")
public class Occuper {

    @EmbeddedId
    private OccuperId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idAppartement")
    @JoinColumn(name = "idAppartement", nullable = false)
    private Appartement appartement;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idLocataire")
    @JoinColumn(name = "idLocataire", nullable = false)
    private Locataire locataire;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    public Occuper() {
    }

    public Occuper(OccuperId id, Appartement appartement, Locataire locataire, LocalDate dateFin) {
        this.id = id;
        this.appartement = appartement;
        this.locataire = locataire;
        this.dateFin = dateFin;
    }

    public OccuperId getId() {
        return id;
    }

    public void setId(OccuperId id) {
        this.id = id;
    }

    public Appartement getAppartement() {
        return appartement;
    }

    public void setAppartement(Appartement appartement) {
        this.appartement = appartement;
    }

    public Locataire getLocataire() {
        return locataire;
    }

    public void setLocataire(Locataire locataire) {
        this.locataire = locataire;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }
}
