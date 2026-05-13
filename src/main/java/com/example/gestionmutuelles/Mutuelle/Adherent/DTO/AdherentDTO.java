package com.example.gestionmutuelles.Mutuelle.Adherent.DTO;

import com.example.gestionmutuelles.Entity.Adherent;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class AdherentDTO {

    private UUID id;
    private String matricule;
    private String nom;
    private String prenom;
    private LocalDate dateNaissance;
    private String sexe;
    private String profession;
    private String telephone;
    private String email;
    private String adresse;
    private String ville;
    private String photoUrl;
    private UUID localiteId;
    private String localiteNom;
    private UUID systemeAdhesionId;
    private String systemeAdhesionCode;
    private String systemeAdhesionNom;
    private LocalDate dateAdhesion;
    private BigDecimal montantAdhesion;
    private BigDecimal montantCotisation;
    private String statut;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UUID parrainId;
    private String parrainMatricule;
    private String parrainNom;
    private String statutCotisante;

    public AdherentDTO() {
    }

    public AdherentDTO(Adherent adherent) {
        this.id = adherent.getId();
        this.matricule = adherent.getMatricule();
        this.nom = adherent.getNom();
        this.prenom = adherent.getPrenom();
        this.dateNaissance = adherent.getDateNaissance();
        this.sexe = adherent.getSexe();
        this.profession = adherent.getProfession();
        this.telephone = adherent.getTelephone();
        this.email = adherent.getEmail();
        this.adresse = adherent.getAdresse();
        this.ville = adherent.getVille();
        this.photoUrl = adherent.getPhotoUrl();
        this.localiteId = adherent.getLocalite() != null ? adherent.getLocalite().getId() : null;
        this.localiteNom = adherent.getLocalite() != null ? adherent.getLocalite().getNom() : null;
        this.systemeAdhesionId = adherent.getSystemeAdhesionId();
        this.dateAdhesion = adherent.getDateAdhesion();
        this.montantAdhesion = adherent.getMontantAdhesion();
        this.montantCotisation = adherent.getMontantCotisation();
        this.statut = adherent.getStatut();
        this.createdAt = adherent.getCreatedAt();
        this.updatedAt = adherent.getUpdatedAt();
        if (adherent.getParrain() != null) {
            this.parrainId = adherent.getParrain().getId();
            this.parrainMatricule = adherent.getParrain().getMatricule();
            this.parrainNom = adherent.getParrain().getNom();
        }
    }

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

    public String getProfession() {
        return profession;
    }

    public void setProfession(String profession) {
        this.profession = profession;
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

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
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

    public UUID getSystemeAdhesionId() {
        return systemeAdhesionId;
    }

    public void setSystemeAdhesionId(UUID systemeAdhesionId) {
        this.systemeAdhesionId = systemeAdhesionId;
    }

    public String getSystemeAdhesionCode() {
        return systemeAdhesionCode;
    }

    public void setSystemeAdhesionCode(String systemeAdhesionCode) {
        this.systemeAdhesionCode = systemeAdhesionCode;
    }

    public String getSystemeAdhesionNom() {
        return systemeAdhesionNom;
    }

    public void setSystemeAdhesionNom(String systemeAdhesionNom) {
        this.systemeAdhesionNom = systemeAdhesionNom;
    }

    public LocalDate getDateAdhesion() {
        return dateAdhesion;
    }

    public void setDateAdhesion(LocalDate dateAdhesion) {
        this.dateAdhesion = dateAdhesion;
    }

    public BigDecimal getMontantAdhesion() {
        return montantAdhesion;
    }

    public void setMontantAdhesion(BigDecimal montantAdhesion) {
        this.montantAdhesion = montantAdhesion;
    }

    public BigDecimal getMontantCotisation() {
        return montantCotisation;
    }

    public void setMontantCotisation(BigDecimal montantCotisation) {
        this.montantCotisation = montantCotisation;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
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
