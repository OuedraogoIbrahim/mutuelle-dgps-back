package com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

/**
 * DTO pour la création d'une demande d'agrément de FÉDÉRATION
 */
public class FederationDemandeAgrementCreateRequest {

    // @NotBlank(message = "Le code est obligatoire")
    // @Size(max = 50, message = "Le code ne peut pas dépasser 50 caractères")
    // private String code;

    @NotBlank(message = "Le nom de la fédération est obligatoire")
    @Size(max = 200, message = "Le nom ne peut pas dépasser 200 caractères")
    private String nom;

    @Size(max = 50, message = "Le sigle ne peut pas dépasser 50 caractères")
    private String sigle;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email doit être valide")
    @Size(max = 100, message = "L'email ne peut pas dépasser 100 caractères")
    private String email;

    private String adresse;

    private String siege;

    @Size(max = 20, message = "Le téléphone ne peut pas dépasser 20 caractères")
    private String telephone;

    private String nomPresident;

    private String prenomPresident;

    @Size(max = 20, message = "Le téléphone du président ne peut pas dépasser 20 caractères")
    private String telephonePresident;

    private String numeroImmatriculation;

    @NotBlank(message = "Le numéro d'arrêté est obligatoire")
    private String numeroArrete;

    @NotBlank(message = "Le numéro d'article est obligatoire")
    private String numeroArticle;

    @NotNull(message = "La date de signature est obligatoire")
    private LocalDate dateSignature;

    // @NotNull(message = "La date de création est obligatoire")
    // private LocalDate dateCreation;

    private String description;

    // ============ GETTERS & SETTERS ============

    // public String getCode() {
    // return code;
    // }

    // public void setCode(String code) {
    // this.code = code;
    // }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getSigle() {
        return sigle;
    }

    public void setSigle(String sigle) {
        this.sigle = sigle;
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

    public String getSiege() {
        return siege;
    }

    public void setSiege(String siege) {
        this.siege = siege;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getNomPresident() {
        return nomPresident;
    }

    public void setNomPresident(String nomPresident) {
        this.nomPresident = nomPresident;
    }

    public String getPrenomPresident() {
        return prenomPresident;
    }

    public void setPrenomPresident(String prenomPresident) {
        this.prenomPresident = prenomPresident;
    }

    public String getTelephonePresident() {
        return telephonePresident;
    }

    public void setTelephonePresident(String telephonePresident) {
        this.telephonePresident = telephonePresident;
    }

    public String getNumeroImmatriculation() {
        return numeroImmatriculation;
    }

    public void setNumeroImmatriculation(String numeroImmatriculation) {
        this.numeroImmatriculation = numeroImmatriculation;
    }

    public String getNumeroArrete() {
        return numeroArrete;
    }

    public void setNumeroArrete(String numeroArrete) {
        this.numeroArrete = numeroArrete;
    }

    public String getNumeroArticle() {
        return numeroArticle;
    }

    public void setNumeroArticle(String numeroArticle) {
        this.numeroArticle = numeroArticle;
    }

    public LocalDate getDateSignature() {
        return dateSignature;
    }

    public void setDateSignature(LocalDate dateSignature) {
        this.dateSignature = dateSignature;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
