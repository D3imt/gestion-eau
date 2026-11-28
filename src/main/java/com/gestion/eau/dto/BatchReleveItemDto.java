package com.gestion.eau.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class BatchReleveItemDto {
    @NotNull(message = "L'appartement est requis")
    private Integer idAppartement;

    @NotNull(message = "L'ancien index est requis")
    @DecimalMin(value = "0.00")
    private BigDecimal ancienIndex;

    @NotNull(message = "Le nouvel index est requis")
    @DecimalMin(value = "0.00")
    private BigDecimal nouvelIndex;

    public BatchReleveItemDto() {
    }

    public BatchReleveItemDto(Integer idAppartement, BigDecimal ancienIndex, BigDecimal nouvelIndex) {
        this.idAppartement = idAppartement;
        this.ancienIndex = ancienIndex;
        this.nouvelIndex = nouvelIndex;
    }

    public Integer getIdAppartement() {
        return idAppartement;
    }

    public void setIdAppartement(Integer idAppartement) {
        this.idAppartement = idAppartement;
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
