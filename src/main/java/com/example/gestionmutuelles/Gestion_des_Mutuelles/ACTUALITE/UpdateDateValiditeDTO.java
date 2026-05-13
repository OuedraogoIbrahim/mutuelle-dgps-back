package com.example.gestionmutuelles.Gestion_des_Mutuelles.ACTUALITE;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * DTO pour la modification de la date de validité d'une actualité
 */
public class UpdateDateValiditeDTO {

    @NotNull(message = "La date de validité est obligatoire")
    @FutureOrPresent(message = "La date de validité doit être aujourd'hui ou dans le futur")
    private LocalDate dateValidite;

    public UpdateDateValiditeDTO() {
    }

    public LocalDate getDateValidite() {
        return dateValidite;
    }

    public void setDateValidite(LocalDate dateValidite) {
        this.dateValidite = dateValidite;
    }
}
