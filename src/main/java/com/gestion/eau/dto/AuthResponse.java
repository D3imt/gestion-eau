package com.gestion.eau.dto;

public class AuthResponse {
    private String token;
    private String tokenType = "Bearer";
    private String nom;

    public AuthResponse() {
    }

    public AuthResponse(String token, String nom) {
        this.token = token;
        this.nom = nom;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }
}
