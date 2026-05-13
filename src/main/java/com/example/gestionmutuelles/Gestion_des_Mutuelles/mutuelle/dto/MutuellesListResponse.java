package com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.dto;

import org.springframework.data.domain.Page;

/**
 * Réponse wrapper pour le listing des mutuelles avec statistiques
 */
public class MutuellesListResponse {

    private Stats stats;
    private Page<MutuelleResponse> data;

    public MutuellesListResponse(Stats stats, Page<MutuelleResponse> data) {
        this.stats = stats;
        this.data = data;
    }

    public Stats getStats() {
        return stats;
    }

    public void setStats(Stats stats) {
        this.stats = stats;
    }

    public Page<MutuelleResponse> getData() {
        return data;
    }

    public void setData(Page<MutuelleResponse> data) {
        this.data = data;
    }

    /**
     * Statistiques des mutuelles
     */
    public static class Stats {
        // Total mutuelles (COMMUNAUTAIRE + PROFESSIONNELLE uniquement)
        private long totalMutuelles;

        // Statistiques par type
        private TypeStats communautaire;
        private TypeStats professionnelle;

        public Stats() {
            this.communautaire = new TypeStats();
            this.professionnelle = new TypeStats();
        }

        public long getTotalMutuelles() {
            return totalMutuelles;
        }

        public void setTotalMutuelles(long totalMutuelles) {
            this.totalMutuelles = totalMutuelles;
        }

        public TypeStats getCommunautaire() {
            return communautaire;
        }

        public void setCommunautaire(TypeStats communautaire) {
            this.communautaire = communautaire;
        }

        public TypeStats getProfessionnelle() {
            return professionnelle;
        }

        public void setProfessionnelle(TypeStats professionnelle) {
            this.professionnelle = professionnelle;
        }
    }

    /**
     * Statistiques par type de mutuelle
     */
    public static class TypeStats {
        private long total;
        private long agreees;
        private long nonAgreees;

        public TypeStats() {
            this.total = 0;
            this.agreees = 0;
            this.nonAgreees = 0;
        }

        public long getTotal() {
            return total;
        }

        public void setTotal(long total) {
            this.total = total;
        }

        public long getAgreees() {
            return agreees;
        }

        public void setAgreees(long agreees) {
            this.agreees = agreees;
        }

        public long getNonAgreees() {
            return nonAgreees;
        }

        public void setNonAgreees(long nonAgreees) {
            this.nonAgreees = nonAgreees;
        }
    }
}
