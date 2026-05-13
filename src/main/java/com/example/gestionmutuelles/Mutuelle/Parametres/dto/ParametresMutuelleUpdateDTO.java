package com.example.gestionmutuelles.Mutuelle.Parametres.dto;

import com.example.gestionmutuelles.Enum.TypeMutuelle;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO pour la mise à jour des paramètres d'une mutuelle
 */
public class ParametresMutuelleUpdateDTO {

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    private String abbreviation;

    @NotBlank(message = "L'adresse est obligatoire")
    private String adresse;

    private String telephone;

    @Email(message = "L'email doit être valide")
    private String email;

    private String siteWeb;

    @NotNull(message = "Le montant de cotisation est obligatoire")
    @Positive(message = "Le montant de cotisation doit être positif")
    private BigDecimal montantCotisation;

    @NotNull(message = "Le type de mutuelle est obligatoire")
    private TypeMutuelle type;

    @Positive(message = "La durée d'observation doit être positive")
    private Integer dureeObservationMois;

    @Positive(message = "La durée de pénalité doit être positive")
    private Integer alerteDureePenaliteJours;

    // Relations (IDs uniquement pour la mise à jour)
    @NotNull(message = "La région est obligatoire")
    private UUID regionId;

    @NotNull(message = "La province est obligatoire")
    private UUID provinceId;

    @NotNull(message = "La commune est obligatoire")
    private UUID communeId;

    private UUID unionId;

    // Constructeur par défaut
    public ParametresMutuelleUpdateDTO() {
    }

    // Getters et Setters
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSiteWeb() {
        return siteWeb;
    }

    public void setSiteWeb(String siteWeb) {
        this.siteWeb = siteWeb;
    }

    public BigDecimal getMontantCotisation() {
        return montantCotisation;
    }

    public void setMontantCotisation(BigDecimal montantCotisation) {
        this.montantCotisation = montantCotisation;
    }

    public TypeMutuelle getType() {
        return type;
    }

    public void setType(TypeMutuelle type) {
        this.type = type;
    }

    public Integer getDureeObservationMois() {
        return dureeObservationMois;
    }

    public void setDureeObservationMois(Integer dureeObservationMois) {
        this.dureeObservationMois = dureeObservationMois;
    }

    public Integer getAlerteDureePenaliteJours() {
        return alerteDureePenaliteJours;
    }

    public void setAlerteDureePenaliteJours(Integer alerteDureePenaliteJours) {
        this.alerteDureePenaliteJours = alerteDureePenaliteJours;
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
}
