package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import java.util.UUID;

/**
 * Réponse contenant les informations d'une mutuelle avec convention active
 */
public record MutuelleConventionResponse(
        UUID id,
        String nom
) {
}
