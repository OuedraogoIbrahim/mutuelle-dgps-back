package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * DTO de requête pour créer un bordereau inter-mutuelle
 */
public record BordereauInterMutuelleRequest(
        @NotNull(message = "La date de début est obligatoire") LocalDate dateDebut,
        @NotNull(message = "La date de fin est obligatoire") LocalDate dateFin) {
}
