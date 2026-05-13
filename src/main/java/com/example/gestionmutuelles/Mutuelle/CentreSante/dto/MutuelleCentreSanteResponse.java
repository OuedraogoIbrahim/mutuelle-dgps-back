package com.example.gestionmutuelles.Mutuelle.CentreSante.dto;

import com.example.gestionmutuelles.Entity.CentreSante;
import com.example.gestionmutuelles.Enum.StatutCentreSante;
import com.example.gestionmutuelles.Enum.TypeCentreSante;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO de réponse pour un centre de santé géré par une mutuelle
 * - Inclut le statut (lecture seule)
 * - Pas de province/commune (seulement région et localité)
 */
public record MutuelleCentreSanteResponse(
        UUID id,
        String nom,
        String code,
        TypeCentreSante type,
        StatutCentreSante statut,
        UUID regionId,
        String regionNom,
        UUID localiteId,
        String localiteNom,
        Double longitude,
        Double latitude,
        String telephone,
        String email,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static MutuelleCentreSanteResponse fromEntity(CentreSante entity) {
        return new MutuelleCentreSanteResponse(
                entity.getId(),
                entity.getNom(),
                entity.getCode(),
                entity.getType(),
                entity.getStatut(),
                entity.getRegion() != null ? entity.getRegion().getId() : null,
                entity.getRegion() != null ? entity.getRegion().getNom() : null,
                entity.getLocalite() != null ? entity.getLocalite().getId() : null,
                entity.getLocalite() != null ? entity.getLocalite().getNom() : null,
                entity.getLongitude(),
                entity.getLatitude(),
                entity.getTelephone(),
                entity.getEmail(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }
}
