package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.LigneBordereau;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Réponse pour une ligne de bordereau
 */
public record LigneBordereauResponse(
        UUID id,
        UUID beneficiaireId,
        String beneficiaireNom,
        String beneficiairePrenom,
        String numeroCarte,
        Integer nombreActes,
        BigDecimal montantTotal) {
    public static LigneBordereauResponse fromEntity(LigneBordereau ligne) {
        return new LigneBordereauResponse(
                ligne.getId(),
                ligne.getBeneficiaireId(),
                ligne.getBeneficiaireNom(),
                ligne.getBeneficiairePrenom(),
                ligne.getNumeroCarte(),
                ligne.getNombreActes(),
                ligne.getMontantTotal());
    }
}
