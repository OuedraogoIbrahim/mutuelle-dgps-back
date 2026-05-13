package com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO pour la création d'un système d'adhésion
 * Le code sera généré automatiquement (SYS-001, SYS-002, etc.)
 * Le mutuelleId est automatiquement extrait du token JWT de l'utilisateur
 * connecté
 */
public class SystemeAdhesionCreateDTO {

    // Note: mutuelleId est défini automatiquement par le backend depuis le token
    // JWT
    // Ne pas envoyer ce champ dans la requête
    private UUID mutuelleId;

    @NotBlank(message = "Le libellé est obligatoire")
    @Size(max = 255, message = "Le libellé ne doit pas dépasser 255 caractères")
    private String libelle;

    @Size(max = 5000, message = "La description ne doit pas dépasser 5000 caractères")
    private String description;

    @Min(value = 1, message = "Le nombre maximum de membres doit être au moins 1")
    private Integer nombreMaxMembres = 1;

    @DecimalMin(value = "0.0", inclusive = true, message = "Le montant d'adhésion doit être positif ou zéro")
    private BigDecimal montantAdhesion = BigDecimal.ZERO;

    // COMMENTÉ: Le montant de cotisation est maintenant récupéré automatiquement
    // depuis la mutuelle
    // Si besoin de revenir à la saisie manuelle, décommenter la ligne suivante
    // @DecimalMin(value = "0.0", inclusive = true, message = "Le montant de
    // cotisation doit être positif ou zéro")
    private BigDecimal montantCotisation = BigDecimal.ZERO;

    @DecimalMin(value = "0.0", inclusive = true, message = "Le coût par personne supplémentaire doit être positif ou zéro")
    private BigDecimal coutPersonneSupplementaire = BigDecimal.ZERO;

    @Pattern(regexp = "ACTIF|INACTIF", message = "Le statut doit être ACTIF ou INACTIF")
    private String statut = "ACTIF";

    // Constructeurs
    public SystemeAdhesionCreateDTO() {
    }

    // Getters et Setters

    public UUID getMutuelleId() {
        return mutuelleId;
    }

    public void setMutuelleId(UUID mutuelleId) {
        this.mutuelleId = mutuelleId;
    }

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
