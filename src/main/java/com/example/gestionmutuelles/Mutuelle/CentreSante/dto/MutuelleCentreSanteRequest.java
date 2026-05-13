package com.example.gestionmutuelles.Mutuelle.CentreSante.dto;

import com.example.gestionmutuelles.Enum.TypeCentreSante;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO pour la création/modification d'un centre de santé par une mutuelle
 * - code, nom, type et téléphone (optionnel)
 * - Pas de statut (forcé à INACTIF à la création)
 */
public record MutuelleCentreSanteRequest(
                @NotBlank(message = "Le nom est obligatoire") String nom,

                @NotBlank(message = "Le code est obligatoire") String code,

                @NotNull(message = "Le type est obligatoire") TypeCentreSante type,

                String telephone) {
}
