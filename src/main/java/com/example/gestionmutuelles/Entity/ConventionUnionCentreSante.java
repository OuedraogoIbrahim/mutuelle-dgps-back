package com.example.gestionmutuelles.Entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entité de liaison entre ConventionUnion et CentreSante (Many-to-Many)
 */
@Entity
@Table(name = "convention_union_centre_sante", uniqueConstraints = @UniqueConstraint(columnNames = {
        "convention_union_id",
        "centre_sante_id" }), indexes = {
                @Index(name = "idx_convention_union_centre_convention", columnList = "convention_union_id"),
                @Index(name = "idx_convention_union_centre_centre", columnList = "centre_sante_id")
        })
public class ConventionUnionCentreSante {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "convention_union_id", nullable = false)
    private ConventionUnion conventionUnion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "centre_sante_id", nullable = false)
    private CentreSante centreSante;

    @CreationTimestamp
    @Column(name = "date_association", nullable = false, updatable = false)
    private LocalDateTime dateAssociation;

    // Constructeurs
    public ConventionUnionCentreSante() {
    }

    public ConventionUnionCentreSante(ConventionUnion conventionUnion, CentreSante centreSante) {
        this.conventionUnion = conventionUnion;
        this.centreSante = centreSante;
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

    public CentreSante getCentreSante() {
        return centreSante;
    }

    public void setCentreSante(CentreSante centreSante) {
        this.centreSante = centreSante;
    }

    public LocalDateTime getDateAssociation() {
        return dateAssociation;
    }

    public void setDateAssociation(LocalDateTime dateAssociation) {
        this.dateAssociation = dateAssociation;
    }
}
