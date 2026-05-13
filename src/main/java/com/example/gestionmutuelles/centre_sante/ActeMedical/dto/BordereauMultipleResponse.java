package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Réponse pour la génération multiple de bordereaux
 * Utilisé quand mutuelleId est null dans la requête
 */
public record BordereauMultipleResponse(
        boolean success,
        String message,
        List<BordereauResponse> data,
        List<MutuelleIgnoreeInfo> mutuelles_ignorees,
        StatistiquesGeneration statistiques) {

    /**
     * Statistiques globales de la génération
     */
    public record StatistiquesGeneration(
            int total_mutuelles_trouvees,
            int bordereaux_crees,
            int mutuelles_ignorees,
            int actes_traites,
            BigDecimal montant_total) {
    }
}
