package com.example.gestionmutuelles.Mutuelle.Convention.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * DTO de requête pour la création/modification d'une convention
 */
public record ConventionRequest(
        String reference,

        @NotNull(message = "La date de début est obligatoire") LocalDate dateDebut,

        @NotNull(message = "Le taux de couverture est obligatoire") @DecimalMin(value = "0.0", message = "Le taux de couverture doit être supérieur ou égal à 0") @DecimalMax(value = "100.0", message = "Le taux de couverture doit être inférieur ou égal à 100") BigDecimal tauxCouverture,

        Integer delaiContractuel,

        @NotNull(message = "Au moins un centre de santé doit être sélectionné") @Size(min = 1, message = "Au moins un centre de santé doit être sélectionné") List<UUID> centresSanteIds) {
}
