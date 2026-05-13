package com.example.gestionmutuelles.Entity;

import com.example.gestionmutuelles.Enum.StatutConvention;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Entité représentant une convention entre deux mutuelles
 * Permet aux bénéficiaires d'une mutuelle d'accéder aux services d'une mutuelle
 * partenaire
 */
@Entity
@Table(name = "inter_mutualite", indexes = {
        @Index(name = "idx_inter_mutualite_mutuelle1", columnList = "mutuelle_id_1"),
        @Index(name = "idx_inter_mutualite_mutuelle2", columnList = "mutuelle_id_2"),
        @Index(name = "idx_inter_mutualite_statut", columnList = "statut")
})
public class InterMutualite {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mutuelle_id_1", nullable = false, foreignKey = @ForeignKey(name = "fk_inter_mutualite_mutuelle1"))
    private Mutuelle mutuelle1; // Première mutuelle

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mutuelle_id_2", nullable = false, foreignKey = @ForeignKey(name = "fk_inter_mutualite_mutuelle2"))
    private Mutuelle mutuelle2; // Deuxième mutuelle

    @Column(name = "date_signature", nullable = false)
    private LocalDate dateSignature; // Date de signature de la convention

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 50)
    private StatutConvention statut; // ACTIVE, INACTIVE

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    // Constructeurs
    public InterMutualite() {
    }

    public InterMutualite(Mutuelle mutuelle1, Mutuelle mutuelle2, LocalDate dateSignature) {
        this.mutuelle1 = mutuelle1;
        this.mutuelle2 = mutuelle2;
        this.dateSignature = dateSignature;
        this.statut = StatutConvention.ACTIVE;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
        if (statut == null) {
            statut = StatutConvention.ACTIVE;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    // Getters & Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Mutuelle getMutuelle1() {
        return mutuelle1;
    }

    public void setMutuelle1(Mutuelle mutuelle1) {
        this.mutuelle1 = mutuelle1;
    }

    public UUID getMutuelleId1() {
        return mutuelle1 != null ? mutuelle1.getId() : null;
    }

    public Mutuelle getMutuelle2() {
        return mutuelle2;
    }

    public void setMutuelle2(Mutuelle mutuelle2) {
        this.mutuelle2 = mutuelle2;
    }

    public UUID getMutuelleId2() {
        return mutuelle2 != null ? mutuelle2.getId() : null;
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
