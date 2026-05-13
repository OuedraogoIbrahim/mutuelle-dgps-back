package com.example.gestionmutuelles.Mutuelle.Comptabilite.DTO;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO pour la réponse du journal de comptabilité
 */
public class JournalResponse {

    private List<OperationDTO> operations;
    private BigDecimal totalRecettes;
    private BigDecimal totalDepenses;
    private BigDecimal solde;
    private int nombreOperations;

    // ============ Constructeurs ============

    public JournalResponse() {
    }

    public JournalResponse(List<OperationDTO> operations, BigDecimal totalRecettes,
            BigDecimal totalDepenses, BigDecimal solde) {
        this.operations = operations;
        this.totalRecettes = totalRecettes;
        this.totalDepenses = totalDepenses;
        this.solde = solde;
        this.nombreOperations = operations != null ? operations.size() : 0;
    }

    // ============ Getters & Setters ============

    public List<OperationDTO> getOperations() {
        return operations;
    }

    public void setOperations(List<OperationDTO> operations) {
        this.operations = operations;
        this.nombreOperations = operations != null ? operations.size() : 0;
    }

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

    public int getNombreOperations() {
        return nombreOperations;
    }

    public void setNombreOperations(int nombreOperations) {
        this.nombreOperations = nombreOperations;
    }
}
