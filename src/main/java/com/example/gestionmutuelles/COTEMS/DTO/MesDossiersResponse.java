package com.example.gestionmutuelles.COTEMS.DTO;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * DTO de réponse pour un dossier assigné à un utilisateur COTEMS
 */
public class MesDossiersResponse {

    private UUID assignationId;
    private UUID demandeAgrementId;
    private String code;
    private String nom;
    private String emailContact;
    private String statut;
    private String dateAssignation;
    private Boolean peutFaireSynthese;
    private Boolean accesTousDocuments;
    private List<Map<String, Object>> documentsAutorises;
    private Map<String, Object> assignePar;
    private Long nombreCommentaires;
    private Boolean syntheseExiste;
    private String typeDemande;

    // Constructors
    public MesDossiersResponse() {
    }

    // Getters and Setters
    public UUID getAssignationId() {
        return assignationId;
    }

    public void setAssignationId(UUID assignationId) {
        this.assignationId = assignationId;
    }

    public UUID getDemandeAgrementId() {
        return demandeAgrementId;
    }

    public void setDemandeAgrementId(UUID demandeAgrementId) {
        this.demandeAgrementId = demandeAgrementId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getEmailContact() {
        return emailContact;
    }

    public void setEmailContact(String emailContact) {
        this.emailContact = emailContact;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getDateAssignation() {
        return dateAssignation;
    }

    public void setDateAssignation(String dateAssignation) {
        this.dateAssignation = dateAssignation;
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

    public Long getNombreCommentaires() {
        return nombreCommentaires;
    }

    public void setNombreCommentaires(Long nombreCommentaires) {
        this.nombreCommentaires = nombreCommentaires;
    }

    public Boolean getSyntheseExiste() {
        return syntheseExiste;
    }

    public void setSyntheseExiste(Boolean syntheseExiste) {
        this.syntheseExiste = syntheseExiste;
    }

    public String getTypeDemande() {
        return typeDemande;
    }

    public void setTypeDemande(String typeDemande) {
        this.typeDemande = typeDemande;
    }
}
