package com.example.gestionmutuelles.Entity;

import com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutActeMedical;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.LigneActeMedicalInterMutualite;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Entité représentant un acte médical dans un contexte inter-mutuelle
 * Enregistre les soins fournis par une mutuelle A à un bénéficiaire de la
 * mutuelle B
 */
@Entity
@Table(name = "actes_medicaux_intermutualie", indexes = {
        @Index(name = "idx_acte_inter_beneficiaire", columnList = "beneficiaire_id"),
        @Index(name = "idx_acte_inter_mutuelle_beneficiaire", columnList = "mutuelle_beneficiaire_id"),
        @Index(name = "idx_acte_inter_mutuelle_prestataire", columnList = "mutuelle_prestataire_id"),
        @Index(name = "idx_acte_inter_centre", columnList = "centre_sante_id"),
        @Index(name = "idx_acte_inter_convention", columnList = "convention_id"),
        @Index(name = "idx_acte_inter_date", columnList = "date_acte"),
        @Index(name = "idx_acte_inter_statut", columnList = "statut")
})
public class ActeMedicalInterMutualite {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "beneficiaire_id", nullable = false)
    private UUID beneficiaireId; // Référence au bénéficiaire

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mutuelle_beneficiaire_id", nullable = false, foreignKey = @ForeignKey(name = "fk_acte_inter_mutuelle_beneficiaire"))
    private Mutuelle mutuelleBeneficiaire; // Mutuelle du bénéficiaire

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mutuelle_prestataire_id", nullable = false, foreignKey = @ForeignKey(name = "fk_acte_inter_mutuelle_prestataire"))
    private Mutuelle mutuellePrestataire; // Mutuelle qui fournit le service

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "centre_sante_id", nullable = false, foreignKey = @ForeignKey(name = "fk_acte_inter_centre"))
    private CentreSante centreSante; // Centre de santé où l'acte a été effectué

    @Column(name = "date_acte", nullable = false)
    private LocalDate dateActe; // Date de l'acte médical

    @Column(name = "montant", nullable = false, precision = 12, scale = 2)
    private BigDecimal montant; // Montant de l'acte

    @Column(name = "part_mutuelle", nullable = false, precision = 10, scale = 2)
    private BigDecimal partMutuelle = BigDecimal.ZERO; // Part à charge de la mutuelle

    @Column(name = "part_beneficiaire", nullable = false, precision = 10, scale = 2)
    private BigDecimal partBeneficiaire = BigDecimal.ZERO; // Part à charge du bénéficiaire

    @Column(name = "description", length = 500)
    private String description; // Description de l'acte ou diagnostic

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 50)
    private StatutActeMedical statut; // EN_ATTENTE, VALIDE, REJETE, REMBOURSE

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "convention_id", nullable = false, foreignKey = @ForeignKey(name = "fk_acte_inter_convention"))
    @JsonIgnore // Éviter la boucle infinie lors de la sérialisation
    private InterMutualite convention; // Référence à la convention

    @Column(name = "reference_externe", length = 100)
    private String referenceExterne; // Référence externe (numéro d'ordonnance, etc.)

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @OneToMany(mappedBy = "acteMedicalInterMutualite", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnore // Éviter les boucles infinies lors de la sérialisation
    private List<LigneActeMedicalInterMutualite> lignes = new ArrayList<>();

    // Constructeurs
    public ActeMedicalInterMutualite() {
    }

    public ActeMedicalInterMutualite(UUID beneficiaireId, Mutuelle mutuelleBeneficiaire,
            Mutuelle mutuellePrestataire, CentreSante centreSante,
            LocalDate dateActe, BigDecimal montant, InterMutualite convention) {
        this.beneficiaireId = beneficiaireId;
        this.mutuelleBeneficiaire = mutuelleBeneficiaire;
        this.mutuellePrestataire = mutuellePrestataire;
        this.centreSante = centreSante;
        this.dateActe = dateActe;
        this.montant = montant;
        this.convention = convention;
        this.statut = StatutActeMedical.EN_ATTENTE;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
        if (statut == null) {
            statut = StatutActeMedical.EN_ATTENTE;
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

    public UUID getBeneficiaireId() {
        return beneficiaireId;
    }

    public void setBeneficiaireId(UUID beneficiaireId) {
        this.beneficiaireId = beneficiaireId;
    }

    public UUID getMutuelleBeneficiaireId() {
        return mutuelleBeneficiaire != null ? mutuelleBeneficiaire.getId() : null;
    }

    public Mutuelle getMutuelleBeneficiaire() {
        return mutuelleBeneficiaire;
    }

    public void setMutuelleBeneficiaire(Mutuelle mutuelleBeneficiaire) {
        this.mutuelleBeneficiaire = mutuelleBeneficiaire;
    }

    public Mutuelle getMutuellePrestataire() {
        return mutuellePrestataire;
    }

    public void setMutuellePrestataire(Mutuelle mutuellePrestataire) {
        this.mutuellePrestataire = mutuellePrestataire;
    }

    public UUID getMutuellePrestaireId() {
        return mutuellePrestataire != null ? mutuellePrestataire.getId() : null;
    }

    public CentreSante getCentreSante() {
        return centreSante;
    }

    public void setCentreSante(CentreSante centreSante) {
        this.centreSante = centreSante;
    }

    public UUID getCentreSanteId() {
        return centreSante != null ? centreSante.getId() : null;
    }

    public LocalDate getDateActe() {
        return dateActe;
    }

    public void setDateActe(LocalDate dateActe) {
        this.dateActe = dateActe;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public BigDecimal getPartMutuelle() {
        return partMutuelle;
    }

    public void setPartMutuelle(BigDecimal partMutuelle) {
        this.partMutuelle = partMutuelle;
    }

    public BigDecimal getPartBeneficiaire() {
        return partBeneficiaire;
    }

    public void setPartBeneficiaire(BigDecimal partBeneficiaire) {
        this.partBeneficiaire = partBeneficiaire;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public StatutActeMedical getStatut() {
        return statut;
    }

    public void setStatut(StatutActeMedical statut) {
        this.statut = statut;
    }

    public InterMutualite getConvention() {
        return convention;
    }

    public void setConvention(InterMutualite convention) {
        this.convention = convention;
    }

    public UUID getConventionId() {
        return convention != null ? convention.getId() : null;
    }

    public String getReferenceExterne() {
        return referenceExterne;
    }

    public void setReferenceExterne(String referenceExterne) {
        this.referenceExterne = referenceExterne;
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

    public List<LigneActeMedicalInterMutualite> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneActeMedicalInterMutualite> lignes) {
        this.lignes = lignes;
    }

    public void addLigne(LigneActeMedicalInterMutualite ligne) {
        lignes.add(ligne);
        ligne.setActeMedicalInterMutualite(this);
    }

    public void removeLigne(LigneActeMedicalInterMutualite ligne) {
        lignes.remove(ligne);
        ligne.setActeMedicalInterMutualite(null);
    }
}
