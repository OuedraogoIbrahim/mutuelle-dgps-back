package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Information sur une mutuelle ignorée lors de la génération multiple de
 * bordereaux
 */
public record MutuelleIgnoreeInfo(
        UUID mutuelleId,
        String mutuelleNom,
        String mutuelleCode,
        String raison,
        String bordereauExistantReference,
        UUID bordereauExistantId,
        LocalDate dateDebut,
        LocalDate dateFin) {
}
