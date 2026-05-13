package com.example.gestionmutuelles.Gestion_des_Mutuelles.SERVICE_ADMIN;

import com.example.gestionmutuelles.Enum.StatutMutuelle;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO pour les services standards côté admin
 */
public class AdminServiceDTO {

    private UUID id;

    private String code;

    @NotBlank(message = "Le libellé est obligatoire")
    private String libelle;

    private String description;

    private Boolean estStandard;

    private UUID typeServiceId;

    private String typeServiceLibelle;

    private StatutMutuelle statut;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // Constructeurs
    public AdminServiceDTO() {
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

    public Boolean getEstStandard() {
        return estStandard;
    }

    public void setEstStandard(Boolean estStandard) {
        this.estStandard = estStandard;
    }

    public UUID getTypeServiceId() {
        return typeServiceId;
    }

    public void setTypeServiceId(UUID typeServiceId) {
        this.typeServiceId = typeServiceId;
    }

    public String getTypeServiceLibelle() {
        return typeServiceLibelle;
    }

    public void setTypeServiceLibelle(String typeServiceLibelle) {
        this.typeServiceLibelle = typeServiceLibelle;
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
