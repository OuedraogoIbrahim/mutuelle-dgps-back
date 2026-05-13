package com.example.gestionmutuelles.Mutuelle.TypeService.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class TypeServiceDTO {

    private UUID id;
    private String code;
    private String libelle;
    private UUID mutuelleId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructeurs
    public TypeServiceDTO() {
    }

    public TypeServiceDTO(UUID id, String code, String libelle, UUID mutuelleId,
            LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.code = code;
        this.libelle = libelle;
        this.mutuelleId = mutuelleId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters & Setters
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

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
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
