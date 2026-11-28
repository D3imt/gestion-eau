package com.gestion.eau.dto;

import java.math.BigDecimal;

public class ReleveIndexResponse {
    private Integer idReleve;
    private Integer idAppartement;
    private String numeroAppartement;
    private String descriptionAppartement;
    private Integer idFacGlobale;
    private Integer mois;
    private String moisNom;
    private Integer annee;
    private BigDecimal ancienIndex;
    private BigDecimal nouvelIndex;
    private BigDecimal consommation;
    private boolean factureGeneree;
    private Integer idFactureLoc;
    private BigDecimal montantTotal;
    private String devise = "EUR";
    private String deviseSymbole = "€";

    public ReleveIndexResponse() {
    }

    public ReleveIndexResponse(Integer idReleve, Integer idAppartement, String numeroAppartement,
                               String descriptionAppartement, Integer idFacGlobale, Integer mois,
                               Integer annee, BigDecimal ancienIndex, BigDecimal nouvelIndex,
                               BigDecimal consommation, boolean factureGeneree, Integer idFactureLoc,
                               BigDecimal montantTotal) {
        this(idReleve, idAppartement, numeroAppartement, descriptionAppartement, idFacGlobale, mois, null,
                annee, ancienIndex, nouvelIndex, consommation, factureGeneree, idFactureLoc, montantTotal, "EUR", "€");
    }

    public ReleveIndexResponse(Integer idReleve, Integer idAppartement, String numeroAppartement,
                               String descriptionAppartement, Integer idFacGlobale, Integer mois, String moisNom,
                               Integer annee, BigDecimal ancienIndex, BigDecimal nouvelIndex,
                               BigDecimal consommation, boolean factureGeneree, Integer idFactureLoc,
                               BigDecimal montantTotal, String devise, String deviseSymbole) {
        this.idReleve = idReleve;
        this.idAppartement = idAppartement;
        this.numeroAppartement = numeroAppartement;
        this.descriptionAppartement = descriptionAppartement;
        this.idFacGlobale = idFacGlobale;
        this.mois = mois;
        this.moisNom = moisNom;
        this.annee = annee;
        this.ancienIndex = ancienIndex;
        this.nouvelIndex = nouvelIndex;
        this.consommation = consommation;
        this.factureGeneree = factureGeneree;
        this.idFactureLoc = idFactureLoc;
        this.montantTotal = montantTotal;
        this.devise = devise;
        this.deviseSymbole = deviseSymbole;
    }

    public Integer getIdReleve() {
        return idReleve;
    }

    public void setIdReleve(Integer idReleve) {
        this.idReleve = idReleve;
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

    public String getDescriptionAppartement() {
        return descriptionAppartement;
    }

    public void setDescriptionAppartement(String descriptionAppartement) {
        this.descriptionAppartement = descriptionAppartement;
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

    public String getMoisNom() {
        return moisNom;
    }

    public void setMoisNom(String moisNom) {
        this.moisNom = moisNom;
    }

    public Integer getAnnee() {
        return annee;
    }

    public void setAnnee(Integer annee) {
        this.annee = annee;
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

    public boolean isFactureGeneree() {
        return factureGeneree;
    }

    public void setFactureGeneree(boolean factureGeneree) {
        this.factureGeneree = factureGeneree;
    }

    public Integer getIdFactureLoc() {
        return idFactureLoc;
    }

    public void setIdFactureLoc(Integer idFactureLoc) {
        this.idFactureLoc = idFactureLoc;
    }

    public BigDecimal getMontantTotal() {
        return montantTotal;
    }

    public void setMontantTotal(BigDecimal montantTotal) {
        this.montantTotal = montantTotal;
    }

    public String getDevise() {
        return devise;
    }

    public void setDevise(String devise) {
        this.devise = devise;
    }

    public String getDeviseSymbole() {
        return deviseSymbole;
    }

    public void setDeviseSymbole(String deviseSymbole) {
        this.deviseSymbole = deviseSymbole;
    }
}
