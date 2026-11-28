package com.gestion.eau.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AppartementDto {
    private Integer idAppartement;

    @NotBlank(message = "Le numéro d'appartement est obligatoire")
    @Size(max = 10, message = "Le numéro ne peut excéder 10 caractères")
    private String numero;

    @Size(max = 100, message = "La description ne peut excéder 100 caractères")
    private String description;

    public AppartementDto() {
    }

    public AppartementDto(Integer idAppartement, String numero, String description) {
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
