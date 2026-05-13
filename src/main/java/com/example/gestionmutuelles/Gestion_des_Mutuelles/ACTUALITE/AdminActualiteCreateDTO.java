package com.example.gestionmutuelles.Gestion_des_Mutuelles.ACTUALITE;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO pour créer une actualité côté admin
 * L'image est envoyée séparément via MultipartFile dans le controller
 */
public class AdminActualiteCreateDTO {

    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 200, message = "Le titre ne doit pas dépasser 200 caractères")
    private String titre;

    @NotBlank(message = "La description est obligatoire")
    private String description;

    // Constructeur par défaut
    public AdminActualiteCreateDTO() {
    }

    // Getters et Setters
    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
