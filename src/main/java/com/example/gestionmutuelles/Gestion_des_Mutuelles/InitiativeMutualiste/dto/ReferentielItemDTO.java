package com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.dto;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.dto.CommuneDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.dto.ProvinceDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.dto.RegionDTO;
import java.util.UUID;

public class ReferentielItemDTO {
    private UUID id;
    private String type; // "MUTUELLE", "UNION", "FEDERATION"
    private String nom;
    private String code;
    private String abbreviation;
    private String mail;
    private String adresse;
    private String telephone;
    private String siteWeb;
    private String categorie; // Pour les mutuelles INITIATIVE_MUTUALISTE
    private Boolean estAgreee;
    private RegionDTO region;
    private ProvinceDTO province;
    private CommuneDTO commune;

    public ReferentielItemDTO() {
    }

    public ReferentielItemDTO(UUID id, String type, String nom, String code) {
        this.id = id;
        this.type = type;
        this.nom = nom;
        this.code = code;
    }

    // Getters & Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public Boolean getEstAgreee() {
        return estAgreee;
    }

    public void setEstAgreee(Boolean estAgreee) {
        this.estAgreee = estAgreee;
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
}
