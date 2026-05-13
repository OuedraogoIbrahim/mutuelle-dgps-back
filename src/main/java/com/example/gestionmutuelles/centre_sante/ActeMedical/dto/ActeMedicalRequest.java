package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * DTO de requête pour créer un acte médical
 */
public record ActeMedicalRequest(
                @NotNull(message = "La date de l'acte est obligatoire") LocalDate dateActe,

                @NotNull(message = "Le bénéficiaire est obligatoire") UUID beneficiaireId,

                @NotEmpty(message = "Au moins une ligne d'acte médical est requise") @Valid List<LigneActeMedicalRequest> lignes,

                UUID mutuelleViaInterMutuelleId, // Optionnel: si présent, l'acte est inter-mutuelle (côté centre)

                UUID mutuellePrestaireId, // Optionnel: si présent, l'acte est inter-mutuelle (côté mutuelle)

                Boolean payeParBeneficiaire) { // Optionnel: si true, l'acte est payé entièrement par le bénéficiaire
}
