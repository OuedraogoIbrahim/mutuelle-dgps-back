package com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * DTO pour la mise à jour d'un système d'adhésion
 * Le code ne peut pas être modifié
 */
public class SystemeAdhesionUpdateDTO {

    @NotBlank(message = "Le libellé est obligatoire")
    @Size(max = 255, message = "Le libellé ne doit pas dépasser 255 caractères")
    private String libelle;

    @Size(max = 5000, message = "La description ne doit pas dépasser 5000 caractères")
    private String description;

    @Min(value = 1, message = "Le nombre maximum de membres doit être au moins 1")
    private Integer nombreMaxMembres;

    @DecimalMin(value = "0.0", inclusive = true, message = "Le montant d'adhésion doit être positif ou zéro")
    private BigDecimal montantAdhesion;

    // COMMENTÉ: Le montant de cotisation est maintenant récupéré automatiquement
    // depuis la mutuelle
    // Si besoin de revenir à la saisie manuelle, décommenter la ligne suivante
    // @DecimalMin(value = "0.0", inclusive = true, message = "Le montant de
    // cotisation doit être positif ou zéro")
    private BigDecimal montantCotisation;

    @DecimalMin(value = "0.0", inclusive = true, message = "Le coût par personne supplémentaire doit être positif ou zéro")
    private BigDecimal coutPersonneSupplementaire;

    @Pattern(regexp = "ACTIF|INACTIF", message = "Le statut doit être ACTIF ou INACTIF")
    private String statut;

    // Constructeurs
    public SystemeAdhesionUpdateDTO() {
    }

    // Getters et Setters

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getNombreMaxMembres() {
        return nombreMaxMembres;
    }

    public void setNombreMaxMembres(Integer nombreMaxMembres) {
        this.nombreMaxMembres = nombreMaxMembres;
    }

    public BigDecimal getMontantAdhesion() {
        return montantAdhesion;
    }

    public void setMontantAdhesion(BigDecimal montantAdhesion) {
        this.montantAdhesion = montantAdhesion;
    }

    public BigDecimal getMontantCotisation() {
        return montantCotisation;
    }

    public void setMontantCotisation(BigDecimal montantCotisation) {
        this.montantCotisation = montantCotisation;
    }

    public BigDecimal getCoutPersonneSupplementaire() {
        return coutPersonneSupplementaire;
    }

    public void setCoutPersonneSupplementaire(BigDecimal coutPersonneSupplementaire) {
        this.coutPersonneSupplementaire = coutPersonneSupplementaire;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }
}
