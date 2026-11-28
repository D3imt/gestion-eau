package com.gestion.eau.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "Releve_Index")
public class ReleveIndex {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idReleve")
    private Integer idReleve;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idAppartement", nullable = false)
    private Appartement appartement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idFac_globale", nullable = false)
    private FactureGlobale factureGlobale;

    @Column(name = "ancien_index", nullable = false, precision = 10, scale = 2)
    private BigDecimal ancienIndex;

    @Column(name = "nouvel_index", nullable = false, precision = 10, scale = 2)
    private BigDecimal nouvelIndex;

    @Column(name = "consommation", nullable = false, precision = 10, scale = 2)
    private BigDecimal consommation;

    public ReleveIndex() {
    }

    public ReleveIndex(Integer idReleve, Appartement appartement, FactureGlobale factureGlobale,
                       BigDecimal ancienIndex, BigDecimal nouvelIndex, BigDecimal consommation) {
        this.idReleve = idReleve;
        this.appartement = appartement;
        this.factureGlobale = factureGlobale;
        this.ancienIndex = ancienIndex;
        this.nouvelIndex = nouvelIndex;
        this.consommation = consommation;
    }

    public Integer getIdReleve() {
        return idReleve;
    }

    public void setIdReleve(Integer idReleve) {
        this.idReleve = idReleve;
    }

    public Appartement getAppartement() {
        return appartement;
    }

    public void setAppartement(Appartement appartement) {
        this.appartement = appartement;
    }

    public FactureGlobale getFactureGlobale() {
        return factureGlobale;
    }

    public void setFactureGlobale(FactureGlobale factureGlobale) {
        this.factureGlobale = factureGlobale;
    }

    public BigDecimal getAncienIndex() {
        return ancienIndex;
    }

    public void setAncienIndex(BigDecimal ancienIndex) {
        this.ancienIndex = ancienIndex;
    }

    public BigDecimal getNouvelIndex() {
        return nouvelIndex;
    }

    public void setNouvelIndex(BigDecimal nouvelIndex) {
        this.nouvelIndex = nouvelIndex;
    }

    public BigDecimal getConsommation() {
        return consommation;
    }

    public void setConsommation(BigDecimal consommation) {
        this.consommation = consommation;
    }
}
