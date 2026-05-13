package com.example.gestionmutuelles.Entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entité de liaison entre Mutuelle et CentreSante (Many-to-Many)
 */
@Entity
@Table(name = "mutuelle_centre_sante", uniqueConstraints = @UniqueConstraint(columnNames = { "mutuelle_id",
        "centre_sante_id" }), indexes = {
                @Index(name = "idx_mutuelle_centre_mutuelle", columnList = "mutuelle_id"),
                @Index(name = "idx_mutuelle_centre_centre", columnList = "centre_sante_id")
        })
public class MutuelleCentreSante {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mutuelle_id", nullable = false)
    private Mutuelle mutuelle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "centre_sante_id", nullable = false)
    private CentreSante centreSante;

    @CreationTimestamp
    @Column(name = "date_association", nullable = false, updatable = false)
    private LocalDateTime dateAssociation;

    public MutuelleCentreSante() {
    }

    public MutuelleCentreSante(Mutuelle mutuelle, CentreSante centreSante) {
        this.mutuelle = mutuelle;
        this.centreSante = centreSante;
    }

    // Getters et Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Mutuelle getMutuelle() {
        return mutuelle;
    }

    public void setMutuelle(Mutuelle mutuelle) {
        this.mutuelle = mutuelle;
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
