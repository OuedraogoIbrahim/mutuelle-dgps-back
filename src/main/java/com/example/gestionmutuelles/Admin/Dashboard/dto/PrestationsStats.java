package com.example.gestionmutuelles.Admin.Dashboard.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO pour les statistiques des prestations et remboursements par mois
 */
public class PrestationsStats {
    private List<PrestationsMensuelle> donnees;

    public PrestationsStats() {
        this.donnees = new ArrayList<>();
    }

    public List<PrestationsMensuelle> getDonnees() {
        return donnees;
    }

    public void setDonnees(List<PrestationsMensuelle> donnees) {
        this.donnees = donnees;
    }

    /**
     * Classe interne : statistiques des prestations pour un mois donné
     */
    public static class PrestationsMensuelle {
        private String moisCode; // Format: 2026-03
        private String moisNom; // Format: Mars 2026
        private BigDecimal montantTotal;
        private BigDecimal partBeneficiaire;
        private BigDecimal partMutuelle;

        public PrestationsMensuelle() {
            this.montantTotal = BigDecimal.ZERO;
            this.partBeneficiaire = BigDecimal.ZERO;
            this.partMutuelle = BigDecimal.ZERO;
        }

        public PrestationsMensuelle(String moisCode, String moisNom, BigDecimal montantTotal,
                BigDecimal partBeneficiaire, BigDecimal partMutuelle) {
            this.moisCode = moisCode;
            this.moisNom = moisNom;
            this.montantTotal = montantTotal != null ? montantTotal : BigDecimal.ZERO;
            this.partBeneficiaire = partBeneficiaire != null ? partBeneficiaire : BigDecimal.ZERO;
            this.partMutuelle = partMutuelle != null ? partMutuelle : BigDecimal.ZERO;
        }

        public String getMoisCode() {
            return moisCode;
        }

        public void setMoisCode(String moisCode) {
            this.moisCode = moisCode;
        }

        public String getMoisNom() {
            return moisNom;
        }

        public void setMoisNom(String moisNom) {
            this.moisNom = moisNom;
        }

        public BigDecimal getMontantTotal() {
            return montantTotal;
        }

        public void setMontantTotal(BigDecimal montantTotal) {
            this.montantTotal = montantTotal;
        }

        public BigDecimal getPartBeneficiaire() {
            return partBeneficiaire;
        }

        public void setPartBeneficiaire(BigDecimal partBeneficiaire) {
            this.partBeneficiaire = partBeneficiaire;
        }

        public BigDecimal getPartMutuelle() {
            return partMutuelle;
        }

        public void setPartMutuelle(BigDecimal partMutuelle) {
            this.partMutuelle = partMutuelle;
        }
    }
}
