package com.example.gestionmutuelles.COTEMS.DTO;

import com.example.gestionmutuelles.Enum.StatutDemandeAgrement;
import com.example.gestionmutuelles.Enum.TypeMutuelle;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO pour afficher les mutuelles agréées (depuis la table mutuelle ou demande
 * d'agrément)
 */
public class MutuelleAgreeeResponse {

    private UUID id;
    private String nom;
    private String abbreviation;
    private String code;
    private String email;
    private String telephone;
    private String adresse;
    private TypeMutuelle type;
    private String numeroImmatriculation; // Peut être null pour les mutuelles existantes
    private String regionNom;
    private String provinceNom;
    private String communeNom;
    private Boolean estAgreee; // true si depuis table mutuelle, false si depuis demande approuvée
    private StatutDemandeAgrement statutDemande; // null si depuis table mutuelle
    private Instant dateCreation;
    private String source; // "MUTUELLE" ou "DEMANDE_AGREMENT"

    public MutuelleAgreeeResponse() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public TypeMutuelle getType() {
        return type;
    }

    public void setType(TypeMutuelle type) {
        this.type = type;
    }

    public String getNumeroImmatriculation() {
        return numeroImmatriculation;
    }

    public void setNumeroImmatriculation(String numeroImmatriculation) {
        this.numeroImmatriculation = numeroImmatriculation;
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

    public Boolean getEstAgreee() {
        return estAgreee;
    }

    public void setEstAgreee(Boolean estAgreee) {
        this.estAgreee = estAgreee;
    }

    public StatutDemandeAgrement getStatutDemande() {
        return statutDemande;
    }

    public void setStatutDemande(StatutDemandeAgrement statutDemande) {
        this.statutDemande = statutDemande;
    }

    public Instant getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(Instant dateCreation) {
        this.dateCreation = dateCreation;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
}
