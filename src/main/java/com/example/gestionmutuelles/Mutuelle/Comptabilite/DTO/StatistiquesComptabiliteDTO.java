package com.example.gestionmutuelles.Mutuelle.Comptabilite.DTO;

import java.math.BigDecimal;

/**
 * DTO pour les statistiques comptables d'une mutuelle
 */
public class StatistiquesComptabiliteDTO {

    private BigDecimal totalRecettes; // Total des recettes
    private BigDecimal totalDepenses; // Total des dépenses
    private BigDecimal solde; // Différence (recettes - dépenses)
    private Long nombreOperations; // Nombre total d'opérations
    private Long operationsRecette; // Nombre d'opérations de recette
    private Long operationsDepense; // Nombre d'opérations de dépense

    // ============ Constructeurs ============

    public StatistiquesComptabiliteDTO() {
    }

    public StatistiquesComptabiliteDTO(
            BigDecimal totalRecettes,
            BigDecimal totalDepenses,
            BigDecimal solde,
            Long nombreOperations,
            Long operationsRecette,
            Long operationsDepense) {
        this.totalRecettes = totalRecettes;
        this.totalDepenses = totalDepenses;
        this.solde = solde;
        this.nombreOperations = nombreOperations;
        this.operationsRecette = operationsRecette;
        this.operationsDepense = operationsDepense;
    }

    // ============ Getters & Setters ============

    public BigDecimal getTotalRecettes() {
        return totalRecettes;
    }

    public void setTotalRecettes(BigDecimal totalRecettes) {
        this.totalRecettes = totalRecettes;
    }

    public BigDecimal getTotalDepenses() {
        return totalDepenses;
    }

    public void setTotalDepenses(BigDecimal totalDepenses) {
        this.totalDepenses = totalDepenses;
    }

    public BigDecimal getSolde() {
        return solde;
    }

    public void setSolde(BigDecimal solde) {
        this.solde = solde;
    }

    public Long getNombreOperations() {
        return nombreOperations;
    }

    public void setNombreOperations(Long nombreOperations) {
        this.nombreOperations = nombreOperations;
    }

    public Long getOperationsRecette() {
        return operationsRecette;
    }

    public void setOperationsRecette(Long operationsRecette) {
        this.operationsRecette = operationsRecette;
    }

    public Long getOperationsDepense() {
        return operationsDepense;
    }

    public void setOperationsDepense(Long operationsDepense) {
        this.operationsDepense = operationsDepense;
    }

    @Override
    public String toString() {
        return "StatistiquesComptabiliteDTO{" +
                "totalRecettes=" + totalRecettes +
                ", totalDepenses=" + totalDepenses +
                ", solde=" + solde +
                ", nombreOperations=" + nombreOperations +
                ", operationsRecette=" + operationsRecette +
                ", operationsDepense=" + operationsDepense +
                '}';
    }
}
