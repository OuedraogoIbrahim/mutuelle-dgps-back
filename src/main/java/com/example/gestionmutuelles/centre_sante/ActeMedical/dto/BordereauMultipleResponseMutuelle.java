package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Réponse pour la génération multiple de bordereaux (côté mutuelle)
 * Utilisée quand centreSanteId est null
 */
public record BordereauMultipleResponseMutuelle(
        boolean success,
        String message,
        List<BordereauResponse> data,
        List<CentreSanteIgnoreInfo> centres_ignores,
        StatistiquesGeneration statistiques) {

    public record StatistiquesGeneration(
            int total_centres_trouves,
            int bordereaux_crees,
            int centres_ignores,
            int actes_traites,
            BigDecimal montant_total) {
    }
}
