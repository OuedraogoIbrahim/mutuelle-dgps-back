package com.example.gestionmutuelles.Entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "configuration_application", indexes = {
        @Index(name = "idx_config_cle", columnList = "cle", unique = true)
})
public class ConfigurationApplication {

    @Id
    @Column(nullable = false, unique = true, length = 100)
    private String cle;

    @Column(columnDefinition = "TEXT")
    private String valeur;

    @Column(name = "est_modificable", nullable = false)
    private Boolean estModifiable = true;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    // Constructeurs
    public ConfigurationApplication() {
    }

    public ConfigurationApplication(String cle, String valeur) {
        this.cle = cle;
        this.valeur = valeur;
        this.estModifiable = true;
    }

    public ConfigurationApplication(String cle, String valeur, Boolean estModifiable) {
        this.cle = cle;
        this.valeur = valeur;
        this.estModifiable = estModifiable;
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

    public Boolean getEstModifiable() {
        return estModifiable;
    }

    public void setEstModifiable(Boolean estModifiable) {
        this.estModifiable = estModifiable;
    }
}
