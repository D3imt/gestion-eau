package com.gestion.eau.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequest {
    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    @Size(min = 3, max = 50, message = "Le nom doit comporter entre 3 et 50 caractères")
    private String nom;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 4, max = 100, message = "Le mot de passe doit comporter au moins 4 caractères")
    private String password;

    public RegisterRequest() {
    }

    public RegisterRequest(String nom, String password) {
        this.nom = nom;
        this.password = password;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
