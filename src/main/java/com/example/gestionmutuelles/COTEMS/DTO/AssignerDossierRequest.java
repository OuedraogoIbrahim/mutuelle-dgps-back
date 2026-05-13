package com.example.gestionmutuelles.COTEMS.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * DTO pour assigner plusieurs utilisateurs COTEMS à un dossier
 */
public class AssignerDossierRequest {

    @NotEmpty(message = "La liste des assignations ne peut pas être vide")
    @Valid
    private List<AssignationUtilisateurRequest> assignations;

    // Constructors
    public AssignerDossierRequest() {
    }

    // Getters and Setters
    public List<AssignationUtilisateurRequest> getAssignations() {
        return assignations;
    }

    public void setAssignations(List<AssignationUtilisateurRequest> assignations) {
        this.assignations = assignations;
    }
}
