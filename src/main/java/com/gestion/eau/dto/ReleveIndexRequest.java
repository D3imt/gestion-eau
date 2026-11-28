package com.gestion.eau.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class ReleveIndexRequest {

    @NotNull(message = "L'identifiant de l'appartement est obligatoire")
    private Integer idAppartement;

    @NotNull(message = "L'identifiant de la facture globale est obligatoire")
    private Integer idFacGlobale;

    @NotNull(message = "L'ancien index est obligatoire")
    @DecimalMin(value = "0.00", message = "L'ancien index doit être positif ou nul")
    private BigDecimal ancienIndex;

    @NotNull(message = "Le nouvel index est obligatoire")
    @DecimalMin(value = "0.00", message = "Le nouvel index doit être positif ou nul")
    private BigDecimal nouvelIndex;

    public ReleveIndexRequest() {
    }

    public ReleveIndexRequest(Integer idAppartement, Integer idFacGlobale, BigDecimal ancienIndex, BigDecimal nouvelIndex) {
        this.idAppartement = idAppartement;
        this.idFacGlobale = idFacGlobale;
        this.ancienIndex = ancienIndex;
        this.nouvelIndex = nouvelIndex;
    }

    public Integer getIdAppartement() {
        return idAppartement;
    }

    public void setIdAppartement(Integer idAppartement) {
        this.idAppartement = idAppartement;
    }

    public Integer getIdFacGlobale() {
        return idFacGlobale;
    }

    public void setIdFacGlobale(Integer idFacGlobale) {
        this.idFacGlobale = idFacGlobale;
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
}
