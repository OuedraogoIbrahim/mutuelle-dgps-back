package com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.UUID;

public class CotisationCreateDTO {

    private UUID adherentId; // Nullable

    private UUID personneAChargeId; // Nullable

    @NotNull(message = "La date de cotisation est obligatoire")
    private LocalDate dateCotisation; // Date de paiement (format: YYYY-MM-DD)

    @NotNull(message = "La période d'observation est obligatoire")
    @Min(value = 0, message = "La période d'observation doit être >= 0")
    private Integer periodeObservation; // Période d'observation en jours

    private UUID parrainId; // ID du parrain qui paie la cotisation (nullable)

    private UUID packId; // ID du pack pour une cotisation personnalisée (nullable)

    // dateDebutSoins n'est plus dans le DTO, il sera recalculé côté serveur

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

    public UUID getPackId() {
        return packId;
    }

    public void setPackId(UUID packId) {
        this.packId = packId;
    }
}
