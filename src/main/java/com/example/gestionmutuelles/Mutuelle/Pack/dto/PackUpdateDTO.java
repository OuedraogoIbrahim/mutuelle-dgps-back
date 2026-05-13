package com.example.gestionmutuelles.Mutuelle.Pack.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class PackUpdateDTO {

    @Size(min = 3, max = 255, message = "Le libellé doit contenir entre 3 et 255 caractères")
    private String libelle;

    private String description;

    @Positive(message = "Le prix doit être positif")
    private Double prix;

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

    public Double getPrix() {
        return prix;
    }

    public void setPrix(Double prix) {
        this.prix = prix;
    }
}
