package com.example.gestionmutuelles.Mutuelle.Pack.dto;

import com.example.gestionmutuelles.Enum.StatutMutuelle;

import java.time.LocalDateTime;
import java.util.UUID;

public class PackDTO {

    private UUID id;
    private String libelle;
    private String description;
    private Double prix;
    private UUID mutuelleId;
    private StatutMutuelle statut;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors

    public PackDTO() {
    }

    public PackDTO(UUID id, String libelle, String description, Double prix, UUID mutuelleId,
            StatutMutuelle statut, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.libelle = libelle;
        this.description = description;
        this.prix = prix;
        this.mutuelleId = mutuelleId;
        this.statut = statut;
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

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getPrix() {
        return prix;
    }

    public void setPrix(Double prix) {
        this.prix = prix;
    }

    public UUID getMutuelleId() {
        return mutuelleId;
    }

    public void setMutuelleId(UUID mutuelleId) {
        this.mutuelleId = mutuelleId;
    }

    public StatutMutuelle getStatut() {
        return statut;
    }

    public void setStatut(StatutMutuelle statut) {
        this.statut = statut;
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
