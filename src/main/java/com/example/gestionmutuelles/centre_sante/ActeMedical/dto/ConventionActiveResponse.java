package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO de réponse pour la convention active
 */
public record ConventionActiveResponse(
                UUID id,
                String reference,
                LocalDate dateDebut,
                BigDecimal tauxCouverture) {
}
