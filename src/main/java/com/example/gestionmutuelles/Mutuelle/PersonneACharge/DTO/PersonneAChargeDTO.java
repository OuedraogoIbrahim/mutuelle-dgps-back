package com.example.gestionmutuelles.Mutuelle.PersonneACharge.DTO;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class PersonneAChargeDTO {

    private UUID id;
    private String matricule;
    private UUID adherentId;
    private String adherentNom;
    private String adherentPrenom;
    private String adherentMatricule;
    private String nom;
    private String prenom;
    private String sexe;
    private UUID localiteId;
    private String localiteNom;
    private String situationMatrimoniale;
    private String lieuNaissance;
    private LocalDate dateNaissance;
    private String adresse;
    private String telephone;
    private String email;
    private String fonction;
    private String photoUrl;
    private String lienParente;
    private LocalDate dateAdhesion;
    private UUID systemeAdhesionId;
    private String systemeAdhesionNom;
    private String statut;
    private Instant createdAt;
    private Instant updatedAt;
    private UUID parrainId;
    private String parrainMatricule;
    private String parrainNom;
    private String statutCotisante;

    // Getters & Setters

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

    public UUID getAdherentId() {
        return adherentId;
    }

    public void setAdherentId(UUID adherentId) {
        this.adherentId = adherentId;
    }

    public String getAdherentNom() {
        return adherentNom;
    }

    public void setAdherentNom(String adherentNom) {
        this.adherentNom = adherentNom;
    }

    public String getAdherentPrenom() {
        return adherentPrenom;
    }

    public void setAdherentPrenom(String adherentPrenom) {
        this.adherentPrenom = adherentPrenom;
    }

    public String getAdherentMatricule() {
        return adherentMatricule;
    }

    public void setAdherentMatricule(String adherentMatricule) {
        this.adherentMatricule = adherentMatricule;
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

    public UUID getLocaliteId() {
        return localiteId;
    }

    public void setLocaliteId(UUID localiteId) {
        this.localiteId = localiteId;
    }

    public String getLocaliteNom() {
        return localiteNom;
    }

    public void setLocaliteNom(String localiteNom) {
        this.localiteNom = localiteNom;
    }

    public String getSituationMatrimoniale() {
        return situationMatrimoniale;
    }

    public void setSituationMatrimoniale(String situationMatrimoniale) {
        this.situationMatrimoniale = situationMatrimoniale;
    }

    public String getLieuNaissance() {
        return lieuNaissance;
    }

    public void setLieuNaissance(String lieuNaissance) {
        this.lieuNaissance = lieuNaissance;
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance;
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

    public String getFonction() {
        return fonction;
    }

    public void setFonction(String fonction) {
        this.fonction = fonction;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public String getLienParente() {
        return lienParente;
    }

    public void setLienParente(String lienParente) {
        this.lienParente = lienParente;
    }

    public LocalDate getDateAdhesion() {
        return dateAdhesion;
    }

    public void setDateAdhesion(LocalDate dateAdhesion) {
        this.dateAdhesion = dateAdhesion;
    }

    public UUID getSystemeAdhesionId() {
        return systemeAdhesionId;
    }

    public void setSystemeAdhesionId(UUID systemeAdhesionId) {
        this.systemeAdhesionId = systemeAdhesionId;
    }

    public String getSystemeAdhesionNom() {
        return systemeAdhesionNom;
    }

    public void setSystemeAdhesionNom(String systemeAdhesionNom) {
        this.systemeAdhesionNom = systemeAdhesionNom;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public UUID getParrainId() {
        return parrainId;
    }

    public void setParrainId(UUID parrainId) {
        this.parrainId = parrainId;
    }

    public String getParrainMatricule() {
        return parrainMatricule;
    }

    public void setParrainMatricule(String parrainMatricule) {
        this.parrainMatricule = parrainMatricule;
    }

    public String getParrainNom() {
        return parrainNom;
    }

    public void setParrainNom(String parrainNom) {
        this.parrainNom = parrainNom;
    }

    public String getStatutCotisante() {
        return statutCotisante;
    }

    public void setStatutCotisante(String statutCotisante) {
        this.statutCotisante = statutCotisante;
    }
}
