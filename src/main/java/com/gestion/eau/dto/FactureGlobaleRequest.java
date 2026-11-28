package com.gestion.eau.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class FactureGlobaleRequest {

    @NotNull(message = "Le mois est obligatoire")
    @Min(value = 1, message = "Le mois doit être compris entre 1 (Janvier) et 12 (Décembre)")
    @Max(value = 12, message = "Le mois doit être compris entre 1 (Janvier) et 12 (Décembre)")
    private Integer mois;

    @NotNull(message = "L'année est obligatoire")
    @Min(value = 2000, message = "L'année doit comporter 4 chiffres et être supérieure ou égale à 2000")
    @Max(value = 2099, message = "L'année doit comporter 4 chiffres et être inférieure ou égale à 2099")
    private Integer annee;

    @NotNull(message = "Le prix du m³ est obligatoire")
    @DecimalMin(value = "0.01", message = "Le prix du m³ doit être strictement positif")
    private BigDecimal prixM3;

    @NotNull(message = "Le montant fixe (location compteur + TVA) est obligatoire")
    @DecimalMin(value = "0.00", message = "Le montant fixe doit être positif ou nul")
    private BigDecimal montantlocCompteurTva;

    @Pattern(regexp = "^(EUR|USD|FCFA)$", message = "La devise doit être 'EUR', 'USD' ou 'FCFA'")
    private String devise = "EUR";

    public FactureGlobaleRequest() {
    }

    public FactureGlobaleRequest(Integer mois, Integer annee, BigDecimal prixM3, BigDecimal montantlocCompteurTva) {
        this(mois, annee, prixM3, montantlocCompteurTva, "EUR");
    }

    public FactureGlobaleRequest(Integer mois, Integer annee, BigDecimal prixM3, BigDecimal montantlocCompteurTva, String devise) {
        this.mois = mois;
        this.annee = annee;
        this.prixM3 = prixM3;
        this.montantlocCompteurTva = montantlocCompteurTva;
        this.devise = (devise != null && !devise.isBlank()) ? devise.toUpperCase() : "EUR";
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
