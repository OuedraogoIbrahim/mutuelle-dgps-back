package com.example.gestionmutuelles.Mutuelle.Localite.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO pour la mise à jour d'une localité
 */
public class LocaliteUpdateDTO {

    @NotBlank(message = "Le code de la localité est obligatoire")
    @Size(max = 20, message = "Le code ne doit pas dépasser 20 caractères")
    private String code;

    @NotBlank(message = "Le nom de la localité est obligatoire")
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
    private String nom;

    // Constructeurs
    public LocaliteUpdateDTO() {
    }

    public LocaliteUpdateDTO(String code, String nom) {
        this.code = code;
        this.nom = nom;
    }

    // Getters et Setters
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
}
