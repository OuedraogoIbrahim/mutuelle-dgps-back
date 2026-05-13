package com.example.gestionmutuelles.Mutuelle.CentreSante.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.UUID;

/**
 * DTO pour associer plusieurs centres de santé à une mutuelle
 */
public record AssocierCentresSanteRequest(
        @NotEmpty(message = "La liste des centres de santé ne peut pas être vide") List<UUID> centresSanteIds) {
}
