package com.example.gestionmutuelles.MOBILE.DTO;

import java.util.UUID;

/**
 * DTO simple pour représenter un pack dans le mobile
 */
public class PackDTO {

    private UUID id;
    private String libelle;
    private String description;
    private Double prix;

    public PackDTO() {
    }

    public PackDTO(UUID id, String libelle, String description, Double prix) {
        this.id = id;
        this.libelle = libelle;
        this.description = description;
        this.prix = prix;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public Double getPrix() {
        return prix;
    }

    public void setPrix(Double prix) {
        this.prix = prix;
    }
}
