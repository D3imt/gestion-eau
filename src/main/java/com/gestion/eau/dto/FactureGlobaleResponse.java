package com.gestion.eau.dto;

import java.math.BigDecimal;

public class FactureGlobaleResponse {
    private Integer idFacGlobale;
    private Integer mois;
    private String moisNom;
    private Integer annee;
    private BigDecimal prixM3;
    private BigDecimal montantlocCompteurTva;
    private String devise = "EUR";
    private String deviseSymbole = "€";
    private long nombreReleves;
    private long nombreFacturesGenerees;

    public FactureGlobaleResponse() {
    }

    public FactureGlobaleResponse(Integer idFacGlobale, Integer mois, Integer annee,
                                  BigDecimal prixM3, BigDecimal montantlocCompteurTva,
                                  long nombreReleves, long nombreFacturesGenerees) {
        this(idFacGlobale, mois, null, annee, prixM3, montantlocCompteurTva, "EUR", nombreReleves, nombreFacturesGenerees);
    }

    public FactureGlobaleResponse(Integer idFacGlobale, Integer mois, String moisNom, Integer annee,
                                  BigDecimal prixM3, BigDecimal montantlocCompteurTva, String devise,
                                  long nombreReleves, long nombreFacturesGenerees) {
        this.idFacGlobale = idFacGlobale;
        this.mois = mois;
        this.moisNom = moisNom;
        this.annee = annee;
        this.prixM3 = prixM3;
        this.montantlocCompteurTva = montantlocCompteurTva;
        this.devise = (devise != null && !devise.isBlank()) ? devise.toUpperCase() : "EUR";
        this.deviseSymbole = getSymbolePourDevise(this.devise);
        this.nombreReleves = nombreReleves;
        this.nombreFacturesGenerees = nombreFacturesGenerees;
    }

    public static String getSymbolePourDevise(String codeDevise) {
        if (codeDevise == null) return "€";
        return switch (codeDevise.toUpperCase()) {
            case "USD" -> "$";
            case "FCFA" -> "FCFA";
            default -> "€";
        };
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
        return devise;
    }

    public void setDevise(String devise) {
        this.devise = devise;
        this.deviseSymbole = getSymbolePourDevise(devise);
    }

    public String getDeviseSymbole() {
        return deviseSymbole;
    }

    public void setDeviseSymbole(String deviseSymbole) {
        this.deviseSymbole = deviseSymbole;
    }

    public long getNombreReleves() {
        return nombreReleves;
    }

    public void setNombreReleves(long nombreReleves) {
        this.nombreReleves = nombreReleves;
    }

    public long getNombreFacturesGenerees() {
        return nombreFacturesGenerees;
    }

    public void setNombreFacturesGenerees(long nombreFacturesGenerees) {
        this.nombreFacturesGenerees = nombreFacturesGenerees;
    }
}
