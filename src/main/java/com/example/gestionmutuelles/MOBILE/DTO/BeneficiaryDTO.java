package com.example.gestionmutuelles.MOBILE.DTO;

import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO unique pour lister les bénéficiaires (adhérent + personnes à charge)
 * Le champ "type" permet de distinguer le type de bénéficiaire
 */
public class BeneficiaryDTO {

    // Champ discriminateur
    private String type; // ADHERENT ou PERSONNE_A_CHARGE

    // Champs communs
    private UUID id;
    private String matricule;
    private String nom;
    private String prenom;
    private String sexe;
    private LocalDate dateNaissance;
    private String email;
    private String telephone;
    private String statut;
    private String photoUrl;
    private String localiteNom;
    private String lieuNaissance;
    private boolean estAJourCotisation;

    // Champs spécifiques à l'adhérent
    private String profession;
    private String adresse;
    private String ville;

    // Champs spécifiques aux personnes à charge
    private String lienParente;
    private String situationMatrimoniale;
    private String fonction;

    public BeneficiaryDTO() {
    }

    // Constructeur pour Adhérent
    public static BeneficiaryDTO fromAdherent(Object adherent) {
        BeneficiaryDTO dto = new BeneficiaryDTO();
        dto.type = "ADHERENT";
        return dto;
    }

    // Constructeur pour PersonneACharge
    public static BeneficiaryDTO fromPersonneACharge(Object personneACharge) {
        BeneficiaryDTO dto = new BeneficiaryDTO();
        dto.type = "PERSONNE_A_CHARGE";
        return dto;
    }

    // Getters & Setters
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getSexe() {
        return sexe;
    }

    public void setSexe(String sexe) {
        this.sexe = sexe;
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance;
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

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public String getLocaliteNom() {
        return localiteNom;
    }

    public void setLocaliteNom(String localiteNom) {
        this.localiteNom = localiteNom;
    }

    public String getProfession() {
        return profession;
    }

    public void setProfession(String profession) {
        this.profession = profession;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getLienParente() {
        return lienParente;
    }

    public void setLienParente(String lienParente) {
        this.lienParente = lienParente;
    }

    public String getSituationMatrimoniale() {
        return situationMatrimoniale;
    }

    public void setSituationMatrimoniale(String situationMatrimoniale) {
        this.situationMatrimoniale = situationMatrimoniale;
    }

    public String getFonction() {
        return fonction;
    }

    public void setFonction(String fonction) {
        this.fonction = fonction;
    }

    public String getLieuNaissance() {
        return lieuNaissance;
    }

    public void setLieuNaissance(String lieuNaissance) {
        this.lieuNaissance = lieuNaissance;
    }

    public boolean isEstAJourCotisation() {
        return estAJourCotisation;
    }

    public void setEstAJourCotisation(boolean estAJourCotisation) {
        this.estAJourCotisation = estAJourCotisation;
    }
}
