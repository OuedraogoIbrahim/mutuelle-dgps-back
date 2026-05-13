package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO pour le suivi des remboursements par mutuelle
 */
public record SuiviRemboursementMutuelleResponse(
        UUID mutuelleId,
        String mutuelleNom,
        String mutuelleCode,
        Integer nombreBordereaux,
        Integer nombreBordereauxEnAttente, // ENVOYE
        Integer nombreBordereauxValides, // VALIDE
        Integer nombreBordereauxPartiellementPayes, // PARTIELLEMENT_PAYE
        Integer nombreBordereauxRembourses, // REMBOURSE
        BigDecimal montantTotalDu, // Somme de tous les montants totaux des bordereaux
        BigDecimal montantPaye, // Somme de tous les montants payés
        BigDecimal montantRestant // montantTotalDu - montantPaye
) {
    /**
     * Calcule le taux de remboursement en pourcentage
     */
    public Double getTauxRemboursement() {
        if (montantTotalDu.compareTo(BigDecimal.ZERO) == 0) {
            return 0.0;
        }
        return montantPaye
                .multiply(BigDecimal.valueOf(100))
                .divide(montantTotalDu, 2, java.math.RoundingMode.HALF_UP)
                .doubleValue();
    }
}
