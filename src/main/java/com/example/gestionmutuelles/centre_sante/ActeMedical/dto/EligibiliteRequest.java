package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

/**
 * DTO pour vérifier l'éligibilité d'un bénéficiaire
 * 
 * Champs:
 * - identifiantBeneficiaire: obligatoire, UUID ou matricule du bénéficiaire
 * - mutuellePrestaireId: optionnel, UUID de la mutuelle prestataire si c'est un
 * acte inter-mutuelle
 * (pour vérifier convention intermutuelle avec la mutuelle prestataire)
 */
public record EligibiliteRequest(
                @NotBlank(message = "L'identifiant du bénéficiaire est obligatoire") String identifiantBeneficiaire,
                UUID mutuellePrestaireId) {
}
