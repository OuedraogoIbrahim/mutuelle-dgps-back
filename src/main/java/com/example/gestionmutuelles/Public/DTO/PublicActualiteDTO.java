package com.example.gestionmutuelles.Public.DTO;

import com.example.gestionmutuelles.Enum.StatutActualite;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO pour les actualités publiques
 * Contient uniquement les informations nécessaires pour l'affichage public
 */
public class PublicActualiteDTO {

    private UUID id;
    private String titre;
    private String contenu;
    private String image; // URL complète de l'image
    private StatutActualite statut;
    private LocalDateTime datePublication;
    private LocalDateTime createdAt;

    // Informations de la mutuelle
    private UUID mutuelleId;
    private String mutuelleNom;
    private String mutuelleCode;

    // Constructeurs
    public PublicActualiteDTO() {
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

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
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

    public LocalDateTime getDatePublication() {
        return datePublication;
    }

    public void setDatePublication(LocalDateTime datePublication) {
        this.datePublication = datePublication;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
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

    public String getMutuelleCode() {
        return mutuelleCode;
    }

    public void setMutuelleCode(String mutuelleCode) {
        this.mutuelleCode = mutuelleCode;
    }
}
