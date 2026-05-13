package com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.DTO;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * DTO pour la réponse d'un système d'adhésion
 */
public class SystemeAdhesionDTO {

    private UUID id;
    private UUID mutuelleId;
    private String mutuelleDenomination;
    private String code;
    private String libelle;
    private String description;
    private Integer nombreMaxMembres;
    private BigDecimal montantAdhesion;
    private BigDecimal montantCotisation;
    private BigDecimal coutPersonneSupplementaire;
    private String statut;
    private Instant createdAt;
    private Instant updatedAt;

    // Constructeurs
    public SystemeAdhesionDTO() {
    }

    // Getters et Setters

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

    public String getMutuelleDenomination() {
        return mutuelleDenomination;
    }

    public void setMutuelleDenomination(String mutuelleDenomination) {
        this.mutuelleDenomination = mutuelleDenomination;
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
