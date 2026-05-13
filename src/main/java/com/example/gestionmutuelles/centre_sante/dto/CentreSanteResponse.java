package com.example.gestionmutuelles.centre_sante.dto;

import com.example.gestionmutuelles.Entity.CentreSante;
import com.example.gestionmutuelles.Enum.StatutCentreSante;
import com.example.gestionmutuelles.Enum.TypeCentreSante;

import java.time.LocalDateTime;
import java.util.UUID;

public record CentreSanteResponse(
        UUID id,
        String nom,
        String code,
        TypeCentreSante type,
        StatutCentreSante statut,
        UUID regionId,
        String regionNom,
        UUID provinceId,
        String provinceNom,
        UUID communeId,
        String communeNom,
        UUID localiteId,
        String localiteNom,
        Double longitude,
        Double latitude,
        String telephone,
        String email,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
    public static CentreSanteResponse fromEntity(CentreSante entity) {
        return new CentreSanteResponse(
                entity.getId(),
                entity.getNom(),
                entity.getCode(),
                entity.getType(),
                entity.getStatut(),
                entity.getRegion() != null ? entity.getRegion().getId() : null,
                entity.getRegion() != null ? entity.getRegion().getNom() : null,
                entity.getProvince() != null ? entity.getProvince().getId() : null,
                entity.getProvince() != null ? entity.getProvince().getNom() : null,
                entity.getCommune() != null ? entity.getCommune().getId() : null,
                entity.getCommune() != null ? entity.getCommune().getNom() : null,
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
