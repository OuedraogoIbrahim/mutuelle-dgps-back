package com.example.gestionmutuelles.Mutuelle.Convention.dto;

import com.example.gestionmutuelles.Entity.CentreSante;
import com.example.gestionmutuelles.Entity.Convention;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * DTO de réponse pour une convention
 */
public record ConventionResponse(
                UUID id,
                String reference,
                LocalDate dateDebut,
                BigDecimal tauxCouverture,
                Integer delaiContractuel,
                String fichierConvention,
                Boolean estActif,
                UUID mutuelleId,
                String mutuelleNom,
                List<CentreSanteInfo> centresSante,
                LocalDateTime createdAt,
                LocalDateTime updatedAt) {

        public static ConventionResponse fromEntity(Convention convention, List<CentreSante> centresSante) {
                List<CentreSanteInfo> centresInfo = centresSante.stream()
                                .map(centre -> new CentreSanteInfo(
                                                centre.getId(),
                                                centre.getNom(),
                                                centre.getCode(),
                                                centre.getType()))
                                .collect(Collectors.toList());

                return new ConventionResponse(
                                convention.getId(),
                                convention.getReference(),
                                convention.getDateDebut(),
                                convention.getTauxCouverture(),
                                convention.getDelaiContractuel(),
                                convention.getFichierConvention(),
                                convention.getEstActif(),
                                convention.getMutuelle().getId(),
                                convention.getMutuelle().getNom(),
                                centresInfo,
                                convention.getCreatedAt(),
                                convention.getUpdatedAt());
        }

        /**
         * Informations simplifiées d'un centre de santé
         */
        public record CentreSanteInfo(
                        UUID id,
                        String nom,
                        String code,
                        com.example.gestionmutuelles.Enum.TypeCentreSante type) {
        }
}
