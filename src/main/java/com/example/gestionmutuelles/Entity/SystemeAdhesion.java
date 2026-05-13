package com.example.gestionmutuelles.Entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "systemes_adhesion",
        indexes = {
                @Index(name = "idx_systeme_adhesion_code", columnList = "code"),
                @Index(name = "idx_systeme_adhesion_mutuelle", columnList = "mutuelle_id"),
                @Index(name = "idx_systeme_adhesion_statut", columnList = "statut")
        }
)
public class SystemeAdhesion {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "mutuelle_id", nullable = false)
    private Mutuelle mutuelle;

    @Column(nullable = false)
    private String code;

    @Column(nullable = false)
    private String libelle;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "nombre_max_membres")
    private Integer nombreMaxMembres = 1;

    @Column(name = "montant_adhesion", precision = 15, scale = 2)
    private BigDecimal montantAdhesion = BigDecimal.ZERO;

    @Column(name = "montant_cotisation", precision = 15, scale = 2)
    private BigDecimal montantCotisation = BigDecimal.ZERO;

    @Column(name = "cout_personne_supplementaire", precision = 15, scale = 2)
    private BigDecimal coutPersonneSupplementaire = BigDecimal.ZERO;

    @Column(nullable = false, length = 20)
    private String statut = "ACTIF";

    private Instant createdAt;
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    // Getters & setters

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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getNombreMaxMembres() {
        return nombreMaxMembres;
    }

    public void setNombreMaxMembres(Integer nombreMaxMembres) {
        this.nombreMaxMembres = nombreMaxMembres;
    }

    public BigDecimal getMontantAdhesion() {
        return montantAdhesion;
    }

    public void setMontantAdhesion(BigDecimal montantAdhesion) {
        this.montantAdhesion = montantAdhesion;
    }

    public BigDecimal getMontantCotisation() {
        return montantCotisation;
    }

    public void setMontantCotisation(BigDecimal montantCotisation) {
        this.montantCotisation = montantCotisation;
    }

    public BigDecimal getCoutPersonneSupplementaire() {
        return coutPersonneSupplementaire;
    }

    public void setCoutPersonneSupplementaire(BigDecimal coutPersonneSupplementaire) {
        this.coutPersonneSupplementaire = coutPersonneSupplementaire;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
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