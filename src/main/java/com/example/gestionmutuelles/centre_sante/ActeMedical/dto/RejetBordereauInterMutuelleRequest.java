package com.example.gestionmutuelles.centre_sante.ActeMedical.dto;

import jakarta.validation.constraints.NotBlank;

public record RejetBordereauInterMutuelleRequest(
        @NotBlank(message = "Le motif du rejet est obligatoire") String motifRejet) {
}
