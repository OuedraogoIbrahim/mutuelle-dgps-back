package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Requête pour générer un bordereau
 * 
 * Si mutuelleId est fourni : génère un bordereau pour cette mutuelle uniquement
 * Si mutuelleId est null : génère des bordereaux pour toutes les mutuelles
 * ayant des actes sur la période
 */
public record BordereauRequest(
                UUID mutuelleId, // OPTIONNEL - si null, génération pour toutes les mutuelles

                @NotNull(message = "La date de début est obligatoire") LocalDate dateDebut,

                @NotNull(message = "La date de fin est obligatoire") LocalDate dateFin) {
}
