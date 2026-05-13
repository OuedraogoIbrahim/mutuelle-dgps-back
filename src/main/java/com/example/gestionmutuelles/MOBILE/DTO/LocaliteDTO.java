package com.example.gestionmutuelles.MOBILE.DTO;

import java.util.UUID;

/**
 * DTO simple pour représenter une localité (pour le dropdown du formulaire
 * d'ajout)
 */
public class LocaliteDTO {

    private UUID id;
    private String nom;

    public LocaliteDTO() {
    }

    public LocaliteDTO(UUID id, String nom) {
        this.id = id;
        this.nom = nom;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }
}
