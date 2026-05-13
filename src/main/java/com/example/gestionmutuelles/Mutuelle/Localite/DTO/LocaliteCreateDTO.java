package com.example.gestionmutuelles.Mutuelle.Localite.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * DTO pour la création d'une localité
 * Le mutuelleId est extrait automatiquement du token JWT
 */
public class LocaliteCreateDTO {

    // Note: mutuelleId est défini automatiquement par le backend depuis le token
    // JWT
    private UUID mutuelleId;

    @NotBlank(message = "Le code de la localité est obligatoire")
    @Size(max = 20, message = "Le code ne doit pas dépasser 20 caractères")
    private String code;

    @NotBlank(message = "Le nom de la localité est obligatoire")
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
    private String nom;

    // Constructeurs
    public LocaliteCreateDTO() {
    }

    public LocaliteCreateDTO(String code, String nom) {
        this.code = code;
        this.nom = nom;
    }

    // Getters et Setters
    public UUID getMutuelleId() {
        return mutuelleId;
    }

    public void setMutuelleId(UUID mutuelleId) {
        this.mutuelleId = mutuelleId;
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
}
