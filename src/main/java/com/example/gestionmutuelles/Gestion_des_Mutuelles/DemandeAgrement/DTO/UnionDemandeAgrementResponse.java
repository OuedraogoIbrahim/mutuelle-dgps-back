package com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO;

import com.example.gestionmutuelles.Enum.StatutDemandeAgrement;
import com.example.gestionmutuelles.Enum.DomaineActivite;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * DTO pour la réponse d'une demande d'agrément d'UNION
 */
public class UnionDemandeAgrementResponse {

    private UUID id;
    private String code;
    private String intitule;
    private String abreviation;
    private UUID regionId;
    private UUID federationId;
    private String telephone;
    private String email;
    private String numeroImmatriculation;
    private String numeroArrete;
    private String adresse;
    private Boolean statut;
    private String description;
    private DomaineActivite domaineActivite;
    private StatutDemandeAgrement demandeStatut;
    private Instant dateSoumission;
    private Instant dateTraitement;
    private Instant dateApprobation;
    private String commentaireAdmin;
    private String motifRejet;
    private Instant createdAt;
    private Instant updatedAt;
    private List<DocumentAgrementResponse> documents;

    // ============ GETTERS & SETTERS ============

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getIntitule() {
        return intitule;
    }

    public void setIntitule(String intitule) {
        this.intitule = intitule;
    }

    public String getAbreviation() {
        return abreviation;
    }

    public void setAbreviation(String abreviation) {
        this.abreviation = abreviation;
    }

    public UUID getRegionId() {
        return regionId;
    }

    public void setRegionId(UUID regionId) {
        this.regionId = regionId;
    }

    public UUID getFederationId() {
        return federationId;
    }

    public void setFederationId(UUID federationId) {
        this.federationId = federationId;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNumeroImmatriculation() {
        return numeroImmatriculation;
    }

    public void setNumeroImmatriculation(String numeroImmatriculation) {
        this.numeroImmatriculation = numeroImmatriculation;
    }

    public String getNumeroArrete() {
        return numeroArrete;
    }

    public void setNumeroArrete(String numeroArrete) {
        this.numeroArrete = numeroArrete;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public Boolean getStatut() {
        return statut;
    }

    public void setStatut(Boolean statut) {
        this.statut = statut;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public DomaineActivite getDomaineActivite() {
        return domaineActivite;
    }

    public void setDomaineActivite(DomaineActivite domaineActivite) {
        this.domaineActivite = domaineActivite;
    }

    public StatutDemandeAgrement getDemandeStatut() {
        return demandeStatut;
    }

    public void setDemandeStatut(StatutDemandeAgrement demandeStatut) {
        this.demandeStatut = demandeStatut;
    }

    public Instant getDateSoumission() {
        return dateSoumission;
    }

    public void setDateSoumission(Instant dateSoumission) {
        this.dateSoumission = dateSoumission;
    }

    public Instant getDateTraitement() {
        return dateTraitement;
    }

    public void setDateTraitement(Instant dateTraitement) {
        this.dateTraitement = dateTraitement;
    }

    public Instant getDateApprobation() {
        return dateApprobation;
    }

    public void setDateApprobation(Instant dateApprobation) {
        this.dateApprobation = dateApprobation;
    }

    public String getCommentaireAdmin() {
        return commentaireAdmin;
    }

    public void setCommentaireAdmin(String commentaireAdmin) {
        this.commentaireAdmin = commentaireAdmin;
    }

    public String getMotifRejet() {
        return motifRejet;
    }

    public void setMotifRejet(String motifRejet) {
        this.motifRejet = motifRejet;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<DocumentAgrementResponse> getDocuments() {
        return documents;
    }

    public void setDocuments(List<DocumentAgrementResponse> documents) {
        this.documents = documents;
    }
}
