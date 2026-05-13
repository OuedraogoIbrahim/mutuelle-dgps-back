package com.example.gestionmutuelles.COTEMS.DTO;

import com.example.gestionmutuelles.Enum.DomaineActivite;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Size;

/**
 * DTO pour approuver une demande d'agrément (COTEMS)
 * Accepte à la fois "commentaire" et "commentaireAdmin" pour compatibilité
 * frontend
 */
public class ApprouverDemandeRequest {

    private DomaineActivite domaineActivite;

    @Size(max = 1000, message = "Le commentaire ne peut pas dépasser 1000 caractères")
    private String commentaireAdmin;

    public DomaineActivite getDomaineActivite() {
        return domaineActivite;
    }

    public void setDomaineActivite(DomaineActivite domaineActivite) {
        this.domaineActivite = domaineActivite;
    }

    public String getCommentaireAdmin() {
        return commentaireAdmin;
    }

    public void setCommentaireAdmin(String commentaireAdmin) {
        this.commentaireAdmin = commentaireAdmin;
    }

    /**
     * Getter alternatif pour compatibilité avec le service qui utilise
     * "commentaire"
     */
    public String getCommentaire() {
        return commentaireAdmin;
    }

    /**
     * Setter alternatif pour compatibilité avec frontend qui envoie "commentaire"
     */
    @JsonProperty("commentaire")
    public void setCommentaire(String commentaire) {
        this.commentaireAdmin = commentaire;
    }
}
