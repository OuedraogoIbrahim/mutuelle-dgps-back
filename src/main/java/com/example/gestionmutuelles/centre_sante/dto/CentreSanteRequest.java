package com.example.gestionmutuelles.centre_sante.dto;

import com.example.gestionmutuelles.Enum.StatutCentreSante;
import com.example.gestionmutuelles.Enum.TypeCentreSante;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CentreSanteRequest(
        @NotBlank String nom,
        @NotBlank String code,
        @NotNull TypeCentreSante type,
        @NotNull StatutCentreSante statut,
        UUID regionId,
        UUID provinceId,
        UUID communeId,
        UUID localiteId,
        Double longitude,
        Double latitude,
        String telephone,
        String email) {
}
