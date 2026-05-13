package com.example.gestionmutuelles.Union.Convention.dto;

import com.example.gestionmutuelles.Entity.CentreSante;
import com.example.gestionmutuelles.Entity.ConventionUnion;
import com.example.gestionmutuelles.Entity.Federation;
import com.example.gestionmutuelles.Enum.ConventionType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * DTO de réponse pour une convention union
 */
public class ConventionUnionResponse {
        private UUID id;
        private String reference;
        private LocalDate dateDebut;
        private String fichierConvention;
        private Boolean estActif;
        private ConventionType type;
        private UUID unionId;
        private String unionNom;
        private List<CentreSanteInfo> centresSante;
        private List<FederationInfo> federations;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        // Constructeurs
        public ConventionUnionResponse() {
        }

        public ConventionUnionResponse(UUID id, String reference, LocalDate dateDebut, String fichierConvention,
                        Boolean estActif, ConventionType type, UUID unionId, String unionNom,
                        List<CentreSanteInfo> centresSante, List<FederationInfo> federations,
                        LocalDateTime createdAt, LocalDateTime updatedAt) {
                this.id = id;
                this.reference = reference;
                this.dateDebut = dateDebut;
                this.fichierConvention = fichierConvention;
                this.estActif = estActif;
                this.type = type;
                this.unionId = unionId;
                this.unionNom = unionNom;
                this.centresSante = centresSante;
                this.federations = federations;
                this.createdAt = createdAt;
                this.updatedAt = updatedAt;
        }

        // Factory methods
        public static ConventionUnionResponse fromEntityWithCentresSante(ConventionUnion convention,
                        List<CentreSante> centresSante) {
                List<CentreSanteInfo> centresInfo = centresSante.stream()
                                .map(centre -> new CentreSanteInfo(
                                                centre.getId(),
                                                centre.getNom(),
                                                centre.getCode(),
                                                centre.getType()))
                                .collect(Collectors.toList());

                return new ConventionUnionResponse(
                                convention.getId(),
                                convention.getReference(),
                                convention.getDateDebut(),
                                convention.getFichierConvention(),
                                convention.getEstActif(),
                                convention.getType(),
                                convention.getUnion().getId(),
                                convention.getUnion().getIntitule(),
                                centresInfo,
                                null,
                                convention.getCreatedAt(),
                                convention.getUpdatedAt());
        }

        public static ConventionUnionResponse fromEntityWithFederations(ConventionUnion convention,
                        List<Federation> federations) {
                List<FederationInfo> federationsInfo = federations.stream()
                                .map(federation -> new FederationInfo(
                                                federation.getId(),
                                                federation.getNom(),
                                                federation.getCode()))
                                .collect(Collectors.toList());

                return new ConventionUnionResponse(
                                convention.getId(),
                                convention.getReference(),
                                convention.getDateDebut(),
                                convention.getFichierConvention(),
                                convention.getEstActif(),
                                convention.getType(),
                                convention.getUnion().getId(),
                                convention.getUnion().getIntitule(),
                                null,
                                federationsInfo,
                                convention.getCreatedAt(),
                                convention.getUpdatedAt());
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

        public String getFichierConvention() {
                return fichierConvention;
        }

        public void setFichierConvention(String fichierConvention) {
                this.fichierConvention = fichierConvention;
        }

        public Boolean getEstActif() {
                return estActif;
        }

        public void setEstActif(Boolean estActif) {
                this.estActif = estActif;
        }

        public ConventionType getType() {
                return type;
        }

        public void setType(ConventionType type) {
                this.type = type;
        }

        public UUID getUnionId() {
                return unionId;
        }

        public void setUnionId(UUID unionId) {
                this.unionId = unionId;
        }

        public String getUnionNom() {
                return unionNom;
        }

        public void setUnionNom(String unionNom) {
                this.unionNom = unionNom;
        }

        public List<CentreSanteInfo> getCentresSante() {
                return centresSante;
        }

        public void setCentresSante(List<CentreSanteInfo> centresSante) {
                this.centresSante = centresSante;
        }

        public List<FederationInfo> getFederations() {
                return federations;
        }

        public void setFederations(List<FederationInfo> federations) {
                this.federations = federations;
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

        /**
         * Classe interne pour les informations simplifiées d'un centre de santé
         */
        public static class CentreSanteInfo {
                private UUID id;
                private String nom;
                private String code;
                private com.example.gestionmutuelles.Enum.TypeCentreSante type;

                public CentreSanteInfo(UUID id, String nom, String code,
                                com.example.gestionmutuelles.Enum.TypeCentreSante type) {
                        this.id = id;
                        this.nom = nom;
                        this.code = code;
                        this.type = type;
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

                public com.example.gestionmutuelles.Enum.TypeCentreSante getType() {
                        return type;
                }

                public void setType(com.example.gestionmutuelles.Enum.TypeCentreSante type) {
                        this.type = type;
                }
        }

        /**
         * Classe interne pour les informations simplifiées d'une fédération
         */
        public static class FederationInfo {
                private UUID id;
                private String nom;
                private String code;

                public FederationInfo(UUID id, String nom, String code) {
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
}
