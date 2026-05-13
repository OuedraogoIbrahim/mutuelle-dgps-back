package com.example.gestionmutuelles.Entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entité de liaison entre Convention et CentreSante (Many-to-Many)
 */
@Entity
@Table(name = "convention_centre_sante", uniqueConstraints = @UniqueConstraint(columnNames = { "convention_id",
        "centre_sante_id" }), indexes = {
                @Index(name = "idx_convention_centre_convention", columnList = "convention_id"),
                @Index(name = "idx_convention_centre_centre", columnList = "centre_sante_id")
        })
public class ConventionCentreSante {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "convention_id", nullable = false)
    private Convention convention;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "centre_sante_id", nullable = false)
    private CentreSante centreSante;

    @CreationTimestamp
    @Column(name = "date_association", nullable = false, updatable = false)
    private LocalDateTime dateAssociation;

    // Constructeurs
    public ConventionCentreSante() {
    }

    public ConventionCentreSante(Convention convention, CentreSante centreSante) {
        this.convention = convention;
        this.centreSante = centreSante;
    }

    // Getters et Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Convention getConvention() {
        return convention;
    }

    public void setConvention(Convention convention) {
        this.convention = convention;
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
