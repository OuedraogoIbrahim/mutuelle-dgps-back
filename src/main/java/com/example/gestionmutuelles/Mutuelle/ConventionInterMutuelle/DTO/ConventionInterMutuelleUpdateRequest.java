package com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.DTO;

import java.time.LocalDate;

/**
 * DTO pour modifier une convention inter-mutuelle
 */
public class ConventionInterMutuelleUpdateRequest {

    private LocalDate dateSignature; // Date de signature

    // Constructeurs
    public ConventionInterMutuelleUpdateRequest() {
    }

    public ConventionInterMutuelleUpdateRequest(LocalDate dateSignature) {
        this.dateSignature = dateSignature;
    }

    // Getters & Setters
    public LocalDate getDateSignature() {
        return dateSignature;
    }

    public void setDateSignature(LocalDate dateSignature) {
        this.dateSignature = dateSignature;
    }
}
