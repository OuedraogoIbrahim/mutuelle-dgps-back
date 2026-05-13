package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import java.util.UUID;

/**
 * DTO pour retourner les centres de santé ayant une convention active avec une
 * mutuelle
 */
public record CentreSanteConventionResponse(
        UUID id,
        String nom,
        String code) {
}
