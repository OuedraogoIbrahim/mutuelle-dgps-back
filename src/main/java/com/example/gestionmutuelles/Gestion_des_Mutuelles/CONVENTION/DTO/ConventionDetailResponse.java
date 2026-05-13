package com.example.gestionmutuelles.Gestion_des_Mutuelles.CONVENTION.DTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * DTO pour les détails d'une convention (admin)
 */
public class ConventionDetailResponse {

    private UUID id;
    private String reference;
    private LocalDate dateDebut;
    private BigDecimal tauxCouverture;
    private Integer delaiContractuel;
    private String fichierConvention;
    private Boolean estActif;
    private MutuelleInfo mutuelle;
    private List<CentreSanteInfo> centresSante;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Sous-classe pour les infos de la mutuelle
    public static class MutuelleInfo {
        private UUID id;
        private String nom;
        private String code;
        private String telephone;
        private String email;
        private String adresse;

        public MutuelleInfo() {
        }

        public MutuelleInfo(UUID id, String nom, String code, String telephone, String email, String adresse) {
            this.id = id;
            this.nom = nom;
            this.code = code;
            this.telephone = telephone;
            this.email = email;
            this.adresse = adresse;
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
    }

    // Sous-classe pour les infos du centre de santé
    public static class CentreSanteInfo {
        private UUID id;
        private String nom;
        private String code;
        private String type;
        private String telephone;
        private String email;
        private LocalDateTime dateAssociation;

        public CentreSanteInfo() {
        }

        public CentreSanteInfo(UUID id, String nom, String code, String type, String telephone,
                String email, LocalDateTime dateAssociation) {
            this.id = id;
            this.nom = nom;
            this.code = code;
            this.type = type;
            this.telephone = telephone;
            this.email = email;
            this.dateAssociation = dateAssociation;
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

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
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

        public LocalDateTime getDateAssociation() {
            return dateAssociation;
        }

        public void setDateAssociation(LocalDateTime dateAssociation) {
            this.dateAssociation = dateAssociation;
        }
    }

    // Constructeurs
    public ConventionDetailResponse() {
    }

    public ConventionDetailResponse(UUID id, String reference, LocalDate dateDebut,
            BigDecimal tauxCouverture, Integer delaiContractuel, String fichierConvention, Boolean estActif,
            MutuelleInfo mutuelle,
            List<CentreSanteInfo> centresSante, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.reference = reference;
        this.dateDebut = dateDebut;
        this.tauxCouverture = tauxCouverture;
        this.delaiContractuel = delaiContractuel;
        this.fichierConvention = fichierConvention;
        this.estActif = estActif;
        this.mutuelle = mutuelle;
        this.centresSante = centresSante;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters et Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public BigDecimal getTauxCouverture() {
        return tauxCouverture;
    }

    public void setTauxCouverture(BigDecimal tauxCouverture) {
        this.tauxCouverture = tauxCouverture;
    }

    public Integer getDelaiContractuel() {
        return delaiContractuel;
    }

    public void setDelaiContractuel(Integer delaiContractuel) {
        this.delaiContractuel = delaiContractuel;
    }

    public String getFichierConvention() {
        return fichierConvention;
    }

    public void setFichierConvention(String fichierConvention) {
        this.fichierConvention = fichierConvention;
    }

    public MutuelleInfo getMutuelle() {
        return mutuelle;
    }

    public void setMutuelle(MutuelleInfo mutuelle) {
        this.mutuelle = mutuelle;
    }

    public List<CentreSanteInfo> getCentresSante() {
        return centresSante;
    }

    public void setCentresSante(List<CentreSanteInfo> centresSante) {
        this.centresSante = centresSante;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Boolean getEstActif() {
        return estActif;
    }

    public void setEstActif(Boolean estActif) {
        this.estActif = estActif;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
