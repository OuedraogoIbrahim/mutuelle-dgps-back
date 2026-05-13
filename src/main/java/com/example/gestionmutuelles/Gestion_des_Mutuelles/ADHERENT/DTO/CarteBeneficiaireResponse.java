package com.example.gestionmutuelles.Gestion_des_Mutuelles.ADHERENT.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO pour les données de la carte bénéficiaire
 */
public class CarteBeneficiaireResponse {

    // Informations de la mutuelle
    private String nomMutuelle;
    private String telephoneMutuelle;
    private String adresseMutuelle;
    private String anneeCouverture;

    // Informations du bénéficiaire
    private String numeroCarte;
    private String codeBeneficiaire; // Matricule pour adhérent, ID pour personne à charge
    private String nom;
    private String prenoms;
    private LocalDate dateNaissance;
    private String lieuNaissance;
    private String sexe;
    private String photoUrl; // Chemin vers la photo si disponible
    private LocalDate dateAdhesion;
    private String localite;
    private String telephone;

    // Informations de validité
    private LocalDate dateDebutSoins;
    private LocalDate dateExpiration; // dateDebutSoins + 12 mois
    private String statut; // ACTIF, EXPIRE, SUSPENDU

    // Type de bénéficiaire
    private String typeBeneficiaire; // ADHERENT ou PERSONNE_A_CHARGE

    // Constructors
    public CarteBeneficiaireResponse() {
    }

    public CarteBeneficiaireResponse(String nomMutuelle, String telephoneMutuelle, String adresseMutuelle,
            String anneeCouverture, String numeroCarte, String codeBeneficiaire, String nom, String prenoms,
            LocalDate dateNaissance, String lieuNaissance, String sexe, String photoUrl, LocalDate dateAdhesion,
            String localite, String telephone, LocalDate dateDebutSoins, LocalDate dateExpiration, String statut,
            String typeBeneficiaire) {
        this.nomMutuelle = nomMutuelle;
        this.telephoneMutuelle = telephoneMutuelle;
        this.adresseMutuelle = adresseMutuelle;
        this.anneeCouverture = anneeCouverture;
        this.numeroCarte = numeroCarte;
        this.codeBeneficiaire = codeBeneficiaire;
        this.nom = nom;
        this.prenoms = prenoms;
        this.dateNaissance = dateNaissance;
        this.lieuNaissance = lieuNaissance;
        this.sexe = sexe;
        this.photoUrl = photoUrl;
        this.dateAdhesion = dateAdhesion;
        this.localite = localite;
        this.telephone = telephone;
        this.dateDebutSoins = dateDebutSoins;
        this.dateExpiration = dateExpiration;
        this.statut = statut;
        this.typeBeneficiaire = typeBeneficiaire;
    }

    // Getters and Setters
    public String getNomMutuelle() {
        return nomMutuelle;
    }

    public void setNomMutuelle(String nomMutuelle) {
        this.nomMutuelle = nomMutuelle;
    }

    public String getTelephoneMutuelle() {
        return telephoneMutuelle;
    }

    public void setTelephoneMutuelle(String telephoneMutuelle) {
        this.telephoneMutuelle = telephoneMutuelle;
    }

    public String getAdresseMutuelle() {
        return adresseMutuelle;
    }

    public void setAdresseMutuelle(String adresseMutuelle) {
        this.adresseMutuelle = adresseMutuelle;
    }

    public String getAnneeCouverture() {
        return anneeCouverture;
    }

    public void setAnneeCouverture(String anneeCouverture) {
        this.anneeCouverture = anneeCouverture;
    }

    public String getNumeroCarte() {
        return numeroCarte;
    }

    public void setNumeroCarte(String numeroCarte) {
        this.numeroCarte = numeroCarte;
    }

    public String getCodeBeneficiaire() {
        return codeBeneficiaire;
    }

    public void setCodeBeneficiaire(String codeBeneficiaire) {
        this.codeBeneficiaire = codeBeneficiaire;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenoms() {
        return prenoms;
    }

    public void setPrenoms(String prenoms) {
        this.prenoms = prenoms;
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public String getLieuNaissance() {
        return lieuNaissance;
    }

    public void setLieuNaissance(String lieuNaissance) {
        this.lieuNaissance = lieuNaissance;
    }

    public String getSexe() {
        return sexe;
    }

    public void setSexe(String sexe) {
        this.sexe = sexe;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public LocalDate getDateAdhesion() {
        return dateAdhesion;
    }

    public void setDateAdhesion(LocalDate dateAdhesion) {
        this.dateAdhesion = dateAdhesion;
    }

    public String getLocalite() {
        return localite;
    }

    public void setLocalite(String localite) {
        this.localite = localite;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public LocalDate getDateDebutSoins() {
        return dateDebutSoins;
    }

    public void setDateDebutSoins(LocalDate dateDebutSoins) {
        this.dateDebutSoins = dateDebutSoins;
    }

    public LocalDate getDateExpiration() {
        return dateExpiration;
    }

    public void setDateExpiration(LocalDate dateExpiration) {
        this.dateExpiration = dateExpiration;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getTypeBeneficiaire() {
        return typeBeneficiaire;
    }

    public void setTypeBeneficiaire(String typeBeneficiaire) {
        this.typeBeneficiaire = typeBeneficiaire;
    }
}