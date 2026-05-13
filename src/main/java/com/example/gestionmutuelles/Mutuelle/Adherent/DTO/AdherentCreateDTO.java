package com.example.gestionmutuelles.Mutuelle.Adherent.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class AdherentCreateDTO {

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;

    @NotNull(message = "La date de naissance est obligatoire")
    @Past(message = "La date de naissance doit être dans le passé")
    private LocalDate dateNaissance;

    @NotBlank(message = "Le sexe est obligatoire")
    @Pattern(regexp = "M|F", message = "Le sexe doit être M ou F")
    private String sexe;

    private String profession;

    @Pattern(regexp = "^[+]?[0-9\\s\\-()]{8,20}$", message = "Le téléphone doit contenir entre 8 et 20 caractères (chiffres, espaces, +, -, parenthèses)")
    private String telephone;

    @Email(message = "L'email n'est pas valide")
    private String email;

    private String adresse;

    private String ville;

    @NotNull(message = "La localité est obligatoire")
    private UUID localiteId;

    @NotNull(message = "Le système d'adhésion est obligatoire")
    private UUID systemeAdhesionId;

    @NotNull(message = "La date d'adhésion est obligatoire")
    private LocalDate dateAdhesion;

    @NotNull(message = "Le montant d'adhésion est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le montant d'adhésion doit être positif")
    private BigDecimal montantAdhesion;

    @NotNull(message = "Le montant de cotisation est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le montant de cotisation doit être positif")
    private BigDecimal montantCotisation;

    // Getters & Setters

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

    public UUID getLocaliteId() {
        return localiteId;
    }

    public void setLocaliteId(UUID localiteId) {
        this.localiteId = localiteId;
    }

    public UUID getSystemeAdhesionId() {
        return systemeAdhesionId;
    }

    public void setSystemeAdhesionId(UUID systemeAdhesionId) {
        this.systemeAdhesionId = systemeAdhesionId;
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
}
