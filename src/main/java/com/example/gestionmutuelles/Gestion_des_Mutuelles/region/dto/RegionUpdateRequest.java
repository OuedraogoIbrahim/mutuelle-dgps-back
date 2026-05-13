package com.example.gestionmutuelles.Gestion_des_Mutuelles.region.dto;

import jakarta.validation.constraints.NotBlank;

public class RegionUpdateRequest {

    @NotBlank(message = "Le nom de la région est obligatoire")
    private String nom;

    @NotBlank(message = "Le code de la région est obligatoire")
    private String code;

    // Getters & Setters
    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
