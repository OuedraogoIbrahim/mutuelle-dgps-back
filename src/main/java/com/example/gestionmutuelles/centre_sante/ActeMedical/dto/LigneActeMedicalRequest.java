package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * DTO pour une ligne d'acte médical
 */
public record LigneActeMedicalRequest(
        @NotBlank(message = "Le type de soins est obligatoire") String typeSoins,

        @NotBlank(message = "Le service de soins est obligatoire") String serviceSoins,

        @NotNull(message = "Le montant est obligatoire") @DecimalMin(value = "0.0", inclusive = false, message = "Le montant doit être supérieur à 0") BigDecimal montant) {
}
