package com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.DTO;

public class AdherentLoginRequest {
    private String nom;
    private String prenom;
    private String matricule;

    public AdherentLoginRequest() {
    }

    public AdherentLoginRequest(String nom, String prenom, String matricule) {
        this.nom = nom;
        this.prenom = prenom;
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

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    @Override
    public String toString() {
        return "AdherentLoginRequest{" +
                "nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", matricule='" + matricule + '\'' +
                '}';
    }
}
