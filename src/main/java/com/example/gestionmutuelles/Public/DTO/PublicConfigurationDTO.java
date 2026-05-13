package com.example.gestionmutuelles.Public.DTO;

import java.time.Instant;

/**
 * DTO public pour les configurations application
 * Exclut le numero_ordre_immatriculation pour des raisons de sécurité
 */
public class PublicConfigurationDTO {

    private String cle;
    private String valeur;
    private Boolean estModifiable;
    private Instant createdAt;
    private Instant updatedAt;

    // Constructeurs
    public PublicConfigurationDTO() {
    }

    public PublicConfigurationDTO(String cle, String valeur, Boolean estModifiable, Instant createdAt,
            Instant updatedAt) {
        this.cle = cle;
        this.valeur = valeur;
        this.estModifiable = estModifiable;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters & Setters
    public String getCle() {
        return cle;
    }

    public void setCle(String cle) {
        this.cle = cle;
    }

    public String getValeur() {
        return valeur;
    }

    public void setValeur(String valeur) {
        this.valeur = valeur;
    }

    public Boolean getEstModifiable() {
        return estModifiable;
    }

    public void setEstModifiable(Boolean estModifiable) {
        this.estModifiable = estModifiable;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
