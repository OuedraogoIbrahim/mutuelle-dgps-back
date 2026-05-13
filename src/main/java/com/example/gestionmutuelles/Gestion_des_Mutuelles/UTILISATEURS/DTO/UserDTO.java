package com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.DTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class UserDTO {
    private UUID id;
    private String username;
    private String email;
    private String nom;
    private String prenom;
    private String telephone;
    private String photoUrl;
    private RoleDTO role;
    private UUID mutuelleId;
    private String mutuelleNom;
    private String mutuelleCode;
    private BigDecimal mutuelleMontantCotisation;
    private Integer mutuelleDureeObservationMois;
    private UUID centreSanteId;
    private String centreSanteNom;
    private String centreSanteCode;
    private UUID federationId;
    private UUID unionId;
    private UUID structureAppuiId;
    private String statut;
    private LocalDateTime derniereConnexion;
    private LocalDateTime dateCreationCompte;
    private Boolean emailVerifie;

    public UserDTO() {
    }

    public UserDTO(UUID id, String username, String email, String nom, String prenom,
            RoleDTO role, UUID mutuelleId, UUID centreSanteId, String statut) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.nom = nom;
        this.prenom = prenom;
        this.role = role;
        this.mutuelleId = mutuelleId;
        this.centreSanteId = centreSanteId;
        this.statut = statut;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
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

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public RoleDTO getRole() {
        return role;
    }

    public void setRole(RoleDTO role) {
        this.role = role;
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

    public String getMutuelleCode() {
        return mutuelleCode;
    }

    public void setMutuelleCode(String mutuelleCode) {
        this.mutuelleCode = mutuelleCode;
    }

    public BigDecimal getMutuelleMontantCotisation() {
        return mutuelleMontantCotisation;
    }

    public void setMutuelleMontantCotisation(BigDecimal mutuelleMontantCotisation) {
        this.mutuelleMontantCotisation = mutuelleMontantCotisation;
    }

    public Integer getMutuelleDureeObservationMois() {
        return mutuelleDureeObservationMois;
    }

    public void setMutuelleDureeObservationMois(Integer mutuelleDureeObservationMois) {
        this.mutuelleDureeObservationMois = mutuelleDureeObservationMois;
    }

    public UUID getCentreSanteId() {
        return centreSanteId;
    }

    public void setCentreSanteId(UUID centreSanteId) {
        this.centreSanteId = centreSanteId;
    }

    public String getCentreSanteNom() {
        return centreSanteNom;
    }

    public void setCentreSanteNom(String centreSanteNom) {
        this.centreSanteNom = centreSanteNom;
    }

    public String getCentreSanteCode() {
        return centreSanteCode;
    }

    public void setCentreSanteCode(String centreSanteCode) {
        this.centreSanteCode = centreSanteCode;
    }

    public UUID getFederationId() {
        return federationId;
    }

    public void setFederationId(UUID federationId) {
        this.federationId = federationId;
    }

    public UUID getUnionId() {
        return unionId;
    }

    public void setUnionId(UUID unionId) {
        this.unionId = unionId;
    }

    public UUID getStructureAppuiId() {
        return structureAppuiId;
    }

    public void setStructureAppuiId(UUID structureAppuiId) {
        this.structureAppuiId = structureAppuiId;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public LocalDateTime getDerniereConnexion() {
        return derniereConnexion;
    }

    public void setDerniereConnexion(LocalDateTime derniereConnexion) {
        this.derniereConnexion = derniereConnexion;
    }

    public LocalDateTime getDateCreationCompte() {
        return dateCreationCompte;
    }

    public void setDateCreationCompte(LocalDateTime dateCreationCompte) {
        this.dateCreationCompte = dateCreationCompte;
    }

    public Boolean getEmailVerifie() {
        return emailVerifie;
    }

    public void setEmailVerifie(Boolean emailVerifie) {
        this.emailVerifie = emailVerifie;
    }
}
