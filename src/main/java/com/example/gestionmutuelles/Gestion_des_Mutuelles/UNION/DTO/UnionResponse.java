package com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.DTO;

import java.time.Instant;
import java.util.UUID;

public class UnionResponse {

    private UUID id;
    private String code;
    private String intitule;
    private String abreviation;
    private UUID regionId;
    private RegionInfo region;
    private UUID federationId;
    private FederationInfo federation;
    private String telephone;
    private String email;
    private String adresse;
    private Boolean statut;
    private String description;
    private String numeroImmatriculation;
    private String numeroArrete;
    private Instant createdAt;
    private Instant updatedAt;

    // Getters & Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getIntitule() {
        return intitule;
    }

    public void setIntitule(String intitule) {
        this.intitule = intitule;
    }

    public String getAbreviation() {
        return abreviation;
    }

    public void setAbreviation(String abreviation) {
        this.abreviation = abreviation;
    }

    public UUID getRegionId() {
        return regionId;
    }

    public void setRegionId(UUID regionId) {
        this.regionId = regionId;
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

    public Boolean getStatut() {
        return statut;
    }

    public void setStatut(Boolean statut) {
        this.statut = statut;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public RegionInfo getRegion() {
        return region;
    }

    public void setRegion(RegionInfo region) {
        this.region = region;
    }

    public UUID getFederationId() {
        return federationId;
    }

    public void setFederationId(UUID federationId) {
        this.federationId = federationId;
    }

    public FederationInfo getFederation() {
        return federation;
    }

    public void setFederation(FederationInfo federation) {
        this.federation = federation;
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

    // Classe interne pour les informations de région
    public static class RegionInfo {
        private UUID id;
        private String nom;
        private String chefLieu;

        public RegionInfo() {
        }

        public RegionInfo(UUID id, String nom, String chefLieu) {
            this.id = id;
            this.nom = nom;
            this.chefLieu = chefLieu;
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

        public String getChefLieu() {
            return chefLieu;
        }

        public void setChefLieu(String chefLieu) {
            this.chefLieu = chefLieu;
        }
    }

    // Classe interne pour les informations de fédération
    public static class FederationInfo {
        private UUID id;
        private String code;
        private String nom;
        private String sigle;

        public FederationInfo() {
        }

        public FederationInfo(UUID id, String code, String nom, String sigle) {
            this.id = id;
            this.code = code;
            this.nom = nom;
            this.sigle = sigle;
        }

        public UUID getId() {
            return id;
        }

        public void setId(UUID id) {
            this.id = id;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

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
    }
}
