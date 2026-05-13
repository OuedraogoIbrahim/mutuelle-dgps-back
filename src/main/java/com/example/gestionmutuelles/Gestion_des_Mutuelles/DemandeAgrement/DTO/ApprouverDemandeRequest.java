package com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Size;

/**
 * DTO pour approuver une demande d'agrément
 * Accepte à la fois "commentaire" et "commentaireAdmin" pour compatibilité
 * frontend
 */
public class ApprouverDemandeRequest {

    @Size(max = 1000, message = "Le commentaire ne peut pas dépasser 1000 caractères")
    private String commentaireAdmin;

    public String getCommentaireAdmin() {
        return commentaireAdmin;
    }

    public void setCommentaireAdmin(String commentaireAdmin) {
        this.commentaireAdmin = commentaireAdmin;
    }

    /**
     * Setter alternatif pour compatibilité avec frontend qui envoie "commentaire"
     */
    @JsonProperty("commentaire")
    public void setCommentaire(String commentaire) {
        this.commentaireAdmin = commentaire;
    }
}
