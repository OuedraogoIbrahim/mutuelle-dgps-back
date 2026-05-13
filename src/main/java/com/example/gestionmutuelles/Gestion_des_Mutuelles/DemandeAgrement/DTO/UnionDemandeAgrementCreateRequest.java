package com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO pour la création d'une demande d'agrément d'UNION
 * Note: Le code est auto-généré par le serveur au format UNI-YYYYMMDD-XXX
 */
public class UnionDemandeAgrementCreateRequest {

    @NotBlank(message = "L'intitulé de l'union est obligatoire")
    @Size(max = 200, message = "L'intitulé ne peut pas dépasser 200 caractères")
    private String intitule;

    @Size(max = 50, message = "L'abréviation ne peut pas dépasser 50 caractères")
    private String abreviation;

    @NotNull(message = "La région est obligatoire")
    private UUID regionId;

    private UUID federationId;

    @Size(max = 20, message = "Le téléphone ne peut pas dépasser 20 caractères")
    private String telephone;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email doit être valide")
    @Size(max = 100, message = "L'email ne peut pas dépasser 100 caractères")
    private String email;

    private String numeroImmatriculation;

    @NotBlank(message = "Le numéro d'arrêté est obligatoire")
    private String numeroArrete;

    @NotBlank(message = "Le numéro d'article est obligatoire")
    private String numeroArticle;

    @NotNull(message = "La date de signature est obligatoire")
    private LocalDate dateSignature;

    private String adresse;

    private Boolean statut = true;

    private String description;

    // ============ GETTERS & SETTERS ============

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

    public UUID getRegionId() {
        return regionId;
    }

    public void setRegionId(UUID regionId) {
        this.regionId = regionId;
    }

    public UUID getFederationId() {
        return federationId;
    }

    public void setFederationId(UUID federationId) {
        this.federationId = federationId;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNumeroImmatriculation() {
        return numeroImmatriculation;
    }

    public void setNumeroImmatriculation(String numeroImmatriculation) {
        this.numeroImmatriculation = numeroImmatriculation;
    }

    public String getNumeroArrete() {
        return numeroArrete;
    }

    public void setNumeroArrete(String numeroArrete) {
        this.numeroArrete = numeroArrete;
    }

    public String getNumeroArticle() {
        return numeroArticle;
    }

    public void setNumeroArticle(String numeroArticle) {
        this.numeroArticle = numeroArticle;
    }

    public LocalDate getDateSignature() {
        return dateSignature;
    }

    public void setDateSignature(LocalDate dateSignature) {
        this.dateSignature = dateSignature;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public Boolean getStatut() {
        return statut;
    }

    public void setStatut(Boolean statut) {
        this.statut = statut;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
