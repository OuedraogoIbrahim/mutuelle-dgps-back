package com.example.gestionmutuelles.COTEMS.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO pour créer ou modifier un commentaire
 */
public class CommentaireRequest {

    @NotBlank(message = "Le contenu du commentaire est obligatoire")
    @Size(max = 5000, message = "Le commentaire ne peut pas dépasser 5000 caractères")
    private String contenu;

    // Constructors
    public CommentaireRequest() {
    }

    // Getters and Setters
    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }
}
