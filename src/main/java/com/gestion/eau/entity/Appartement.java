package com.gestion.eau.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Appartement")
public class Appartement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idAppartement")
    private Integer idAppartement;

    @Column(name = "numero", nullable = false, length = 10)
    private String numero;

    @Column(name = "description", length = 100)
    private String description;

    public Appartement() {
    }

    public Appartement(Integer idAppartement, String numero, String description) {
        this.idAppartement = idAppartement;
        this.numero = numero;
        this.description = description;
    }

    public Integer getIdAppartement() {
        return idAppartement;
    }

    public void setIdAppartement(Integer idAppartement) {
        this.idAppartement = idAppartement;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
