package com.example.gestionmutuelles.Mutuelle.CentreSante.dto;

import java.util.List;

/**
 * DTO de réponse pour l'association de plusieurs centres de santé
 */
public record AssocierCentresSanteResponse(
        int nombreCentresAssocies,
        int nombreCentresDejaAssocies,
        List<String> centresDejaAssocies,
        String message) {
}
