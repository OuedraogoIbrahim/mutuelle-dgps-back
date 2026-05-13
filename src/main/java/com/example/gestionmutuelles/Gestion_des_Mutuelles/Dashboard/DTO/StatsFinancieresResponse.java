package com.example.gestionmutuelles.Gestion_des_Mutuelles.Dashboard.DTO;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO pour les statistiques financières
 */
public class StatsFinancieresResponse {

    private CotisationsStats cotisations;
    private AdherentsFinance adherents;

    // Getters & Setters
    public CotisationsStats getCotisations() {
        return cotisations;
    }

    public void setCotisations(CotisationsStats cotisations) {
        this.cotisations = cotisations;
    }

    public AdherentsFinance getAdherents() {
        return adherents;
    }

    public void setAdherents(AdherentsFinance adherents) {
        this.adherents = adherents;
    }

    public static class CotisationsStats {
        private BigDecimal montantTotal;
        private BigDecimal montantMoyen;
        private BigDecimal montantMedian;
        private BigDecimal montantMin;
        private BigDecimal montantMax;
        private ParTypeStats parType;
        private List<TrancheRegion> parTrancheRegion;

        // Getters & Setters
        public BigDecimal getMontantTotal() {
            return montantTotal;
        }

        public void setMontantTotal(BigDecimal montantTotal) {
            this.montantTotal = montantTotal;
        }

        public BigDecimal getMontantMoyen() {
            return montantMoyen;
        }

        public void setMontantMoyen(BigDecimal montantMoyen) {
            this.montantMoyen = montantMoyen;
        }

        public BigDecimal getMontantMedian() {
            return montantMedian;
        }

        public void setMontantMedian(BigDecimal montantMedian) {
            this.montantMedian = montantMedian;
        }

        public BigDecimal getMontantMin() {
            return montantMin;
        }

        public void setMontantMin(BigDecimal montantMin) {
            this.montantMin = montantMin;
        }

        public BigDecimal getMontantMax() {
            return montantMax;
        }

        public void setMontantMax(BigDecimal montantMax) {
            this.montantMax = montantMax;
        }

        public ParTypeStats getParType() {
            return parType;
        }

        public void setParType(ParTypeStats parType) {
            this.parType = parType;
        }

        public List<TrancheRegion> getParTrancheRegion() {
            return parTrancheRegion;
        }

        public void setParTrancheRegion(List<TrancheRegion> parTrancheRegion) {
            this.parTrancheRegion = parTrancheRegion;
        }
    }

    public static class ParTypeStats {
        private TypeCotisation communautaire;
        private TypeCotisation professionnelle;
        private TypeCotisation entreprise;

        // Getters & Setters
        public TypeCotisation getCommunautaire() {
            return communautaire;
        }

        public void setCommunautaire(TypeCotisation communautaire) {
            this.communautaire = communautaire;
        }

        public TypeCotisation getProfessionnelle() {
            return professionnelle;
        }

        public void setProfessionnelle(TypeCotisation professionnelle) {
            this.professionnelle = professionnelle;
        }

        public TypeCotisation getEntreprise() {
            return entreprise;
        }

        public void setEntreprise(TypeCotisation entreprise) {
            this.entreprise = entreprise;
        }
    }

    public static class TypeCotisation {
        private BigDecimal total;
        private BigDecimal moyenne;
        private long nombre;

        public TypeCotisation(BigDecimal total, BigDecimal moyenne, long nombre) {
            this.total = total;
            this.moyenne = moyenne;
            this.nombre = nombre;
        }

        // Getters & Setters
        public BigDecimal getTotal() {
            return total;
        }

        public void setTotal(BigDecimal total) {
            this.total = total;
        }

        public BigDecimal getMoyenne() {
            return moyenne;
        }

        public void setMoyenne(BigDecimal moyenne) {
            this.moyenne = moyenne;
        }

        public long getNombre() {
            return nombre;
        }

        public void setNombre(long nombre) {
            this.nombre = nombre;
        }
    }

    public static class TrancheRegion {
        private String regionNom;
        private BigDecimal total;
        private BigDecimal moyenne;

        public TrancheRegion(String regionNom, BigDecimal total, BigDecimal moyenne) {
            this.regionNom = regionNom;
            this.total = total;
            this.moyenne = moyenne;
        }

        // Getters & Setters
        public String getRegionNom() {
            return regionNom;
        }

        public void setRegionNom(String regionNom) {
            this.regionNom = regionNom;
        }

        public BigDecimal getTotal() {
            return total;
        }

        public void setTotal(BigDecimal total) {
            this.total = total;
        }

        public BigDecimal getMoyenne() {
            return moyenne;
        }

        public void setMoyenne(BigDecimal moyenne) {
            this.moyenne = moyenne;
        }
    }

    public static class AdherentsFinance {
        private long totalAdherents;
        private BigDecimal cotisationMoyenneParAdherent;

        // Getters & Setters
        public long getTotalAdherents() {
            return totalAdherents;
        }

        public void setTotalAdherents(long totalAdherents) {
            this.totalAdherents = totalAdherents;
        }

        public BigDecimal getCotisationMoyenneParAdherent() {
            return cotisationMoyenneParAdherent;
        }

        public void setCotisationMoyenneParAdherent(BigDecimal cotisationMoyenneParAdherent) {
            this.cotisationMoyenneParAdherent = cotisationMoyenneParAdherent;
        }
    }
}
