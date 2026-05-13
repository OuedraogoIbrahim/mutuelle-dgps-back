package com.example.gestionmutuelles.Gestion_des_Mutuelles.ACTUALITE;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO pour rejeter une actualité
 */
public class RejetActualiteDTO {

    @NotBlank(message = "Le motif du rejet est obligatoire")
    private String motifRejet;

    // Constructeur par défaut
    public RejetActualiteDTO() {
    }

    public RejetActualiteDTO(String motifRejet) {
        this.motifRejet = motifRejet;
    }

    // Getters et Setters
    public String getMotifRejet() {
        return motifRejet;
    }

    public void setMotifRejet(String motifRejet) {
        this.motifRejet = motifRejet;
    }
}
