package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import com.example.gestionmutuelles.Entity.PaiementBordereauInterMutualite;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record PaiementBordereauInterMutuelleResponse(
        UUID id,
        UUID bordereauId,
        BigDecimal montant,
        LocalDateTime datePaiement,
        String referencePaiement,
        String modePaiement,
        String observations,
        LocalDateTime createdAt) {

    public static PaiementBordereauInterMutuelleResponse fromEntity(PaiementBordereauInterMutualite paiement) {
        return new PaiementBordereauInterMutuelleResponse(
                paiement.getId(),
                paiement.getBordereau().getId(),
                paiement.getMontant(),
                paiement.getDatePaiement(),
                paiement.getReferencePaiement(),
                paiement.getModePaiement(),
                paiement.getObservations(),
                paiement.getCreatedAt());
    }
}
