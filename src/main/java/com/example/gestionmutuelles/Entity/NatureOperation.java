package com.example.gestionmutuelles.Entity;

import com.example.gestionmutuelles.Enum.SensOperation;
import jakarta.persistence.*;

import java.util.UUID;

/**
 * Entité représentant une nature d'opération comptable
 * Permet de classifier les opérations (Achat, Cotisation, Don, etc.)
 */
@Entity
@Table(name = "nature_operations", indexes = {
        @Index(name = "idx_nature_mutuelle_code", columnList = "mutuelle_id,code", unique = true),
        @Index(name = "idx_nature_sens", columnList = "sens"),
        @Index(name = "idx_nature_mutuelle", columnList = "mutuelle_id")
})
public class NatureOperation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mutuelle_id", nullable = false, foreignKey = @ForeignKey(name = "fk_nature_mutuelle"))
    private Mutuelle mutuelle; // Relation avec la mutuelle propriétaire

    @Column(name = "code", nullable = false, length = 50)
    private String code; // N001, N002, etc. (unique par mutuelle)

    @Column(name = "intitule", nullable = false, length = 100)
    private String intitule; // Achat, Cotisation, Don, etc.

    @Enumerated(EnumType.STRING)
    @Column(name = "sens", nullable = false, length = 20)
    private SensOperation sens; // RECETTE ou DEPENSE

    @Column(name = "description", columnDefinition = "TEXT")
    private String description; // Description facultative

    @Column(name = "est_actif", nullable = false)
    private Boolean estActif = true; // Permet de désactiver une nature

    // ============ Constructeurs ============

    public NatureOperation() {
    }

    public NatureOperation(Mutuelle mutuelle, String code, String intitule, SensOperation sens) {
        this.mutuelle = mutuelle;
        this.code = code;
        this.intitule = intitule;
        this.sens = sens;
        this.estActif = true;
    }

    // ============ Getters & Setters ============

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Mutuelle getMutuelle() {
        return mutuelle;
    }

    public void setMutuelle(Mutuelle mutuelle) {
        this.mutuelle = mutuelle;
    }

    public UUID getMutuelleId() {
        return mutuelle != null ? mutuelle.getId() : null;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getIntitule() {
        return intitule;
    }

    public void setIntitule(String intitule) {
        this.intitule = intitule;
    }

    public SensOperation getSens() {
        return sens;
    }

    public void setSens(SensOperation sens) {
        this.sens = sens;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getEstActif() {
        return estActif;
    }

    public void setEstActif(Boolean estActif) {
        this.estActif = estActif;
    }
}
