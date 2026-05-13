package com.example.gestionmutuelles.Mutuelle.Parrain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * DTO pour ajouter un filleul (adhérent ou personne à charge) à un parrain
 */
public class AjouterFilleulDTO {

    @NotNull(message = "Le type est obligatoire")
    private TypeFilleul type;

    @NotNull(message = "L'ID du filleul est obligatoire")
    private UUID filleulId;

    // Getters et Setters
    public TypeFilleul getType() {
        return type;
    }

    public void setType(TypeFilleul type) {
        this.type = type;
    }

    public UUID getFilleulId() {
        return filleulId;
    }

    public void setFilleulId(UUID filleulId) {
        this.filleulId = filleulId;
    }

    /**
     * Enum pour le type de filleul
     */
    public enum TypeFilleul {
        ADHERENT,
        PERSONNE_A_CHARGE
    }
}
