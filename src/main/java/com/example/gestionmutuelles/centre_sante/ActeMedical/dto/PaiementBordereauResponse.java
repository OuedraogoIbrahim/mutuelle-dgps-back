package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.PaiementBordereau;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO pour la réponse contenant les informations d'un paiement
 */
public record PaiementBordereauResponse(
        UUID id,
        BigDecimal montantPaye,
        LocalDateTime datePaiement,
        String modePaiement,
        String referencePaiement,
        String commentaire,
        String createdByNom,
        LocalDateTime createdAt) {
    public static PaiementBordereauResponse fromEntity(PaiementBordereau paiement) {
        return new PaiementBordereauResponse(
                paiement.getId(),
                paiement.getMontantPaye(),
                paiement.getDatePaiement(),
                paiement.getModePaiement(),
                paiement.getReferencePaiement(),
                paiement.getCommentaire(),
                paiement.getCreatedBy() != null
                        ? paiement.getCreatedBy().getNom() + " " + paiement.getCreatedBy().getPrenom()
                        : null,
                paiement.getCreatedAt());
    }
}
