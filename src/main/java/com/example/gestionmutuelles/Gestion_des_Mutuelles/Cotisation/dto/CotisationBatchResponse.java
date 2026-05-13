package com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.dto;

import java.util.List;

/**
 * Réponse pour la création de cotisations en batch
 */
public class CotisationBatchResponse {

    private boolean success;
    private String message;
    private List<CotisationDTO> data;
    private List<CotisationErreurInfo> erreurs;
    private StatistiquesBatch statistiques;

    // Nested class for statistics
    public static class StatistiquesBatch {
        private int totalSoumis;
        private int cotisationsCreees;
        private int cotisationsEchouees;

        public StatistiquesBatch(int totalSoumis, int cotisationsCreees, int cotisationsEchouees) {
            this.totalSoumis = totalSoumis;
            this.cotisationsCreees = cotisationsCreees;
            this.cotisationsEchouees = cotisationsEchouees;
        }

        // Getters
        public int getTotalSoumis() {
            return totalSoumis;
        }

        public int getCotisationsCreees() {
            return cotisationsCreees;
        }

        public int getCotisationsEchouees() {
            return cotisationsEchouees;
        }
    }

    // Constructors
    public CotisationBatchResponse() {
    }

    public CotisationBatchResponse(boolean success, String message, List<CotisationDTO> data,
            List<CotisationErreurInfo> erreurs, StatistiquesBatch statistiques) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.erreurs = erreurs;
        this.statistiques = statistiques;
    }

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<CotisationDTO> getData() {
        return data;
    }

    public void setData(List<CotisationDTO> data) {
        this.data = data;
    }

    public List<CotisationErreurInfo> getErreurs() {
        return erreurs;
    }

    public void setErreurs(List<CotisationErreurInfo> erreurs) {
        this.erreurs = erreurs;
    }

    public StatistiquesBatch getStatistiques() {
        return statistiques;
    }

    public void setStatistiques(StatistiquesBatch statistiques) {
        this.statistiques = statistiques;
    }
}
