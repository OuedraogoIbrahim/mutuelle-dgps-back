package com.example.gestionmutuelles.Gestion_des_Mutuelles.ACTUALITE;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * DTO pour la validation d'une actualité
 */
public class ValidationActualiteDTO {

    @NotNull(message = "La date de validité est obligatoire")
    private LocalDate dateValidite;

    public ValidationActualiteDTO() {
    }

    public LocalDate getDateValidite() {
        return dateValidite;
    }

    public void setDateValidite(LocalDate dateValidite) {
        this.dateValidite = dateValidite;
    }
}
