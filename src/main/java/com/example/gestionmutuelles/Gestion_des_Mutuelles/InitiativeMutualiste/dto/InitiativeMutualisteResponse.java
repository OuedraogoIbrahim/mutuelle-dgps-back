package com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.dto;

import com.example.gestionmutuelles.Enum.StatutMutuelle;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.dto.CommuneDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.dto.ProvinceDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.dto.RegionDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.dto.StructureAccompagnementDTO;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO pour représenter une initiative mutualiste
 */
public class InitiativeMutualisteResponse {

    private UUID id;
    private String code;
    private String nom;
    private String abbreviation;
    private String categorie;
    private String mail;
    private String adresse;
    private String telephone;
    private String siteWeb;
    private String statut;
    private Boolean estAgreee;
    private BigDecimal montantCotisation;
    private Integer dureeObservationMois;
    private Integer alerteNombreContact;
    private Integer alerteNombreMandatParPersonne;
    private Integer alerteDureePenaliteJours;

    // Relations
    private RegionDTO region;
    private ProvinceDTO province;
    private CommuneDTO commune;
    private StructureAccompagnementDTO structureAccompagnement;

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

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public Boolean getEstAgreee() {
        return estAgreee;
    }

    public void setEstAgreee(Boolean estAgreee) {
        this.estAgreee = estAgreee;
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

    public RegionDTO getRegion() {
        return region;
    }

    public void setRegion(RegionDTO region) {
        this.region = region;
    }

    public ProvinceDTO getProvince() {
        return province;
    }

    public void setProvince(ProvinceDTO province) {
        this.province = province;
    }

    public CommuneDTO getCommune() {
        return commune;
    }

    public void setCommune(CommuneDTO commune) {
        this.commune = commune;
    }

    public StructureAccompagnementDTO getStructureAccompagnement() {
        return structureAccompagnement;
    }

    public void setStructureAccompagnement(StructureAccompagnementDTO structureAccompagnement) {
        this.structureAccompagnement = structureAccompagnement;
    }
}
