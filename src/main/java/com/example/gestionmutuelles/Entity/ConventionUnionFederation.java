package com.example.gestionmutuelles.Entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entité de liaison entre ConventionUnion et Federation (Many-to-Many)
 */
@Entity
@Table(name = "convention_union_federation", uniqueConstraints = @UniqueConstraint(columnNames = {
        "convention_union_id",
        "federation_id" }), indexes = {
                @Index(name = "idx_convention_union_federation_convention", columnList = "convention_union_id"),
                @Index(name = "idx_convention_union_federation_federation", columnList = "federation_id")
        })
public class ConventionUnionFederation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "convention_union_id", nullable = false)
    private ConventionUnion conventionUnion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "federation_id", nullable = false)
    private Federation federation;

    @CreationTimestamp
    @Column(name = "date_association", nullable = false, updatable = false)
    private LocalDateTime dateAssociation;

    // Constructeurs
    public ConventionUnionFederation() {
    }

    public ConventionUnionFederation(ConventionUnion conventionUnion, Federation federation) {
        this.conventionUnion = conventionUnion;
        this.federation = federation;
    }

    // Getters et Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public ConventionUnion getConventionUnion() {
        return conventionUnion;
    }

    public void setConventionUnion(ConventionUnion conventionUnion) {
        this.conventionUnion = conventionUnion;
    }

    public Federation getFederation() {
        return federation;
    }

    public void setFederation(Federation federation) {
        this.federation = federation;
    }

    public LocalDateTime getDateAssociation() {
        return dateAssociation;
    }

    public void setDateAssociation(LocalDateTime dateAssociation) {
        this.dateAssociation = dateAssociation;
    }
}
