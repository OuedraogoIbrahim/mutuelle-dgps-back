package com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.dto;

public class ReferentielStatsDTO {
    private long mutuelles;
    private long federations;
    private long unions;
    private long total;

    public ReferentielStatsDTO() {
    }

    public ReferentielStatsDTO(long mutuelles, long federations, long unions) {
        this.mutuelles = mutuelles;
        this.federations = federations;
        this.unions = unions;
        this.total = mutuelles + federations + unions;
    }

    public long getMutuelles() {
        return mutuelles;
    }

    public void setMutuelles(long mutuelles) {
        this.mutuelles = mutuelles;
    }

    public long getFederations() {
        return federations;
    }

    public void setFederations(long federations) {
        this.federations = federations;
    }

    public long getUnions() {
        return unions;
    }

    public void setUnions(long unions) {
        this.unions = unions;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }
}
