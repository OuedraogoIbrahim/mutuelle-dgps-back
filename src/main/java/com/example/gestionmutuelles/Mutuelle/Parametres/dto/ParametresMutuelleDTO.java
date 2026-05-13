package com.example.gestionmutuelles.Mutuelle.Parametres.dto;

import com.example.gestionmutuelles.Enum.StatutMutuelle;
import com.example.gestionmutuelles.Enum.TypeMutuelle;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO pour les paramètres d'une mutuelle
 */
public class ParametresMutuelleDTO {

    private UUID id;
    private String code;
    private String nom;
    private String abbreviation;
    private String adresse;
    private String telephone;
    private String email;
    private String siteWeb;
    private BigDecimal montantCotisation;
    private StatutMutuelle statut;
    private TypeMutuelle type;
    private Boolean estAgreee;
    private Integer dureeObservationMois;
    private Integer alerteDureePenaliteJours;

    // Relations
    private UUID regionId;
    private String regionNom;
    private UUID provinceId;
    private String provinceNom;
    private UUID communeId;
    private String communeNom;
    private UUID unionId;
    private String unionNom;

    // Constructeur par défaut
    public ParametresMutuelleDTO() {
    }

    // Getters et Setters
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

    public StatutMutuelle getStatut() {
        return statut;
    }

    public void setStatut(StatutMutuelle statut) {
        this.statut = statut;
    }

    public TypeMutuelle getType() {
        return type;
    }

    public void setType(TypeMutuelle type) {
        this.type = type;
    }

    public Boolean getEstAgreee() {
        return estAgreee;
    }

    public void setEstAgreee(Boolean estAgreee) {
        this.estAgreee = estAgreee;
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

    public String getRegionNom() {
        return regionNom;
    }

    public void setRegionNom(String regionNom) {
        this.regionNom = regionNom;
    }

    public UUID getProvinceId() {
        return provinceId;
    }

    public void setProvinceId(UUID provinceId) {
        this.provinceId = provinceId;
    }

    public String getProvinceNom() {
        return provinceNom;
    }

    public void setProvinceNom(String provinceNom) {
        this.provinceNom = provinceNom;
    }

    public UUID getCommuneId() {
        return communeId;
    }

    public void setCommuneId(UUID communeId) {
        this.communeId = communeId;
    }

    public String getCommuneNom() {
        return communeNom;
    }

    public void setCommuneNom(String communeNom) {
        this.communeNom = communeNom;
    }

    public UUID getUnionId() {
        return unionId;
    }

    public void setUnionId(UUID unionId) {
        this.unionId = unionId;
    }

    public String getUnionNom() {
        return unionNom;
    }

    public void setUnionNom(String unionNom) {
        this.unionNom = unionNom;
    }
}
