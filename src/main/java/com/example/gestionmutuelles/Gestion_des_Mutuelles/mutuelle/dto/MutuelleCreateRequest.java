package com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.dto;

import com.example.gestionmutuelles.Enum.StatutMutuelle;
import com.example.gestionmutuelles.Enum.TypeMutuelle;

import java.math.BigDecimal;

public class MutuelleCreateRequest {

    private String code;
    private String nom;
    private String abbreviation;
    private String mail;
    private String adresse;
    private String telephone;
    private String siteWeb;
    private TypeMutuelle type;
    private String categorie;
    private String unionId;
    private BigDecimal montantCotisation;
    private String regionId;
    private String provinceId;
    private String communeId;
    private String structureAccompagnementId;
    private Integer dureeObservationMois;
    private Integer alerteNombreContact;
    private Integer alerteNombreMandatParPersonne;
    private Integer alerteDureePenaliteJours;
    private StatutMutuelle statut;
    private Boolean estAgreee;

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

    public TypeMutuelle getType() {
        return type;
    }

    public void setType(TypeMutuelle type) {
        this.type = type;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public String getUnionId() {
        return unionId;
    }

    public void setUnionId(String unionId) {
        this.unionId = unionId;
    }

    public BigDecimal getMontantCotisation() {
        return montantCotisation;
    }

    public void setMontantCotisation(BigDecimal montantCotisation) {
        this.montantCotisation = montantCotisation;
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

    public StatutMutuelle getStatut() {
        return statut;
    }

    public void setStatut(StatutMutuelle statut) {
        this.statut = statut;
    }

    public Boolean getEstAgreee() {
        return estAgreee;
    }

    public void setEstAgreee(Boolean estAgreee) {
        this.estAgreee = estAgreee;
    }
}
