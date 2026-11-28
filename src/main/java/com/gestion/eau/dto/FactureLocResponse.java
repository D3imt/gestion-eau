package com.gestion.eau.dto;

import com.gestion.eau.entity.FactureStatut;
import java.math.BigDecimal;
import java.time.LocalDate;

public class FactureLocResponse {
    private Integer idFactureLoc;
    private Integer idReleve;
    private String libelle;
    private BigDecimal montantTotal;
    private FactureStatut statut;
    private LocalDate dateGeneration;

    // Additional enriched details for display
    private Integer idAppartement;
    private String numeroAppartement;
    private String descriptionAppartement;
    private Integer mois;
    private String moisNom;
    private Integer annee;
    private String devise = "EUR";
    private String deviseSymbole = "€";
    private BigDecimal ancienIndex;
    private BigDecimal nouvelIndex;
    private BigDecimal consommation;
    private BigDecimal prixM3;
    private BigDecimal montantFixe;
    private BigDecimal partVariable;

    // Locataire info
    private Integer idLocataire;
    private String nomLocataire;
    private String prenomLocataire;
    private String contactLocataire;

    public FactureLocResponse() {
    }

    public Integer getIdFactureLoc() {
        return idFactureLoc;
    }

    public void setIdFactureLoc(Integer idFactureLoc) {
        this.idFactureLoc = idFactureLoc;
    }

    public Integer getIdReleve() {
        return idReleve;
    }

    public void setIdReleve(Integer idReleve) {
        this.idReleve = idReleve;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public BigDecimal getMontantTotal() {
        return montantTotal;
    }

    public void setMontantTotal(BigDecimal montantTotal) {
        this.montantTotal = montantTotal;
    }

    public FactureStatut getStatut() {
        return statut;
    }

    public void setStatut(FactureStatut statut) {
        this.statut = statut;
    }

    public LocalDate getDateGeneration() {
        return dateGeneration;
    }

    public void setDateGeneration(LocalDate dateGeneration) {
        this.dateGeneration = dateGeneration;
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

    public BigDecimal getPrixM3() {
        return prixM3;
    }

    public void setPrixM3(BigDecimal prixM3) {
        this.prixM3 = prixM3;
    }

    public BigDecimal getMontantFixe() {
        return montantFixe;
    }

    public void setMontantFixe(BigDecimal montantFixe) {
        this.montantFixe = montantFixe;
    }

    public BigDecimal getPartVariable() {
        return partVariable;
    }

    public void setPartVariable(BigDecimal partVariable) {
        this.partVariable = partVariable;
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

    public String getMoisNom() {
        return moisNom;
    }

    public void setMoisNom(String moisNom) {
        this.moisNom = moisNom;
    }

    public String getDevise() {
        return devise;
    }

    public void setDevise(String devise) {
        this.devise = devise;
        this.deviseSymbole = FactureGlobaleResponse.getSymbolePourDevise(devise);
    }

    public String getDeviseSymbole() {
        return deviseSymbole;
    }

    public void setDeviseSymbole(String deviseSymbole) {
        this.deviseSymbole = deviseSymbole;
    }
}
