package com.gestion.eau.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "Facture_Globale")
public class FactureGlobale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idFac_globale")
    private Integer idFacGlobale;

    @Column(name = "mois", nullable = false)
    private Integer mois;

    @Column(name = "annee", nullable = false)
    private Integer annee;

    @Column(name = "prix_m3", nullable = false, precision = 10, scale = 2)
    private BigDecimal prixM3;

    @Column(name = "montantloc_compteur_tva", nullable = false, precision = 10, scale = 2)
    private BigDecimal montantlocCompteurTva;

    @Column(name = "devise", length = 10)
    private String devise = "EUR";

    public FactureGlobale() {
    }

    public FactureGlobale(Integer idFacGlobale, Integer mois, Integer annee, BigDecimal prixM3, BigDecimal montantlocCompteurTva) {
        this.idFacGlobale = idFacGlobale;
        this.mois = mois;
        this.annee = annee;
        this.prixM3 = prixM3;
        this.montantlocCompteurTva = montantlocCompteurTva;
        this.devise = "EUR";
    }

    public FactureGlobale(Integer idFacGlobale, Integer mois, Integer annee, BigDecimal prixM3, BigDecimal montantlocCompteurTva, String devise) {
        this.idFacGlobale = idFacGlobale;
        this.mois = mois;
        this.annee = annee;
        this.prixM3 = prixM3;
        this.montantlocCompteurTva = montantlocCompteurTva;
        this.devise = (devise != null && !devise.isBlank()) ? devise.toUpperCase() : "EUR";
    }

    public Integer getIdFacGlobale() {
        return idFacGlobale;
    }

    public void setIdFacGlobale(Integer idFacGlobale) {
        this.idFacGlobale = idFacGlobale;
    }

    public Integer getMois() {
        return mois;
    }

    public void setMois(Integer mois) {
        this.mois = mois;
    }

    public Integer getAnnee() {
        return annee;
    }

    public void setAnnee(Integer annee) {
        this.annee = annee;
    }

    public BigDecimal getPrixM3() {
        return prixM3;
    }

    public void setPrixM3(BigDecimal prixM3) {
        this.prixM3 = prixM3;
    }

    public BigDecimal getMontantlocCompteurTva() {
        return montantlocCompteurTva;
    }

    public void setMontantlocCompteurTva(BigDecimal montantlocCompteurTva) {
        this.montantlocCompteurTva = montantlocCompteurTva;
    }

    public String getDevise() {
        return (devise != null && !devise.isBlank()) ? devise : "EUR";
    }

    public void setDevise(String devise) {
        this.devise = (devise != null && !devise.isBlank()) ? devise.toUpperCase() : "EUR";
    }
}
