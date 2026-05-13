package com.example.gestionmutuelles.Union.Convention.dto;

import com.example.gestionmutuelles.Enum.ConventionType;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * DTO de requête pour la création/modification d'une convention union
 */
public class ConventionUnionRequest {

        private String reference;

        @NotNull(message = "La date de début est obligatoire")
        private LocalDate dateDebut;

        @NotNull(message = "Le type de convention est obligatoire")
        private ConventionType type;

        @Size(min = 1, message = "Au moins un centre de santé doit être sélectionné")
        private List<UUID> centresSanteIds;

        @Size(min = 1, message = "Au moins une fédération doit être sélectionnée")
        private List<UUID> federationIds;

        // Constructeurs
        public ConventionUnionRequest() {
        }

        public ConventionUnionRequest(String reference, LocalDate dateDebut, ConventionType type,
                        List<UUID> centresSanteIds, List<UUID> federationIds) {
                this.reference = reference;
                this.dateDebut = dateDebut;
                this.type = type;
                this.centresSanteIds = centresSanteIds;
                this.federationIds = federationIds;
        }

        // Getters et Setters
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

        public ConventionType getType() {
                return type;
        }

        public void setType(ConventionType type) {
                this.type = type;
        }

        public List<UUID> getCentresSanteIds() {
                return centresSanteIds;
        }

        public void setCentresSanteIds(List<UUID> centresSanteIds) {
                this.centresSanteIds = centresSanteIds;
        }

        public List<UUID> getFederationIds() {
                return federationIds;
        }

        public void setFederationIds(List<UUID> federationIds) {
                this.federationIds = federationIds;
        }
}
