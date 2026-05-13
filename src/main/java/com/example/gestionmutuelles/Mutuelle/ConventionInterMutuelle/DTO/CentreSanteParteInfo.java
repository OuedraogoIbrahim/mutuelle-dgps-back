package com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.DTO;

import java.util.UUID;

/**
 * DTO représentant un centre de santé associé via une convention active
 */
public class CentreSanteParteInfo {

    private UUID id;
    private String nom;
    private String code;

    // Constructeurs
    public CentreSanteParteInfo() {
    }

    public CentreSanteParteInfo(UUID id, String nom, String code) {
        this.id = id;
        this.nom = nom;
        this.code = code;
    }

    // Getters et Setters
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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
