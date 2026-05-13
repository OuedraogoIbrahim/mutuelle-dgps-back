package com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * Requête pour créer plusieurs cotisations en une seule fois
 */
public class CotisationBatchRequest {

    @NotEmpty(message = "La liste des cotisations ne peut pas être vide")
    @Valid
    private List<CotisationCreateDTO> cotisations;

    // Constructors
    public CotisationBatchRequest() {
    }

    public CotisationBatchRequest(List<CotisationCreateDTO> cotisations) {
        this.cotisations = cotisations;
    }

    // Getters and Setters
    public List<CotisationCreateDTO> getCotisations() {
        return cotisations;
    }

    public void setCotisations(List<CotisationCreateDTO> cotisations) {
        this.cotisations = cotisations;
    }
}
