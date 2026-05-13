package com.example.gestionmutuelles.centre_sante.Convention.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO pour la réponse des conventions d'un centre de santé
 */
public class ConventionCentreSanteResponse {

    private UUID id;
    private String reference;
    private LocalDate dateDebut;
    private BigDecimal tauxCouverture;
    private Integer delaiContractuel;
    private String fichierConvention;
    private boolean estActif;

    // Informations de la mutuelle
    private UUID mutuelleId;
    private String mutuelleNom;
    private String mutuelleCode;

    // Nombre de centres associés à cette convention
    private int nombreCentresSante;

    // Constructeurs
    public ConventionCentreSanteResponse() {
    }

    // Getters et Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public BigDecimal getTauxCouverture() {
        return tauxCouverture;
    }

    public void setTauxCouverture(BigDecimal tauxCouverture) {
        this.tauxCouverture = tauxCouverture;
    }

    public Integer getDelaiContractuel() {
        return delaiContractuel;
    }

    public void setDelaiContractuel(Integer delaiContractuel) {
        this.delaiContractuel = delaiContractuel;
    }

    public String getFichierConvention() {
        return fichierConvention;
    }

    public void setFichierConvention(String fichierConvention) {
        this.fichierConvention = fichierConvention;
    }

    public boolean isEstActif() {
        return estActif;
    }

    public void setEstActif(boolean estActif) {
        this.estActif = estActif;
    }

    public UUID getMutuelleId() {
        return mutuelleId;
    }

    public void setMutuelleId(UUID mutuelleId) {
        this.mutuelleId = mutuelleId;
    }

    public String getMutuelleNom() {
        return mutuelleNom;
    }

    public void setMutuelleNom(String mutuelleNom) {
        this.mutuelleNom = mutuelleNom;
    }

    public String getMutuelleCode() {
        return mutuelleCode;
    }

    public void setMutuelleCode(String mutuelleCode) {
        this.mutuelleCode = mutuelleCode;
    }

    public int getNombreCentresSante() {
        return nombreCentresSante;
    }

    public void setNombreCentresSante(int nombreCentresSante) {
        this.nombreCentresSante = nombreCentresSante;
    }
}
