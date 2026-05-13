package com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.UUID;

public class CommuneUpdateRequest {
    private String nom;
    private String code;

    @JsonProperty("province_id")
    private UUID provinceId;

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

    public UUID getProvinceId() {
        return provinceId;
    }

    public void setProvinceId(UUID provinceId) {
        this.provinceId = provinceId;
    }
}
