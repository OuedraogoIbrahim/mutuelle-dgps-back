package com.example.gestionmutuelles.COTEMS.DTO;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * DTO de réponse pour un commentaire
 */
public class CommentaireResponse {

    private UUID id;
    private UUID demandeAgrementId;
    private Map<String, Object> auteur;
    private String contenu;
    private Boolean estSynthese;
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public CommentaireResponse() {
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getDemandeAgrementId() {
        return demandeAgrementId;
    }

    public void setDemandeAgrementId(UUID demandeAgrementId) {
        this.demandeAgrementId = demandeAgrementId;
    }

    public Map<String, Object> getAuteur() {
        return auteur;
    }

    public void setAuteur(Map<String, Object> auteur) {
        this.auteur = auteur;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public Boolean getEstSynthese() {
        return estSynthese;
    }

    public void setEstSynthese(Boolean estSynthese) {
        this.estSynthese = estSynthese;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateModification() {
        return dateModification;
    }

    public void setDateModification(LocalDateTime dateModification) {
        this.dateModification = dateModification;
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
