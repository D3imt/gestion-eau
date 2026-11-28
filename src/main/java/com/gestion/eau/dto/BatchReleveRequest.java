package com.gestion.eau.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public class BatchReleveRequest {

    @NotNull(message = "L'identifiant de la facture globale est obligatoire")
    private Integer idFacGlobale;

    @NotEmpty(message = "La liste des relevés ne peut être vide")
    @Valid
    private List<BatchReleveItemDto> releves;

    public BatchReleveRequest() {
    }

    public BatchReleveRequest(Integer idFacGlobale, List<BatchReleveItemDto> releves) {
        this.idFacGlobale = idFacGlobale;
        this.releves = releves;
    }

    public Integer getIdFacGlobale() {
        return idFacGlobale;
    }

    public void setIdFacGlobale(Integer idFacGlobale) {
        this.idFacGlobale = idFacGlobale;
    }

    public List<BatchReleveItemDto> getReleves() {
        return releves;
    }

    public void setReleves(List<BatchReleveItemDto> releves) {
        this.releves = releves;
    }
}
