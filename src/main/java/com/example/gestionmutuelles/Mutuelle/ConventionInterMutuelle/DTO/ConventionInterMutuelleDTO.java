package com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.DTO;

import com.example.gestionmutuelles.Enum.StatutConvention;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO pour la réponse d'une convention inter-mutuelle
 * Inclut le flag canModify pour le front
 */
public class ConventionInterMutuelleDTO {

    private UUID id;
    private UUID mutuelle1Id;
    private String mutuelle1Nom;
    private UUID mutuelle2Id;
    private String mutuelle2Nom;
    private LocalDate dateSignature;
    private StatutConvention statut;
    private boolean canModify; // True si l'utilisateur courant est le créateur
    private UUID createurId; // ID de la mutuelle qui a créé
    private Instant createdAt;
    private Instant updatedAt;

    // Constructeurs
    public ConventionInterMutuelleDTO() {
    }

    public ConventionInterMutuelleDTO(UUID id, UUID mutuelle1Id, String mutuelle1Nom,
            UUID mutuelle2Id, String mutuelle2Nom,
            LocalDate dateSignature, StatutConvention statut,
            UUID createurId, boolean canModify,
            Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.mutuelle1Id = mutuelle1Id;
        this.mutuelle1Nom = mutuelle1Nom;
        this.mutuelle2Id = mutuelle2Id;
        this.mutuelle2Nom = mutuelle2Nom;
        this.dateSignature = dateSignature;
        this.statut = statut;
        this.createurId = createurId;
        this.canModify = canModify;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters & Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getMutuelle1Id() {
        return mutuelle1Id;
    }

    public void setMutuelle1Id(UUID mutuelle1Id) {
        this.mutuelle1Id = mutuelle1Id;
    }

    public String getMutuelle1Nom() {
        return mutuelle1Nom;
    }

    public void setMutuelle1Nom(String mutuelle1Nom) {
        this.mutuelle1Nom = mutuelle1Nom;
    }

    public UUID getMutuelle2Id() {
        return mutuelle2Id;
    }

    public void setMutuelle2Id(UUID mutuelle2Id) {
        this.mutuelle2Id = mutuelle2Id;
    }

    public String getMutuelle2Nom() {
        return mutuelle2Nom;
    }

    public void setMutuelle2Nom(String mutuelle2Nom) {
        this.mutuelle2Nom = mutuelle2Nom;
    }

    public LocalDate getDateSignature() {
        return dateSignature;
    }

    public void setDateSignature(LocalDate dateSignature) {
        this.dateSignature = dateSignature;
    }

    public StatutConvention getStatut() {
        return statut;
    }

    public void setStatut(StatutConvention statut) {
        this.statut = statut;
    }

    public boolean isCanModify() {
        return canModify;
    }

    public void setCanModify(boolean canModify) {
        this.canModify = canModify;
    }

    public UUID getCreateurId() {
        return createurId;
    }

    public void setCreateurId(UUID createurId) {
        this.createurId = createurId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
