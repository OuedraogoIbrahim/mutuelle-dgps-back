package com.example.gestionmutuelles.Mutuelle.ActeMedical.dto;

import com.example.gestionmutuelles.centre_sante.ActeMedical.dto.LigneActeMedicalRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record MutuelleActeMedicalRequest(
        @NotNull LocalDate dateActe,
        @NotNull UUID beneficiaireId,
        @Valid @NotNull List<LigneActeMedicalRequest> lignes,
        UUID mutuellePrestaireId) {
}
