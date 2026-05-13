package com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.DTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.antlr.v4.runtime.misc.NotNull;

import java.time.LocalDate;

public class FederationCreateRequest {

    @NotBlank
    private String code;

    @NotBlank
    private String nom;

    private String sigle;
    private String adresse;
    private String siege;
    private String telephone;

    @Email
    private String email;
    private String nomPresident;
    private String prenomPresident;
    private String telephonePresident;
    private String numeroImmatriculation;
    private String numeroArrete;

    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateCreation;

    private String description;

    // getters & setters

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public LocalDate getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = dateCreation;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getSiege() {
        return siege;
    }

    public void setSiege(String siege) {
        this.siege = siege;
    }

    public String getSigle() {
        return sigle;
    }

    public void setSigle(String sigle) {
        this.sigle = sigle;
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
}
