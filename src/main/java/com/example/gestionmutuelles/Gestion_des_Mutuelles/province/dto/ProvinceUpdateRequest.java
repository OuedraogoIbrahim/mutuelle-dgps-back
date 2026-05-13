package com.example.gestionmutuelles.Gestion_des_Mutuelles.province.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public class ProvinceUpdateRequest {

    @NotBlank(message = "Le nom de la province est obligatoire")
    private String nom;

    private String code;

    @JsonProperty("region_id")
    private UUID regionId;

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

    public UUID getRegionId() {
        return regionId;
    }

    public void setRegionId(UUID regionId) {
        this.regionId = regionId;
    }
}
