package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record PaiementBordereauInterMutuelleRequest(
        @NotNull(message = "Le montant est obligatoire") @Positive(message = "Le montant doit être positif") BigDecimal montant,

        String referencePaiement,
        String modePaiement,
        String observations) {
}
