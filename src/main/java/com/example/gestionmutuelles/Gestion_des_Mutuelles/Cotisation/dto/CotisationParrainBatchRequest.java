package com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * Requête pour créer plusieurs cotisations payées par des parrains en une seule
 * fois
 */
public class CotisationParrainBatchRequest {

    @NotEmpty(message = "La liste des cotisations parrain ne peut pas être vide")
    @Valid
    private List<CotisationParrainCreateDTO> cotisations;

    // Constructors
    public CotisationParrainBatchRequest() {
    }

    public CotisationParrainBatchRequest(List<CotisationParrainCreateDTO> cotisations) {
        this.cotisations = cotisations;
    }

    // Getters and Setters
    public List<CotisationParrainCreateDTO> getCotisations() {
        return cotisations;
    }

    public void setCotisations(List<CotisationParrainCreateDTO> cotisations) {
        this.cotisations = cotisations;
    }
}
