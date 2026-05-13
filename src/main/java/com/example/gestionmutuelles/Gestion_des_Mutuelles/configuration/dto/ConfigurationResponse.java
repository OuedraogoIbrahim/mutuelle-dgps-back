package com.example.gestionmutuelles.Gestion_des_Mutuelles.configuration.dto;

import java.time.Instant;

/**
 * DTO de réponse pour la configuration de l'application
 */
public class ConfigurationResponse {

    private String nomApplication;
    private String email;
    private String telephone;
    private String twitter;
    private String linkedin;
    private String facebook;
    private String adresse;
    private String delaiValiditeActualite;
    private Instant updatedAt;

    // Constructeur par défaut
    public ConfigurationResponse() {
    }

    // Getters & Setters
    public String getNomApplication() {
        return nomApplication;
    }

    public void setNomApplication(String nomApplication) {
        this.nomApplication = nomApplication;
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

    public String getTwitter() {
        return twitter;
    }

    public void setTwitter(String twitter) {
        this.twitter = twitter;
    }

    public String getLinkedin() {
        return linkedin;
    }

    public void setLinkedin(String linkedin) {
        this.linkedin = linkedin;
    }

    public String getFacebook() {
        return facebook;
    }

    public void setFacebook(String facebook) {
        this.facebook = facebook;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getDelaiValiditeActualite() {
        return delaiValiditeActualite;
    }

    public void setDelaiValiditeActualite(String delaiValiditeActualite) {
        this.delaiValiditeActualite = delaiValiditeActualite;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
