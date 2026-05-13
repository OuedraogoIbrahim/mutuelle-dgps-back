package com.example.gestionmutuelles.Public.DTO;

import com.example.gestionmutuelles.Enum.StatutMutuelle;
import com.example.gestionmutuelles.Enum.TypeMutuelle;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO pour l'affichage public des informations des mutuelles
 * Contient uniquement les informations publiques (pas de données sensibles)
 */
public class PublicMutuelleDTO {

    private UUID id;
    private String code;
    private String nom;
    private String abbreviation;
    private String mail;
    private String adresse;
    private String telephone;
    private String siteWeb;
    private TypeMutuelle type;
    private StatutMutuelle statut;
    private Boolean estAgreee;
    private BigDecimal montantCotisation;

    // Informations géographiques
    private String regionNom;
    private String provinceNom;
    private String communeNom;

    // Information Union
    private String unionNom;

    // Constructeurs
    public PublicMutuelleDTO() {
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

    public BigDecimal getMontantCotisation() {
        return montantCotisation;
    }

    public void setMontantCotisation(BigDecimal montantCotisation) {
        this.montantCotisation = montantCotisation;
    }

    public String getRegionNom() {
        return regionNom;
    }

    public void setRegionNom(String regionNom) {
        this.regionNom = regionNom;
    }

    public String getProvinceNom() {
        return provinceNom;
    }

    public void setProvinceNom(String provinceNom) {
        this.provinceNom = provinceNom;
    }

    public String getCommuneNom() {
        return communeNom;
    }

    public void setCommuneNom(String communeNom) {
        this.communeNom = communeNom;
    }

    public String getUnionNom() {
        return unionNom;
    }

    public void setUnionNom(String unionNom) {
        this.unionNom = unionNom;
    }
}
