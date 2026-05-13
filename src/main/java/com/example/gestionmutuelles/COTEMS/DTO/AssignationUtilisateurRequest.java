package com.example.gestionmutuelles.COTEMS.DTO;

import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

/**
 * DTO pour une assignation individuelle d'utilisateur COTEMS à un dossier
 */
public class AssignationUtilisateurRequest {

    @NotNull(message = "L'ID de l'utilisateur est obligatoire")
    private UUID userId;

    @NotNull(message = "Le champ 'accesTousDocuments' est obligatoire")
    private Boolean accesTousDocuments;

    private List<UUID> documentsAutorises;

    @NotNull(message = "Le champ 'peutFaireSynthese' est obligatoire")
    private Boolean peutFaireSynthese;

    // Constructors
    public AssignationUtilisateurRequest() {
    }

    // Getters and Setters
    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public Boolean getAccesTousDocuments() {
        return accesTousDocuments;
    }

    public void setAccesTousDocuments(Boolean accesTousDocuments) {
        this.accesTousDocuments = accesTousDocuments;
    }

    public List<UUID> getDocumentsAutorises() {
        return documentsAutorises;
    }

    public void setDocumentsAutorises(List<UUID> documentsAutorises) {
        this.documentsAutorises = documentsAutorises;
    }

    public Boolean getPeutFaireSynthese() {
        return peutFaireSynthese;
    }

    public void setPeutFaireSynthese(Boolean peutFaireSynthese) {
        this.peutFaireSynthese = peutFaireSynthese;
    }
}
