package com.example.gestionmutuelles.Entity;

import com.example.gestionmutuelles.Enum.StatutBordereauInterMutualite;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Entité représentant un bordereau inter-mutuelle
 * Regroupe les actes médicaux fournis par une mutuelle à des bénéficiaires
 * d'une autre
 * et facilite le processus de remboursement
 */
@Entity
@Table(name = "bordereaux_intermutualie", indexes = {
        @Index(name = "idx_bordereau_inter_creanciere", columnList = "mutuelle_creanciere_id"),
        @Index(name = "idx_bordereau_inter_debitrice", columnList = "mutuelle_debitrice_id"),
        @Index(name = "idx_bordereau_inter_date", columnList = "date_creation"),
        @Index(name = "idx_bordereau_inter_statut", columnList = "statut")
})
public class BordereauInterMutualite {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "mutuelle_creanciere_id", nullable = false, foreignKey = @ForeignKey(name = "fk_bordereau_inter_creanciere"))
    private Mutuelle mutuelleCreanciere; // Mutuelle qui a avancé les frais (créancière)

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "mutuelle_debitrice_id", nullable = false, foreignKey = @ForeignKey(name = "fk_bordereau_inter_debitrice"))
    private Mutuelle mutuelleDébitrice; // Mutuelle qui doit rembourser (débitrice)

    @Column(name = "date_creation", nullable = false)
    private LocalDate dateCreation; // Date de création du bordereau

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut; // Date de début de la période couverte

    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin; // Date de fin de la période couverte

    @Column(name = "montant_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal montantTotal; // Somme totale des actes

    @Column(name = "nombre_actes", nullable = false)
    private Integer nombreActes; // Nombre d'actes enregistrés

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 50)
    private StatutBordereauInterMutualite statut; // BROUILLON, SOUMIS, ENVOYE, VALIDE, REJETE, PARTIELLEMENT_PAYE,
                                                  // REMBOURSE

    @Column(name = "reference", length = 50, unique = true)
    private String reference; // Référence unique du bordereau

    @Column(name = "montant_paye", nullable = false, precision = 12, scale = 2)
    private BigDecimal montantPaye = BigDecimal.ZERO; // Montant déjà payé

    @Column(name = "motif_rejet", length = 500)
    private String motifRejet; // Motif du rejet si applicable

    @Column(name = "date_remboursement_demande")
    private LocalDate dateRemboursementEffectue; // Date du remboursement effectif

    @Column(name = "reference_remboursement", length = 100)
    private String referenceRemboursement; // Référence bancaire ou interne du remboursement

    @Column(name = "observations", length = 500)
    private String observations; // Commentaires supplémentaires

    @OneToMany(mappedBy = "bordereau", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonIgnore
    private java.util.List<LigneBordereauInterMutualite> lignes = new java.util.ArrayList<>();

    @OneToMany(mappedBy = "bordereau", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnore
    private java.util.List<PaiementBordereauInterMutualite> paiements = new java.util.ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    // Constructeurs
    public BordereauInterMutualite() {
    }

    public BordereauInterMutualite(Mutuelle mutuelleCreanciere, Mutuelle mutuelleDébitrice,
            LocalDate dateCreation) {
        this.mutuelleCreanciere = mutuelleCreanciere;
        this.mutuelleDébitrice = mutuelleDébitrice;
        this.dateCreation = dateCreation;
        this.montantTotal = BigDecimal.ZERO;
        this.nombreActes = 0;
        this.statut = StatutBordereauInterMutualite.BROUILLON;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
        if (statut == null) {
            statut = StatutBordereauInterMutualite.BROUILLON;
        }
        if (montantTotal == null) {
            montantTotal = BigDecimal.ZERO;
        }
        if (nombreActes == null) {
            nombreActes = 0;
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

    public Mutuelle getMutuelleCreanciere() {
        return mutuelleCreanciere;
    }

    public void setMutuelleCreanciere(Mutuelle mutuelleCreanciere) {
        this.mutuelleCreanciere = mutuelleCreanciere;
    }

    public UUID getMutuelleCreanciereId() {
        return mutuelleCreanciere != null ? mutuelleCreanciere.getId() : null;
    }

    public Mutuelle getMutuelleDébitrice() {
        return mutuelleDébitrice;
    }

    public void setMutuelleDébitrice(Mutuelle mutuelleDébitrice) {
        this.mutuelleDébitrice = mutuelleDébitrice;
    }

    public UUID getMutuelleDebtriceId() {
        return mutuelleDébitrice != null ? mutuelleDébitrice.getId() : null;
    }

    public LocalDate getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = dateCreation;
    }

    public BigDecimal getMontantTotal() {
        return montantTotal;
    }

    public void setMontantTotal(BigDecimal montantTotal) {
        this.montantTotal = montantTotal;
    }

    public Integer getNombreActes() {
        return nombreActes;
    }

    public void setNombreActes(Integer nombreActes) {
        this.nombreActes = nombreActes;
    }

    public StatutBordereauInterMutualite getStatut() {
        return statut;
    }

    public void setStatut(StatutBordereauInterMutualite statut) {
        this.statut = statut;
    }

    public LocalDate getDateRemboursementEffectueProp() {
        return dateRemboursementEffectue;
    }

    public void setDateRemboursementEffectueProp(LocalDate dateRemboursementEffectue) {
        this.dateRemboursementEffectue = dateRemboursementEffectue;
    }

    public LocalDate getDateRemboursementEffectue() {
        return dateRemboursementEffectue;
    }

    public void setDateRemboursementEffectue(LocalDate dateRemboursementEffectue) {
        this.dateRemboursementEffectue = dateRemboursementEffectue;
    }

    public String getReferenceRemboursement() {
        return referenceRemboursement;
    }

    public void setReferenceRemboursement(String referenceRemboursement) {
        this.referenceRemboursement = referenceRemboursement;
    }

    public String getObservations() {
        return observations;
    }

    public void setObservations(String observations) {
        this.observations = observations;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public BigDecimal getMontantPaye() {
        return montantPaye != null ? montantPaye : BigDecimal.ZERO;
    }

    public void setMontantPaye(BigDecimal montantPaye) {
        this.montantPaye = montantPaye;
    }

    public String getMotifRejet() {
        return motifRejet;
    }

    public void setMotifRejet(String motifRejet) {
        this.motifRejet = motifRejet;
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

    public java.util.List<LigneBordereauInterMutualite> getLignes() {
        return lignes;
    }

    public void setLignes(java.util.List<LigneBordereauInterMutualite> lignes) {
        this.lignes = lignes;
    }

    public void addLigne(LigneBordereauInterMutualite ligne) {
        this.lignes.add(ligne);
    }

    public java.util.List<PaiementBordereauInterMutualite> getPaiements() {
        return paiements;
    }

    public void setPaiements(java.util.List<PaiementBordereauInterMutualite> paiements) {
        this.paiements = paiements;
    }

    public void addPaiement(PaiementBordereauInterMutualite paiement) {
        this.paiements.add(paiement);
    }
}
