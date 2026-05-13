package com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.dto;

import java.time.LocalDate;
import java.util.UUID;

public class FederationDTO {
    private UUID id;
    private String code;
    private String nom;
    private String sigle;
    private LocalDate dateCreation;

    public FederationDTO() {
    }

    public FederationDTO(UUID id, String code, String nom, String sigle, LocalDate dateCreation) {
        this.id = id;
        this.code = code;
        this.nom = nom;
        this.sigle = sigle;
        this.dateCreation = dateCreation;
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

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getSigle() {
        return sigle;
    }

    public void setSigle(String sigle) {
        this.sigle = sigle;
    }

    public LocalDate getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = dateCreation;
    }
}
