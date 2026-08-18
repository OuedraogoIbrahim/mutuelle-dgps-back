package com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class CotisationDTO {

    private UUID id;
    private UUID adherentId;
    private String adherentMatricule;
    private String adherentNom;
    private String adherentPrenom;
    private UUID personneAChargeId;
    private String personneAChargeNom;
    private String personneAChargePrenom;
    private UUID systemeAdhesionId;
    private String systemeAdhesionNom;
    private Integer annee;
    private BigDecimal montantCotisation;
    private BigDecimal montantPaye;
    private BigDecimal fraisSupplementaires;
    private Boolean fraisSupplementairesAppliques;
    private Integer nombreMaxMembres;
    private Long nombreMembresPrisEnCompte;
    private LocalDateTime datePaiement;
    private LocalDateTime dateDebutSoins;
    private String statut;
    private String methodePaiement;
    private String referencePaiement;
    private UUID parrainId;
    private String parrainNom;
    private Boolean estStandard;
    private UUID packId;
    private String packNom;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getAdherentId() {
        return adherentId;
    }

    public void setAdherentId(UUID adherentId) {
        this.adherentId = adherentId;
    }

    public String getAdherentMatricule() {
        return adherentMatricule;
    }

    public void setAdherentMatricule(String adherentMatricule) {
        this.adherentMatricule = adherentMatricule;
    }

    public String getAdherentNom() {
        return adherentNom;
    }

    public void setAdherentNom(String adherentNom) {
        this.adherentNom = adherentNom;
    }

    public String getAdherentPrenom() {
        return adherentPrenom;
    }

    public void setAdherentPrenom(String adherentPrenom) {
        this.adherentPrenom = adherentPrenom;
    }

    public UUID getPersonneAChargeId() {
        return personneAChargeId;
    }

    public void setPersonneAChargeId(UUID personneAChargeId) {
        this.personneAChargeId = personneAChargeId;
    }

    public String getPersonneAChargeNom() {
        return personneAChargeNom;
    }

    public void setPersonneAChargeNom(String personneAChargeNom) {
        this.personneAChargeNom = personneAChargeNom;
    }

    public String getPersonneAChargePrenom() {
        return personneAChargePrenom;
    }

    public void setPersonneAChargePrenom(String personneAChargePrenom) {
        this.personneAChargePrenom = personneAChargePrenom;
    }

    public UUID getSystemeAdhesionId() {
        return systemeAdhesionId;
    }

    public void setSystemeAdhesionId(UUID systemeAdhesionId) {
        this.systemeAdhesionId = systemeAdhesionId;
    }

    public String getSystemeAdhesionNom() {
        return systemeAdhesionNom;
    }

    public void setSystemeAdhesionNom(String systemeAdhesionNom) {
        this.systemeAdhesionNom = systemeAdhesionNom;
    }

    public Integer getAnnee() {
        return annee;
    }

    public void setAnnee(Integer annee) {
        this.annee = annee;
    }

    public BigDecimal getMontantCotisation() {
        return montantCotisation;
    }

    public void setMontantCotisation(BigDecimal montantCotisation) {
        this.montantCotisation = montantCotisation;
    }

    public BigDecimal getMontantPaye() {
        return montantPaye;
    }

    public void setMontantPaye(BigDecimal montantPaye) {
        this.montantPaye = montantPaye;
    }

    public BigDecimal getFraisSupplementaires() {
        return fraisSupplementaires;
    }

    public void setFraisSupplementaires(BigDecimal fraisSupplementaires) {
        this.fraisSupplementaires = fraisSupplementaires;
    }

    public Boolean getFraisSupplementairesAppliques() {
        return fraisSupplementairesAppliques;
    }

    public void setFraisSupplementairesAppliques(Boolean fraisSupplementairesAppliques) {
        this.fraisSupplementairesAppliques = fraisSupplementairesAppliques;
    }

    public Integer getNombreMaxMembres() {
        return nombreMaxMembres;
    }

    public void setNombreMaxMembres(Integer nombreMaxMembres) {
        this.nombreMaxMembres = nombreMaxMembres;
    }

    public Long getNombreMembresPrisEnCompte() {
        return nombreMembresPrisEnCompte;
    }

    public void setNombreMembresPrisEnCompte(Long nombreMembresPrisEnCompte) {
        this.nombreMembresPrisEnCompte = nombreMembresPrisEnCompte;
    }

    public LocalDateTime getDatePaiement() {
        return datePaiement;
    }

    public void setDatePaiement(LocalDateTime datePaiement) {
        this.datePaiement = datePaiement;
    }

    public LocalDateTime getDateDebutSoins() {
        return dateDebutSoins;
    }

    public void setDateDebutSoins(LocalDateTime dateDebutSoins) {
        this.dateDebutSoins = dateDebutSoins;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getMethodePaiement() {
        return methodePaiement;
    }

    public void setMethodePaiement(String methodePaiement) {
        this.methodePaiement = methodePaiement;
    }

    public String getReferencePaiement() {
        return referencePaiement;
    }

    public void setReferencePaiement(String referencePaiement) {
        this.referencePaiement = referencePaiement;
    }

    public UUID getParrainId() {
        return parrainId;
    }

    public void setParrainId(UUID parrainId) {
        this.parrainId = parrainId;
    }

    public String getParrainNom() {
        return parrainNom;
    }

    public void setParrainNom(String parrainNom) {
        this.parrainNom = parrainNom;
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

    public Boolean getEstStandard() {
        return estStandard;
    }

    public void setEstStandard(Boolean estStandard) {
        this.estStandard = estStandard;
    }

    public UUID getPackId() {
        return packId;
    }

    public void setPackId(UUID packId) {
        this.packId = packId;
    }

    public String getPackNom() {
        return packNom;
    }

    public void setPackNom(String packNom) {
        this.packNom = packNom;
    }
}
