package com.example.gestionmutuelles.MOBILE.DTO;

import java.time.LocalDateTime;
import java.util.UUID;
import java.math.BigDecimal;

/**
 * DTO pour l'historique des cotisations
 */
public class CotisationHistoriqueDTO {
    
    private UUID id;
    private String type; // ADHERENT ou PERSONNE_A_CHARGE
    private String nom;
    private String prenom;
    private Integer annee;
    private BigDecimal montantCotisation;
    private BigDecimal montantPaye;
    private String statut; // EN_ATTENTE, PAYEE, EN_RETARD, ANNULEE, EXONEREE
    private LocalDateTime datePaiement;
    private LocalDateTime dateDebutSoins;
    private String methodePaiement;
    private LocalDateTime createdAt;
    private Boolean estStandard;
    private String packNom;
    
    public CotisationHistoriqueDTO() {
    }
    
    public CotisationHistoriqueDTO(UUID id, String type, String nom, String prenom, 
                                   Integer annee, BigDecimal montantCotisation, BigDecimal montantPaye,
                                   String statut, LocalDateTime datePaiement, LocalDateTime dateDebutSoins,
                                   String methodePaiement, LocalDateTime createdAt, Boolean estStandard, String packNom) {
        this.id = id;
        this.type = type;
        this.nom = nom;
        this.prenom = prenom;
        this.annee = annee;
        this.montantCotisation = montantCotisation;
        this.montantPaye = montantPaye;
        this.statut = statut;
        this.datePaiement = datePaiement;
        this.dateDebutSoins = dateDebutSoins;
        this.methodePaiement = methodePaiement;
        this.createdAt = createdAt;
        this.estStandard = estStandard;
        this.packNom = packNom;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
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

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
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

    public String getMethodePaiement() {
        return methodePaiement;
    }

    public void setMethodePaiement(String methodePaiement) {
        this.methodePaiement = methodePaiement;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Boolean getEstStandard() {
        return estStandard;
    }

    public void setEstStandard(Boolean estStandard) {
        this.estStandard = estStandard;
    }

    public String getPackNom() {
        return packNom;
    }

    public void setPackNom(String packNom) {
        this.packNom = packNom;
    }
}
