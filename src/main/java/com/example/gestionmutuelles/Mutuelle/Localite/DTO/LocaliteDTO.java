package com.example.gestionmutuelles.Mutuelle.Localite.DTO;

import com.example.gestionmutuelles.Entity.Localite;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO de réponse pour une localité
 */
public class LocaliteDTO {

    private UUID id;
    private String code;
    private String nom;
    private UUID mutuelleId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructeurs
    public LocaliteDTO() {
    }

    public LocaliteDTO(Localite localite) {
        this.id = localite.getId();
        this.code = localite.getCode();
        this.nom = localite.getNom();
        this.mutuelleId = localite.getMutuelleId();
        this.createdAt = localite.getCreatedAt();
        this.updatedAt = localite.getUpdatedAt();
    }

    // Getters et Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public UUID getMutuelleId() {
        return mutuelleId;
    }

    public void setMutuelleId(UUID mutuelleId) {
        this.mutuelleId = mutuelleId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
