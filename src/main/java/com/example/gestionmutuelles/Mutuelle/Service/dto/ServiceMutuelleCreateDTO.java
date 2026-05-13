package com.example.gestionmutuelles.Mutuelle.Service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class ServiceMutuelleCreateDTO {

    // Le code est généré automatiquement (PRE-XXX)
    // Ce champ n'est plus utilisé et sera ignoré s'il est fourni
    @Deprecated
    private String code;

    @NotBlank(message = "Le libellé est obligatoire")
    private String libelle;

    private String description;

    @NotNull(message = "Le type de service est obligatoire")
    private UUID typeServiceId;

    // Pack ID: OPTIONNEL
    // - Si null ou "standard", le service sera marqué comme standard
    // (estStandard=true)
    // - Sinon, c'est l'UUID d'un pack personnalisé et une liaison sera créée dans
    // la table pivot
    private String packId;

    // Getters & Setters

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
