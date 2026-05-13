package com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO pour rejeter une demande d'agrément
 * Accepte à la fois "motif" et "motifRejet" pour compatibilité frontend
 */
public class RejeterDemandeRequest {

    @NotBlank(message = "Le motif de rejet est obligatoire")
    @Size(max = 1000, message = "Le motif de rejet ne peut pas dépasser 1000 caractères")
    @JsonProperty("motifRejet")
    private String motifRejet;

    @Size(max = 1000, message = "Le commentaire ne peut pas dépasser 1000 caractères")
    private String commentaireAdmin;

    public String getMotifRejet() {
        return motifRejet;
    }

    public void setMotifRejet(String motifRejet) {
        this.motifRejet = motifRejet;
    }

    /**
     * Setter alternatif pour compatibilité avec frontend qui envoie "motif"
     */
    @JsonProperty("motif")
    public void setMotif(String motif) {
        this.motifRejet = motif;
    }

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
