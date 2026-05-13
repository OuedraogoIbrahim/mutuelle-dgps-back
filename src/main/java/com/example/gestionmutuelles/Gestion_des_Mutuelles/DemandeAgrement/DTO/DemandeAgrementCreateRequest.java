package com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO;

import com.example.gestionmutuelles.Enum.TypeMutuelle;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO pour la création d'une demande d'agrément depuis le portail public
 * Note: Le code est généré automatiquement côté backend
 * Note: Les fichiers sont uploadés via multipart/form-data
 */
public class DemandeAgrementCreateRequest {

    // ============ INFORMATIONS DE BASE ============

    // Code généré automatiquement par le backend (format: DA-YYYYMMDD-XXX)
    @Size(max = 50, message = "Le code ne peut pas dépasser 50 caractères")
    private String code;

    @NotBlank(message = "Le nom de la mutuelle est obligatoire")
    @Size(max = 200, message = "Le nom ne peut pas dépasser 200 caractères")
    private String nom;

    @Size(max = 50, message = "L'abréviation ne peut pas dépasser 50 caractères")
    private String abbreviation;

    @NotBlank(message = "L'email de contact est obligatoire")
    @Email(message = "L'email doit être valide")
    @Size(max = 100, message = "L'email ne peut pas dépasser 100 caractères")
    private String emailContact;

    private String adresse;

    @Size(max = 20, message = "Le téléphone ne peut pas dépasser 20 caractères")
    private String telephone;

    @NotNull(message = "Le type de mutuelle est obligatoire")
    private TypeMutuelle type;

    // ============ LOCALISATION ============

    @NotNull(message = "La région est obligatoire")
    private UUID regionId;

    private UUID provinceId;

    private UUID communeId;

    // ============ UNION (optionnel) ============

    private UUID unionId;

    // ============ PARAMÈTRES FINANCIERS ============

    @NotNull(message = "Le montant de cotisation est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le montant de cotisation doit être positif")
    private BigDecimal montantCotisation;

    // ============ PARAMÈTRES DE GESTION ============

    private UUID structureAccompagnementId;

    @Min(value = 1, message = "La durée d'observation doit être au moins de 1 mois")
    private Integer dureeObservationMois;

    @Min(value = 1, message = "Le nombre de contacts doit être au moins de 1")
    private Integer alerteNombreContact;

    @Min(value = 1, message = "Le nombre de mandats par personne doit être au moins de 1")
    private Integer alerteNombreMandatParPersonne = 2;

    @Min(value = 1, message = "La durée de pénalité doit être au moins de 1 jour")
    private Integer alerteDureePenaliteJours;

    // ============ ARTICLE & SIGNATURE ============

    @NotBlank(message = "Le numéro d'article est obligatoire")
    @Size(max = 100, message = "Le numéro d'article ne peut pas dépasser 100 caractères")
    private String numeroArticle;

    @NotNull(message = "La date de signature est obligatoire")
    private LocalDate dateSignature;

    @NotBlank(message = "Le numéro d'arrêté est obligatoire")
    @Size(max = 100, message = "Le numéro d'arrêté ne peut pas dépasser 100 caractères")
    private String numeroArrete;

    // ============ GETTERS & SETTERS ============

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

    public String getAbbreviation() {
        return abbreviation;
    }

    public void setAbbreviation(String abbreviation) {
        this.abbreviation = abbreviation;
    }

    public String getEmailContact() {
        return emailContact;
    }

    public void setEmailContact(String emailContact) {
        this.emailContact = emailContact;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public TypeMutuelle getType() {
        return type;
    }

    public void setType(TypeMutuelle type) {
        this.type = type;
    }

    public UUID getRegionId() {
        return regionId;
    }

    public void setRegionId(UUID regionId) {
        this.regionId = regionId;
    }

    public UUID getProvinceId() {
        return provinceId;
    }

    public void setProvinceId(UUID provinceId) {
        this.provinceId = provinceId;
    }

    public UUID getCommuneId() {
        return communeId;
    }

    public void setCommuneId(UUID communeId) {
        this.communeId = communeId;
    }

    public UUID getUnionId() {
        return unionId;
    }

    public void setUnionId(UUID unionId) {
        this.unionId = unionId;
    }

    public BigDecimal getMontantCotisation() {
        return montantCotisation;
    }

    public void setMontantCotisation(BigDecimal montantCotisation) {
        this.montantCotisation = montantCotisation;
    }

    public UUID getStructureAccompagnementId() {
        return structureAccompagnementId;
    }

    public void setStructureAccompagnementId(UUID structureAccompagnementId) {
        this.structureAccompagnementId = structureAccompagnementId;
    }

    public Integer getDureeObservationMois() {
        return dureeObservationMois;
    }

    public void setDureeObservationMois(Integer dureeObservationMois) {
        this.dureeObservationMois = dureeObservationMois;
    }

    public Integer getAlerteNombreContact() {
        return alerteNombreContact;
    }

    public void setAlerteNombreContact(Integer alerteNombreContact) {
        this.alerteNombreContact = alerteNombreContact;
    }

    public Integer getAlerteNombreMandatParPersonne() {
        return alerteNombreMandatParPersonne;
    }

    public void setAlerteNombreMandatParPersonne(Integer alerteNombreMandatParPersonne) {
        this.alerteNombreMandatParPersonne = alerteNombreMandatParPersonne;
    }

    public Integer getAlerteDureePenaliteJours() {
        return alerteDureePenaliteJours;
    }

    public void setAlerteDureePenaliteJours(Integer alerteDureePenaliteJours) {
        this.alerteDureePenaliteJours = alerteDureePenaliteJours;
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

    public String getNumeroArrete() {
        return numeroArrete;
    }

    public void setNumeroArrete(String numeroArrete) {
        this.numeroArrete = numeroArrete;
    }
}
