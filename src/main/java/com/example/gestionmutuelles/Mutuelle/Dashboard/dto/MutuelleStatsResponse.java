package com.example.gestionmutuelles.Mutuelle.Dashboard.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * DTO pour les statistiques détaillées d'une mutuelle par mois
 * Inclut: cotisations, adhésions, remboursements, bénéficiaires (tous les 12
 * mois de l'année)
 */
public class MutuelleStatsResponse {

    private UUID mutuelleId;
    private String nomMutuelle;
    private int annee;
    private List<MoisStats> moisStats = new ArrayList<>();

    // Getters & Setters
    public UUID getMutuelleId() {
        return mutuelleId;
    }

    public void setMutuelleId(UUID mutuelleId) {
        this.mutuelleId = mutuelleId;
    }

    public String getNomMutuelle() {
        return nomMutuelle;
    }

    public void setNomMutuelle(String nomMutuelle) {
        this.nomMutuelle = nomMutuelle;
    }

    public int getAnnee() {
        return annee;
    }

    public void setAnnee(int annee) {
        this.annee = annee;
    }

    public List<MoisStats> getMoisStats() {
        return moisStats;
    }

    public void setMoisStats(List<MoisStats> moisStats) {
        this.moisStats = moisStats;
    }

    /**
     * Statistiques pour un mois donné
     */
    public static class MoisStats {
        private int mois; // 1-12
        private String nomMois; // Janvier, Février, ...

        private BigDecimal montantCotisations; // Total cotisations payées ce mois
        private long nombreCotisations; // Nombre de cotisations ce mois

        private BigDecimal montantAdhesions; // Total adhésions ce mois
        private long nombreNouvellAdhesions; // Nombre de nouvelles adhésions ce mois

        private BigDecimal montantRemboursementAPaye; // Total remboursements attendus ce mois
        private BigDecimal montantRemboursementPaye; // Total remboursements payés ce mois
        private long nombreRemboursements; // Nombre de bordereaux ce mois

        private long totalBeneficiaires; // Total adhérents + personnes à charge ce mois

        // Getters & Setters
        public int getMois() {
            return mois;
        }

        public void setMois(int mois) {
            this.mois = mois;
        }

        public String getNomMois() {
            return nomMois;
        }

        public void setNomMois(String nomMois) {
            this.nomMois = nomMois;
        }

        public BigDecimal getMontantCotisations() {
            return montantCotisations;
        }

        public void setMontantCotisations(BigDecimal montantCotisations) {
            this.montantCotisations = montantCotisations;
        }

        public long getNombreCotisations() {
            return nombreCotisations;
        }

        public void setNombreCotisations(long nombreCotisations) {
            this.nombreCotisations = nombreCotisations;
        }

        public BigDecimal getMontantAdhesions() {
            return montantAdhesions;
        }

        public void setMontantAdhesions(BigDecimal montantAdhesions) {
            this.montantAdhesions = montantAdhesions;
        }

        public long getNombreNouvellAdhesions() {
            return nombreNouvellAdhesions;
        }

        public void setNombreNouvellAdhesions(long nombreNouvellAdhesions) {
            this.nombreNouvellAdhesions = nombreNouvellAdhesions;
        }

        public BigDecimal getMontantRemboursementAPaye() {
            return montantRemboursementAPaye;
        }

        public void setMontantRemboursementAPaye(BigDecimal montantRemboursementAPaye) {
            this.montantRemboursementAPaye = montantRemboursementAPaye;
        }

        public BigDecimal getMontantRemboursementPaye() {
            return montantRemboursementPaye;
        }

        public void setMontantRemboursementPaye(BigDecimal montantRemboursementPaye) {
            this.montantRemboursementPaye = montantRemboursementPaye;
        }

        public long getNombreRemboursements() {
            return nombreRemboursements;
        }

        public void setNombreRemboursements(long nombreRemboursements) {
            this.nombreRemboursements = nombreRemboursements;
        }

        public long getTotalBeneficiaires() {
            return totalBeneficiaires;
        }

        public void setTotalBeneficiaires(long totalBeneficiaires) {
            this.totalBeneficiaires = totalBeneficiaires;
        }
    }
}
