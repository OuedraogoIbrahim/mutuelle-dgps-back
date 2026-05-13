package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO pour la requête de rejet d'un bordereau
 */
public record RejetBordereauRequest(
        @NotBlank(message = "Le motif de rejet est obligatoire") String motifRejet) {
}
