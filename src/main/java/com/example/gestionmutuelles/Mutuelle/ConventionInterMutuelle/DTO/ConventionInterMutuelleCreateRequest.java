package com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.DTO;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * DTO pour créer des conventions inter-mutuelles en batch
 */
public class ConventionInterMutuelleCreateRequest {

    private List<UUID> mutuelleIds; // Liste des mutuelles avec laquelle signer une convention
    private LocalDate dateSignature; // Date de signature

    // Constructeurs
    public ConventionInterMutuelleCreateRequest() {
    }

    public ConventionInterMutuelleCreateRequest(List<UUID> mutuelleIds, LocalDate dateSignature) {
        this.mutuelleIds = mutuelleIds;
        this.dateSignature = dateSignature;
    }

    // Getters & Setters
    public List<UUID> getMutuelleIds() {
        return mutuelleIds;
    }

    public void setMutuelleIds(List<UUID> mutuelleIds) {
        this.mutuelleIds = mutuelleIds;
    }

    public LocalDate getDateSignature() {
        return dateSignature;
    }

    public void setDateSignature(LocalDate dateSignature) {
        this.dateSignature = dateSignature;
    }
}
