package com.example.gestionmutuelles.Gestion_des_Mutuelles.service.dto;

import java.util.UUID;

public class ServiceUpdateRequest {

    private String libelle;
    private String description;
    private UUID typeServiceId;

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

    public UUID getTypeServiceId() {
        return typeServiceId;
    }

    public void setTypeServiceId(UUID typeServiceId) {
        this.typeServiceId = typeServiceId;
    }
}
