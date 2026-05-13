package com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.dto;

import java.util.UUID;

public class UnionDTO {
    private UUID id;
    private String code;
    private String intitule;
    private String abreviation;
    private Boolean statut;

    public UnionDTO() {
    }

    public UnionDTO(UUID id, String code, String intitule, String abreviation, Boolean statut) {
        this.id = id;
        this.code = code;
        this.intitule = intitule;
        this.abreviation = abreviation;
        this.statut = statut;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getIntitule() {
        return intitule;
    }

    public void setIntitule(String intitule) {
        this.intitule = intitule;
    }

    public String getAbreviation() {
        return abreviation;
    }

    public void setAbreviation(String abreviation) {
        this.abreviation = abreviation;
    }

    public Boolean getStatut() {
        return statut;
    }

    public void setStatut(Boolean statut) {
        this.statut = statut;
    }
}
