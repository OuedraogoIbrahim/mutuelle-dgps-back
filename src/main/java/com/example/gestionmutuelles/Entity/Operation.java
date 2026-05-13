package com.example.gestionmutuelles.Entity;

import com.example.gestionmutuelles.Enum.SensOperation;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Entité représentant une opération comptable (journal)
 * Enregistre chaque transaction (recette ou dépense)
 */
@Entity
@Table(name = "operations", indexes = {
        @Index(name = "idx_operation_mutuelle", columnList = "mutuelle_id"),
        @Index(name = "idx_operation_date", columnList = "date_operation"),
        @Index(name = "idx_operation_nature", columnList = "nature_id"),
        @Index(name = "idx_operation_sens", columnList = "sens")
})
public class Operation {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "mutuelle_id", nullable = false)
    private UUID mutuelleId; // Référence à la mutuelle (sans relation JPA)

    @Column(name = "date_operation", nullable = false)
    private LocalDate dateOperation;

    @Column(name = "libelle", nullable = false, length = 255)
    private String libelle; // Description de l'opération

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "nature_id", nullable = false)
    private NatureOperation nature; // Référence à la nature d'opération

    @Column(name = "montant", nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    @Enumerated(EnumType.STRING)
    @Column(name = "sens", nullable = false, length = 20)
    private SensOperation sens; // RECETTE ou DEPENSE (copie depuis nature pour perf)

    @Column(name = "code_comptable", unique = true, length = 50)
    private String codeComptable; // Code auto-généré par le système (ex: OP-20260328-001)

    @Column(name = "reference_externe", length = 100)
    private String referenceExterne; // Numéro de pièce justificative (facture, etc.)

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // ============ Lifecycle ============

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
        // Le sens est déterminé par la nature
        if (nature != null) {
            this.sens = nature.getSens();
        }
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    // ============ Constructeurs ============

    public Operation() {
    }

    public Operation(UUID mutuelleId, LocalDate dateOperation, String libelle,
            NatureOperation nature, BigDecimal montant) {
        this.mutuelleId = mutuelleId;
        this.dateOperation = dateOperation;
        this.libelle = libelle;
        this.nature = nature;
        this.montant = montant;
        this.sens = nature != null ? nature.getSens() : null;
    }

    // ============ Getters & Setters ============

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getMutuelleId() {
        return mutuelleId;
    }

    public void setMutuelleId(UUID mutuelleId) {
        this.mutuelleId = mutuelleId;
    }

    public LocalDate getDateOperation() {
        return dateOperation;
    }

    public void setDateOperation(LocalDate dateOperation) {
        this.dateOperation = dateOperation;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public NatureOperation getNature() {
        return nature;
    }

    public void setNature(NatureOperation nature) {
        this.nature = nature;
        if (nature != null) {
            this.sens = nature.getSens();
        }
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public SensOperation getSens() {
        return sens;
    }

    public void setSens(SensOperation sens) {
        this.sens = sens;
    }

    public String getCodeComptable() {
        return codeComptable;
    }

    public void setCodeComptable(String codeComptable) {
        this.codeComptable = codeComptable;
    }

    public String getReferenceExterne() {
        return referenceExterne;
    }

    public void setReferenceExterne(String referenceExterne) {
        this.referenceExterne = referenceExterne;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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
