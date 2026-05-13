package com.example.gestionmutuelles.Mutuelle.DemandeAgrement.DTO;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

/**
 * DTO pour la création d'une demande d'agrément depuis une mutuelle connectée
 */
public class MutuelleDemandeAgrementCreateRequest {

    @NotBlank(message = "Le numéro d'article est obligatoire")
    @Size(max = 100, message = "Le numéro d'article ne peut pas dépasser 100 caractères")
    private String numeroArticle;

    @NotNull(message = "La date de signature est obligatoire")
    private LocalDate dateSignature;

    @NotBlank(message = "Le numéro d'arrêté est obligatoire")
    @Size(max = 100, message = "Le numéro d'arrêté ne peut pas dépasser 100 caractères")
    private String numeroArrete;

    // ============ GETTERS & SETTERS ============

    public String getNumeroArticle() {
        return numeroArticle;
    }

    public void setNumeroArticle(String numeroArticle) {
        this.numeroArticle = numeroArticle;
    }

    public LocalDate getDateSignature() {
        return dateSignature;
    }

    public void setDateSignature(LocalDate dateSignature) {
        this.dateSignature = dateSignature;
    }

    public String getNumeroArrete() {
        return numeroArrete;
    }

    public void setNumeroArrete(String numeroArrete) {
        this.numeroArrete = numeroArrete;
    }
}
