package com.example.gestionmutuelles.Mutuelle.Comptabilite.DTO;

import com.example.gestionmutuelles.Enum.SensOperation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO pour la création d'une nature d'opération
 */
public class NatureOperationRequest {

    @NotBlank(message = "Le code est requis")
    private String code; // Code unique (N001, N002, etc.)

    @NotBlank(message = "L'intitulé est requis")
    private String intitule; // Nom de la nature

    @NotNull(message = "Le sens est requis (RECETTE ou DEPENSE)")
    private SensOperation sens; // RECETTE ou DEPENSE

    private String description; // Description optionnelle

    // ============ Constructeurs ============

    public NatureOperationRequest() {
    }

    public NatureOperationRequest(String code, String intitule, SensOperation sens) {
        this.code = code;
        this.intitule = intitule;
        this.sens = sens;
    }

    public NatureOperationRequest(String code, String intitule, SensOperation sens, String description) {
        this.code = code;
        this.intitule = intitule;
        this.sens = sens;
        this.description = description;
    }

    // ============ Getters & Setters ============

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getIntitule() {
        return intitule;
    }

    public void setIntitule(String intitule) {
        this.intitule = intitule;
    }

    public SensOperation getSens() {
        return sens;
    }

    public void setSens(SensOperation sens) {
        this.sens = sens;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
