package com.example.gestionmutuelles.COTEMS.DTO;

import com.example.gestionmutuelles.Enum.StatutAssignation;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * DTO de réponse pour une assignation de dossier COTEMS
 */
public class AssignationDossierResponse {

    private UUID id;
    private UUID demandeAgrementId;
    private String demandeCode;
    private String demandeNom;

    private Map<String, Object> utilisateurCotems;
    private Boolean peutFaireSynthese;
    private Boolean accesTousDocuments;
    private List<Map<String, Object>> documentsAutorises;

    private Map<String, Object> assignePar;
    private LocalDateTime dateAssignation;
    private StatutAssignation statut;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public AssignationDossierResponse() {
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

    public String getDemandeCode() {
        return demandeCode;
    }

    public void setDemandeCode(String demandeCode) {
        this.demandeCode = demandeCode;
    }

    public String getDemandeNom() {
        return demandeNom;
    }

    public void setDemandeNom(String demandeNom) {
        this.demandeNom = demandeNom;
    }

    public Map<String, Object> getUtilisateurCotems() {
        return utilisateurCotems;
    }

    public void setUtilisateurCotems(Map<String, Object> utilisateurCotems) {
        this.utilisateurCotems = utilisateurCotems;
    }

    public Boolean getPeutFaireSynthese() {
        return peutFaireSynthese;
    }

    public void setPeutFaireSynthese(Boolean peutFaireSynthese) {
        this.peutFaireSynthese = peutFaireSynthese;
    }

    public Boolean getAccesTousDocuments() {
        return accesTousDocuments;
    }

    public void setAccesTousDocuments(Boolean accesTousDocuments) {
        this.accesTousDocuments = accesTousDocuments;
    }

    public List<Map<String, Object>> getDocumentsAutorises() {
        return documentsAutorises;
    }

    public void setDocumentsAutorises(List<Map<String, Object>> documentsAutorises) {
        this.documentsAutorises = documentsAutorises;
    }

    public Map<String, Object> getAssignePar() {
        return assignePar;
    }

    public void setAssignePar(Map<String, Object> assignePar) {
        this.assignePar = assignePar;
    }

    public LocalDateTime getDateAssignation() {
        return dateAssignation;
    }

    public void setDateAssignation(LocalDateTime dateAssignation) {
        this.dateAssignation = dateAssignation;
    }

    public StatutAssignation getStatut() {
        return statut;
    }

    public void setStatut(StatutAssignation statut) {
        this.statut = statut;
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
