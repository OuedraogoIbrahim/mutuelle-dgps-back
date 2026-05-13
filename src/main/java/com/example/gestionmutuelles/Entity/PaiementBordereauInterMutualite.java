package com.example.gestionmutuelles.Entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Paiement d'un bordereau inter-mutuelle
 * Enregistre les remboursements effectués par la mutuelle débitrice
 */
@Entity
@Table(name = "paiement_bordereau_inter_mutualite")
public class PaiementBordereauInterMutualite {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bordereau_id", nullable = false)
    private BordereauInterMutualite bordereau;

    @Column(name = "montant", nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    @Column(name = "date_paiement", nullable = false)
    private LocalDateTime datePaiement;

    @Column(name = "reference_paiement", length = 100)
    private String referencePaiement;

    @Column(name = "mode_paiement", length = 50)
    private String modePaiement; // VIREMENT, CHEQUE, etc.

    @Column(name = "observations", length = 500)
    private String observations;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (datePaiement == null) {
            datePaiement = LocalDateTime.now();
        }
    }

    // Constructeurs
    public PaiementBordereauInterMutualite() {
    }

    public PaiementBordereauInterMutualite(BordereauInterMutualite bordereau, BigDecimal montant) {
        this.bordereau = bordereau;
        this.montant = montant;
        this.datePaiement = LocalDateTime.now();
    }

    // Getters et Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public BordereauInterMutualite getBordereau() {
        return bordereau;
    }

    public void setBordereau(BordereauInterMutualite bordereau) {
        this.bordereau = bordereau;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public LocalDateTime getDatePaiement() {
        return datePaiement;
    }

    public void setDatePaiement(LocalDateTime datePaiement) {
        this.datePaiement = datePaiement;
    }

    public String getReferencePaiement() {
        return referencePaiement;
    }

    public void setReferencePaiement(String referencePaiement) {
        this.referencePaiement = referencePaiement;
    }

    public String getModePaiement() {
        return modePaiement;
    }

    public void setModePaiement(String modePaiement) {
        this.modePaiement = modePaiement;
    }

    public String getObservations() {
        return observations;
    }

    public void setObservations(String observations) {
        this.observations = observations;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
