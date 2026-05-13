package com.example.gestionmutuelles.Gestion_des_Mutuelles.beneficiaire.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO pour représenter un bénéficiaire (adhérent ou personne à charge)
 */
public class BeneficiaireDTO {

    private UUID id;
    private String type; // "ADHERENT" ou "PERSONNE_A_CHARGE"
    private String matricule;
    private String nom;
    private String prenom;
    private LocalDate dateNaissance;
    private String sexe;
    private String telephone;
    private String email;
    private String adresse;
    private LocalDate dateAdhesion;
    private String statut;
    private String lienParente; // Seulement pour personnes à charge

    // Informations de l'adhérent principal (pour personnes à charge)
    private UUID adherentId;
    private String adherentNom;
    private String adherentPrenom;

    // Informations de la mutuelle
    private UUID mutuelleId;
    private String mutuelleNom;

    // Informations de localité
    private String localiteNom;

    private LocalDateTime createdAt;

    // Statut cotisation
    private String statutCotisante;

    // Constructeurs
    public BeneficiaireDTO() {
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

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public String getSexe() {
        return sexe;
    }

    public void setSexe(String sexe) {
        this.sexe = sexe;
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

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public LocalDate getDateAdhesion() {
        return dateAdhesion;
    }

    public void setDateAdhesion(LocalDate dateAdhesion) {
        this.dateAdhesion = dateAdhesion;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getLienParente() {
        return lienParente;
    }

    public void setLienParente(String lienParente) {
        this.lienParente = lienParente;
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

    public UUID getMutuelleId() {
        return mutuelleId;
    }

    public void setMutuelleId(UUID mutuelleId) {
        this.mutuelleId = mutuelleId;
    }

    public String getMutuelleNom() {
        return mutuelleNom;
    }

    public void setMutuelleNom(String mutuelleNom) {
        this.mutuelleNom = mutuelleNom;
    }

    public String getLocaliteNom() {
        return localiteNom;
    }

    public void setLocaliteNom(String localiteNom) {
        this.localiteNom = localiteNom;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getStatutCotisante() {
        return statutCotisante;
    }

    public void setStatutCotisante(String statutCotisante) {
        this.statutCotisante = statutCotisante;
    }
}
