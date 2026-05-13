package com.example.gestionmutuelles.Entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Ligne de détail d'un bordereau inter-mutuelle
 * Représente un acte médical inter-mutuelle facturé
 */
@Entity
@Table(name = "ligne_bordereau_inter_mutualite")
public class LigneBordereauInterMutualite {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bordereau_id", nullable = false)
    private BordereauInterMutualite bordereau;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "acte_id", nullable = false)
    private ActeMedicalInterMutualite acte;

    @Column(name = "montant", nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    @Column(name = "description", length = 255)
    private String description;

    // Constructeurs
    public LigneBordereauInterMutualite() {
    }

    public LigneBordereauInterMutualite(BordereauInterMutualite bordereau, ActeMedicalInterMutualite acte,
            BigDecimal montant) {
        this.bordereau = bordereau;
        this.acte = acte;
        this.montant = montant;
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

    public ActeMedicalInterMutualite getActe() {
        return acte;
    }

    public void setActe(ActeMedicalInterMutualite acte) {
        this.acte = acte;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
