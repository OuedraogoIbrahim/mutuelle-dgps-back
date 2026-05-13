package com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.dto;

import java.util.UUID;

/**
 * Information sur une cotisation échouée lors du traitement batch
 */
public record CotisationErreurInfo(
        Integer index,
        UUID adherentId,
        UUID personneAChargeId,
        String raison) {
}
