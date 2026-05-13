package com.example.gestionmutuelles.Mutuelle.Service.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public class ServiceMutuelleUpdateDTO {

    private String libelle;
    private String description;
    private UUID typeServiceId;

    // Pack ID: OPTIONNEL
    // - Si null ou "standard", le service sera marqué comme standard
    // (estStandard=true)
    // - Sinon, c'est l'UUID d'un pack personnalisé et une liaison sera créée dans
    // la table pivot
    private String packId;

    // Getters & Setters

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

    public UUID getTypeServiceId() {
        return typeServiceId;
    }

    public void setTypeServiceId(UUID typeServiceId) {
        this.typeServiceId = typeServiceId;
    }

    public String getPackId() {
        return packId;
    }

    public void setPackId(String packId) {
        this.packId = packId;
    }
}
