package com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.DTO;

import com.example.gestionmutuelles.Mutuelle.Adherent.DTO.AdherentDTO;

public class AdherentLoginResponse {
    private String accessToken;
    private String tokenType = "Bearer";
    private Long expiresIn; // Durée en secondes
    private String expiresAt; // Date et heure d'expiration ISO 8601
    private AdherentDTO adherent; // DTO de l'adhérent

    public AdherentLoginResponse() {
    }

    public AdherentLoginResponse(String accessToken, Long expiresIn, String expiresAt, AdherentDTO adherent) {
        this.accessToken = accessToken;
        this.expiresIn = expiresIn;
        this.expiresAt = expiresAt;
        this.adherent = adherent;
    }

    // Getters & Setters
    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public Long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(Long expiresIn) {
        this.expiresIn = expiresIn;
    }

    public String getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(String expiresAt) {
        this.expiresAt = expiresAt;
    }

    public AdherentDTO getAdherent() {
        return adherent;
    }

    public void setAdherent(AdherentDTO adherent) {
        this.adherent = adherent;
    }

    @Override
    public String toString() {
        return "AdherentLoginResponse{" +
                "accessToken='" + accessToken + '\'' +
                ", tokenType='" + tokenType + '\'' +
                ", expiresIn=" + expiresIn +
                ", expiresAt='" + expiresAt + '\'' +
                ", adherent=" + adherent +
                '}';
    }
}
