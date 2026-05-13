package com.example.gestionmutuelles.centre_sante.ActeMedical.Entity;

import com.example.gestionmutuelles.Entity.CentreSante;
import com.example.gestionmutuelles.Entity.Mutuelle;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutBordereau;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Entité représentant un bordereau de remboursement
 * Regroupe les actes médicaux d'une mutuelle sur une période donnée
 */
@Entity
@Table(name = "bordereau")
public class Bordereau {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "reference", nullable = false, unique = true, length = 50)
    private String reference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "centre_sante_id", nullable = false)
    private CentreSante centreSante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mutuelle_id", nullable = false)
    private Mutuelle mutuelle;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutBordereau statut = StatutBordereau.BROUILLON;

    @Column(name = "nombre_actes", nullable = false)
    private Integer nombreActes = 0;

    @Column(name = "montant_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal montantTotal = BigDecimal.ZERO;

    @OneToMany(mappedBy = "bordereau", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LigneBordereau> lignes = new ArrayList<>();

    @OneToMany(mappedBy = "bordereau", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PaiementBordereau> paiements = new ArrayList<>();

    @Column(name = "montant_paye", nullable = false, precision = 12, scale = 2)
    private BigDecimal montantPaye = BigDecimal.ZERO;

    @Column(name = "date_envoi")
    private LocalDateTime dateEnvoi;

    @Column(name = "date_validation")
    private LocalDateTime dateValidation;

    @Column(name = "date_rejet")
    private LocalDateTime dateRejet;

    @Column(name = "motif_rejet", length = 500)
    private String motifRejet;

    @Column(name = "date_remboursement")
    private LocalDateTime dateRemboursement;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructeurs
    public Bordereau() {
    }

    // Getters et Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public CentreSante getCentreSante() {
        return centreSante;
    }

    public void setCentreSante(CentreSante centreSante) {
        this.centreSante = centreSante;
    }

    public Mutuelle getMutuelle() {
        return mutuelle;
    }

    public void setMutuelle(Mutuelle mutuelle) {
        this.mutuelle = mutuelle;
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

    public StatutBordereau getStatut() {
        return statut;
    }

    public void setStatut(StatutBordereau statut) {
        this.statut = statut;
    }

    public Integer getNombreActes() {
        return nombreActes;
    }

    public void setNombreActes(Integer nombreActes) {
        this.nombreActes = nombreActes;
    }

    public BigDecimal getMontantTotal() {
        return montantTotal;
    }

    public void setMontantTotal(BigDecimal montantTotal) {
        this.montantTotal = montantTotal;
    }

    public List<LigneBordereau> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneBordereau> lignes) {
        this.lignes = lignes;
    }

    public void addLigne(LigneBordereau ligne) {
        lignes.add(ligne);
        ligne.setBordereau(this);
    }

    public void removeLigne(LigneBordereau ligne) {
        lignes.remove(ligne);
        ligne.setBordereau(null);
    }

    public List<PaiementBordereau> getPaiements() {
        return paiements;
    }

    public void setPaiements(List<PaiementBordereau> paiements) {
        this.paiements = paiements;
    }

    public void addPaiement(PaiementBordereau paiement) {
        paiements.add(paiement);
        paiement.setBordereau(this);
    }

    public BigDecimal getMontantPaye() {
        return montantPaye;
    }

    public void setMontantPaye(BigDecimal montantPaye) {
        this.montantPaye = montantPaye;
    }

    public BigDecimal getMontantRestant() {
        return montantTotal.subtract(montantPaye);
    }

    public LocalDateTime getDateEnvoi() {
        return dateEnvoi;
    }

    public void setDateEnvoi(LocalDateTime dateEnvoi) {
        this.dateEnvoi = dateEnvoi;
    }

    public LocalDateTime getDateValidation() {
        return dateValidation;
    }

    public void setDateValidation(LocalDateTime dateValidation) {
        this.dateValidation = dateValidation;
    }

    public LocalDateTime getDateRejet() {
        return dateRejet;
    }

    public void setDateRejet(LocalDateTime dateRejet) {
        this.dateRejet = dateRejet;
    }

    public String getMotifRejet() {
        return motifRejet;
    }

    public void setMotifRejet(String motifRejet) {
        this.motifRejet = motifRejet;
    }

    public LocalDateTime getDateRemboursement() {
        return dateRemboursement;
    }

    public void setDateRemboursement(LocalDateTime dateRemboursement) {
        this.dateRemboursement = dateRemboursement;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
