package com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.DTO;

import java.util.UUID;

public class RoleDTO {
    private UUID id;
    private String nom;
    private String description;
    private Boolean actif;

    public RoleDTO() {
    }

    public RoleDTO(UUID id, String nom, String description, Boolean actif) {
        this.id = id;
        this.nom = nom;
        this.description = description;
        this.actif = actif;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getActif() {
        return actif;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
    }
}
