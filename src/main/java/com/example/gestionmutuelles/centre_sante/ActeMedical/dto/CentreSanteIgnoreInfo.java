package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Informations sur un centre de santé ignoré lors de la génération multiple de
 * bordereaux
 */
public record CentreSanteIgnoreInfo(
        UUID centreSanteId,
        String centreSanteNom,
        String centreSanteCode,
        String raison,
        String bordereauExistantReference,
        UUID bordereauExistantId,
        LocalDate dateDebut,
        LocalDate dateFin) {
}
