package com.example.gestionmutuelles.Mutuelle.Comptabilite.DTO;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO pour la modification d'une nature d'opération
 */
public class NatureOperationUpdateRequest {

    @NotBlank(message = "L'intitulé est requis")
    private String intitule; // Nom de la nature

    private String description; // Description optionnelle

    // ============ Constructeurs ============

    public NatureOperationUpdateRequest() {
    }

    public NatureOperationUpdateRequest(String intitule) {
        this.intitule = intitule;
    }

    public NatureOperationUpdateRequest(String intitule, String description) {
        this.intitule = intitule;
        this.description = description;
    }

    // ============ Getters & Setters ============

    public String getIntitule() {
        return intitule;
    }

    public void setIntitule(String intitule) {
        this.intitule = intitule;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "NatureOperationUpdateRequest{" +
                "intitule='" + intitule + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}
