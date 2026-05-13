package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import org.springframework.data.domain.Page;
import java.math.BigDecimal;

/**
 * Réponse wrapper pour la liste des actes médicaux payés par bénéficiaires
 * Contient la somme totale des montants + la page des actes
 */
public record ActeMedicalPayeeParBeneficiaireResponse(
        BigDecimal montantTotalPercu,
        Page<ActeMedicalResponse> page) {
    public ActeMedicalPayeeParBeneficiaireResponse {
        if (montantTotalPercu == null) {
            montantTotalPercu = BigDecimal.ZERO;
        }
    }
}
