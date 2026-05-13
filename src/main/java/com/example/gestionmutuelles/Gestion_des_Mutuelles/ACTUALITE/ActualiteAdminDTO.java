package com.example.gestionmutuelles.Gestion_des_Mutuelles.ACTUALITE;

import com.example.gestionmutuelles.Enum.StatutActualite;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO pour les actualités côté admin (inclut toutes les informations y compris
 * motif de rejet)
 */
public class ActualiteAdminDTO {

    private UUID id;
    private String titre;
    private String description;
    private String image;
    private StatutActualite statut;
    private String motifRejet;
    private UUID mutuelleId;
    private String mutuelleNom;
    private String federationNom;
    private String unionNom;
    private String structureAppuiNom;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private java.time.LocalDate dateValidite;

    // Constructeur par défaut
    public ActualiteAdminDTO() {
    }

    // Getters et Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public StatutActualite getStatut() {
        return statut;
    }

    public void setStatut(StatutActualite statut) {
        this.statut = statut;
    }

    public String getMotifRejet() {
        return motifRejet;
    }

    public void setMotifRejet(String motifRejet) {
        this.motifRejet = motifRejet;
    }

    public UUID getMutuelleId() {
        return mutuelleId;
    }

    public void setMutuelleId(UUID mutuelleId) {
        this.mutuelleId = mutuelleId;
    }

    public String getMutuelleNom() {
        return mutuelleNom;
    }

    public void setMutuelleNom(String mutuelleNom) {
        this.mutuelleNom = mutuelleNom;
    }

    public String getFederationNom() {
        return federationNom;
    }

    public void setFederationNom(String federationNom) {
        this.federationNom = federationNom;
    }

    public String getUnionNom() {
        return unionNom;
    }

    public void setUnionNom(String unionNom) {
        this.unionNom = unionNom;
    }

    public String getStructureAppuiNom() {
        return structureAppuiNom;
    }

    public void setStructureAppuiNom(String structureAppuiNom) {
        this.structureAppuiNom = structureAppuiNom;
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

    public java.time.LocalDate getDateValidite() {
        return dateValidite;
    }

    public void setDateValidite(java.time.LocalDate dateValidite) {
        this.dateValidite = dateValidite;
    }
}
