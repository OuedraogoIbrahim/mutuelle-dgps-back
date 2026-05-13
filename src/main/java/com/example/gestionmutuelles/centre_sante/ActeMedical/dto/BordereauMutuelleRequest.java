package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Requête pour générer un bordereau côté mutuelle
 * Le mutuelleId est extrait du JWT et n'est pas requis dans la requête
 * Si centreSanteId est null, génère des bordereaux pour tous les centres de
 * santé
 */
public record BordereauMutuelleRequest(
                UUID centreSanteId, // OPTIONNEL - si null, génération pour tous les centres de santé

                @NotNull(message = "La date de début est obligatoire") LocalDate dateDebut,

                @NotNull(message = "La date de fin est obligatoire") LocalDate dateFin) {
}
