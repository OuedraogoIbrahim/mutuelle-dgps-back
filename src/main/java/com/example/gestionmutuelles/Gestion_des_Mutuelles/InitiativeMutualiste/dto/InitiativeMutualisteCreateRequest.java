package com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.dto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO pour créer une initiative mutualiste
 */
public class InitiativeMutualisteCreateRequest {

    private String code;
    private String nom;
    private String abbreviation;
    private String categorie; // Catégorie spécifique aux initiatives mutualistes
    private String mail;
    private String adresse;
    private String telephone;
    private String siteWeb;
    private String regionId;
    private String provinceId;
    private String communeId;
    private String structureAccompagnementId;
    private BigDecimal montantCotisation;
    private Integer dureeObservationMois;
    private Integer alerteNombreContact;
    private Integer alerteNombreMandatParPersonne;
    private Integer alerteDureePenaliteJours;
    private Boolean estAgreee;

    // Getters et Setters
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

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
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

    public String getSiteWeb() {
        return siteWeb;
    }

    public void setSiteWeb(String siteWeb) {
        this.siteWeb = siteWeb;
    }

    public String getRegionId() {
        return regionId;
    }

    public void setRegionId(String regionId) {
        this.regionId = regionId;
    }

    public String getProvinceId() {
        return provinceId;
    }

    public void setProvinceId(String provinceId) {
        this.provinceId = provinceId;
    }

    public String getCommuneId() {
        return communeId;
    }

    public void setCommuneId(String communeId) {
        this.communeId = communeId;
    }

    public String getStructureAccompagnementId() {
        return structureAccompagnementId;
    }

    public void setStructureAccompagnementId(String structureAccompagnementId) {
        this.structureAccompagnementId = structureAccompagnementId;
    }

    public BigDecimal getMontantCotisation() {
        return montantCotisation;
    }

    public void setMontantCotisation(BigDecimal montantCotisation) {
        this.montantCotisation = montantCotisation;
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

    public Boolean getEstAgreee() {
        return estAgreee;
    }

    public void setEstAgreee(Boolean estAgreee) {
        this.estAgreee = estAgreee;
    }
}
