package com.example.gestionmutuelles.Gestion_des_Mutuelles.Profile.DTO;

import java.time.LocalDateTime;
import java.util.UUID;

public class ProfileResponse {
    private UUID id;
    private String username;
    private String email;
    private String nom;
    private String prenom;
    private String telephone;
    private String photoUrl;
    private RoleInfo role;
    private MutuelleInfo mutuelle;
    private CentreSanteInfo centreSante;
    private String statut;
    private LocalDateTime derniereConnexion;
    private LocalDateTime dateCreationCompte;
    private Boolean emailVerifie;

    // Classes imbriquées pour les informations associées
    public static class RoleInfo {
        private UUID id;
        private String nom;
        private String description;

        public RoleInfo() {
        }

        public RoleInfo(UUID id, String nom, String description) {
            this.id = id;
            this.nom = nom;
            this.description = description;
        }

        public UUID getId() {
            return id;
        }

        public void setId(UUID id) {
            this.id = id;
        }

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }

    public static class MutuelleInfo {
        private UUID id;
        private String nom;
        private String code;
        private String sigle;

        public MutuelleInfo() {
        }

        public MutuelleInfo(UUID id, String nom, String code, String sigle) {
            this.id = id;
            this.nom = nom;
            this.code = code;
            this.sigle = sigle;
        }

        public UUID getId() {
            return id;
        }

        public void setId(UUID id) {
            this.id = id;
        }

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getSigle() {
            return sigle;
        }

        public void setSigle(String sigle) {
            this.sigle = sigle;
        }
    }

    public static class CentreSanteInfo {
        private UUID id;
        private String nom;
        private String code;

        public CentreSanteInfo() {
        }

        public CentreSanteInfo(UUID id, String nom, String code) {
            this.id = id;
            this.nom = nom;
            this.code = code;
        }

        public UUID getId() {
            return id;
        }

        public void setId(UUID id) {
            this.id = id;
        }

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }
    }

    // Constructeurs
    public ProfileResponse() {
    }

    // Getters et Setters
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

    public RoleInfo getRole() {
        return role;
    }

    public void setRole(RoleInfo role) {
        this.role = role;
    }

    public MutuelleInfo getMutuelle() {
        return mutuelle;
    }

    public void setMutuelle(MutuelleInfo mutuelle) {
        this.mutuelle = mutuelle;
    }

    public CentreSanteInfo getCentreSante() {
        return centreSante;
    }

    public void setCentreSante(CentreSanteInfo centreSante) {
        this.centreSante = centreSante;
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
