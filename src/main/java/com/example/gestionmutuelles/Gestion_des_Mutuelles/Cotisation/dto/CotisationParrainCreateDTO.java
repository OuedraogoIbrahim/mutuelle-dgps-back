package com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO pour créer une cotisation payée par un parrain
 * Différence avec CotisationCreateDTO: montantPaye est obligatoire (fourni par
 * frontend)
 */
public class CotisationParrainCreateDTO {

    private UUID adherentId; // Nullable (soit adherentId, soit personneAChargeId)

    private UUID personneAChargeId; // Nullable

    @NotNull(message = "La date de cotisation est obligatoire")
    private LocalDate dateCotisation;

    @NotNull(message = "La période d'observation est obligatoire")
    @Min(value = 0, message = "La période d'observation doit être >= 0")
    private Integer periodeObservation; // Période d'observation en jours

    @NotNull(message = "Le parrain est obligatoire pour ce type de paiement")
    private UUID parrainId; // ID du parrain qui paie (OBLIGATOIRE)

    @NotNull(message = "Le montant payé est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le montant payé doit être > 0")
    private BigDecimal montantPaye; // Montant réel payé par le parrain (OBLIGATOIRE)

    private UUID packId; // ID du pack pour une cotisation personnalisée (nullable)

    // Constructors
    public CotisationParrainCreateDTO() {
    }

    // Getters and Setters
    public UUID getAdherentId() {
        return adherentId;
    }

    public void setAdherentId(UUID adherentId) {
        this.adherentId = adherentId;
    }

    public UUID getPersonneAChargeId() {
        return personneAChargeId;
    }

    public void setPersonneAChargeId(UUID personneAChargeId) {
        this.personneAChargeId = personneAChargeId;
    }

    public LocalDate getDateCotisation() {
        return dateCotisation;
    }

    public void setDateCotisation(LocalDate dateCotisation) {
        this.dateCotisation = dateCotisation;
    }

    public Integer getPeriodeObservation() {
        return periodeObservation;
    }

    public void setPeriodeObservation(Integer periodeObservation) {
        this.periodeObservation = periodeObservation;
    }

    public UUID getParrainId() {
        return parrainId;
    }

    public void setParrainId(UUID parrainId) {
        this.parrainId = parrainId;
    }

    public BigDecimal getMontantPaye() {
        return montantPaye;
    }

    public void setMontantPaye(BigDecimal montantPaye) {
        this.montantPaye = montantPaye;
    }

    public UUID getPackId() {
        return packId;
    }

    public void setPackId(UUID packId) {
        this.packId = packId;
    }
}
