package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * DTO pour la requête d'enregistrement d'un paiement
 */
public record PaiementBordereauRequest(
        @NotNull(message = "Le montant payé est obligatoire") @DecimalMin(value = "0.01", message = "Le montant doit être supérieur à 0") BigDecimal montantPaye,

        @NotBlank(message = "Le mode de paiement est obligatoire") String modePaiement,

        String referencePaiement,

        String commentaire) {
}
