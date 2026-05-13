package com.example.gestionmutuelles.Mutuelle.Parrain.dto;

import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO représentant un filleul (adhérent ou personne à charge) d'un parrain
 */
public class FilleulDTO {

    private UUID id;
    private String matricule;
    private String nom;
    private String prenom;
    private String telephone;
    private String type; // "ADHERENT" ou "PERSONNE_A_CHARGE"
    private LocalDate dateAdhesion;
    private UUID systemeAdhesionId;
    private String systemeAdhesionNom;

    // Pour les personnes à charge, on ajoute l'info de l'adhérent principal
    private String adherentPrincipalMatricule;
    private String adherentPrincipalNom;

    public FilleulDTO() {
    }

    public FilleulDTO(UUID id, String matricule, String nom, String prenom, String telephone,
            String type, LocalDate dateAdhesion) {
        this.id = id;
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.type = type;
        this.dateAdhesion = dateAdhesion;
    }

    // Getters et Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public LocalDate getDateAdhesion() {
        return dateAdhesion;
    }

    public void setDateAdhesion(LocalDate dateAdhesion) {
        this.dateAdhesion = dateAdhesion;
    }

    public UUID getSystemeAdhesionId() {
        return systemeAdhesionId;
    }

    public void setSystemeAdhesionId(UUID systemeAdhesionId) {
        this.systemeAdhesionId = systemeAdhesionId;
    }

    public String getSystemeAdhesionNom() {
        return systemeAdhesionNom;
    }

    public void setSystemeAdhesionNom(String systemeAdhesionNom) {
        this.systemeAdhesionNom = systemeAdhesionNom;
    }

    public String getAdherentPrincipalMatricule() {
        return adherentPrincipalMatricule;
    }

    public void setAdherentPrincipalMatricule(String adherentPrincipalMatricule) {
        this.adherentPrincipalMatricule = adherentPrincipalMatricule;
    }

    public String getAdherentPrincipalNom() {
        return adherentPrincipalNom;
    }

    public void setAdherentPrincipalNom(String adherentPrincipalNom) {
        this.adherentPrincipalNom = adherentPrincipalNom;
    }
}
