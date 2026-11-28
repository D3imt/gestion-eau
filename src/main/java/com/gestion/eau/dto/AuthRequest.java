package com.gestion.eau.dto;

import jakarta.validation.constraints.NotBlank;

public class AuthRequest {
    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    private String nom;

    @NotBlank(message = "Le mot de passe est obligatoire")
    private String password;

    public AuthRequest() {
    }

    public AuthRequest(String nom, String password) {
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
