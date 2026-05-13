package com.example.gestionmutuelles.centre_sante.ConventionUnion.dto;

import com.example.gestionmutuelles.Entity.Union;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO de réponse pour une convention union vue depuis un centre de santé
 */
public record ConventionUnionCentreSanteResponse(
        UUID id,
        String reference,
        LocalDate dateDebut,
        String fichierConvention,
        Boolean estActif,
        UUID unionId,
        String unionNom,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static ConventionUnionCentreSanteResponse fromEntity(
            com.example.gestionmutuelles.Entity.ConventionUnion convention) {
        return new ConventionUnionCentreSanteResponse(
                convention.getId(),
                convention.getReference(),
                convention.getDateDebut(),
                convention.getFichierConvention(),
                convention.getEstActif(),
                convention.getUnion().getId(),
                convention.getUnion().getIntitule(),
                convention.getCreatedAt(),
                convention.getUpdatedAt());
    }
}
