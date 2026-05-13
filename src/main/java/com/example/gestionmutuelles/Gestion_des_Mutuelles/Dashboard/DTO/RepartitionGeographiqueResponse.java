package com.example.gestionmutuelles.Gestion_des_Mutuelles.Dashboard.DTO;

import java.util.List;
import java.util.UUID;

/**
 * DTO pour la répartition géographique des mutuelles
 */
public class RepartitionGeographiqueResponse {

    private List<RegionDetail> regions;
    private Totaux totaux;

    // Getters & Setters
    public List<RegionDetail> getRegions() {
        return regions;
    }

    public void setRegions(List<RegionDetail> regions) {
        this.regions = regions;
    }

    public Totaux getTotaux() {
        return totaux;
    }

    public void setTotaux(Totaux totaux) {
        this.totaux = totaux;
    }

    public static class RegionDetail {
        private UUID regionId;
        private String regionNom;
        private long totalMutuelles;
        private long mutuellesActives;
        private long mutuellesAgreees;
        private long totalAdherents;
        private List<ProvinceDetail> provinces;

        // Getters & Setters
        public UUID getRegionId() {
            return regionId;
        }

        public void setRegionId(UUID regionId) {
            this.regionId = regionId;
        }

        public String getRegionNom() {
            return regionNom;
        }

        public void setRegionNom(String regionNom) {
            this.regionNom = regionNom;
        }

        public long getTotalMutuelles() {
            return totalMutuelles;
        }

        public void setTotalMutuelles(long totalMutuelles) {
            this.totalMutuelles = totalMutuelles;
        }

        public long getMutuellesActives() {
            return mutuellesActives;
        }

        public void setMutuellesActives(long mutuellesActives) {
            this.mutuellesActives = mutuellesActives;
        }

        public long getMutuellesAgreees() {
            return mutuellesAgreees;
        }

        public void setMutuellesAgreees(long mutuellesAgreees) {
            this.mutuellesAgreees = mutuellesAgreees;
        }

        public long getTotalAdherents() {
            return totalAdherents;
        }

        public void setTotalAdherents(long totalAdherents) {
            this.totalAdherents = totalAdherents;
        }

        public List<ProvinceDetail> getProvinces() {
            return provinces;
        }

        public void setProvinces(List<ProvinceDetail> provinces) {
            this.provinces = provinces;
        }
    }

    public static class ProvinceDetail {
        private UUID provinceId;
        private String provinceNom;
        private long totalMutuelles;
        private long mutuellesActives;
        private List<CommuneDetail> communes;

        // Getters & Setters
        public UUID getProvinceId() {
            return provinceId;
        }

        public void setProvinceId(UUID provinceId) {
            this.provinceId = provinceId;
        }

        public String getProvinceNom() {
            return provinceNom;
        }

        public void setProvinceNom(String provinceNom) {
            this.provinceNom = provinceNom;
        }

        public long getTotalMutuelles() {
            return totalMutuelles;
        }

        public void setTotalMutuelles(long totalMutuelles) {
            this.totalMutuelles = totalMutuelles;
        }

        public long getMutuellesActives() {
            return mutuellesActives;
        }

        public void setMutuellesActives(long mutuellesActives) {
            this.mutuellesActives = mutuellesActives;
        }

        public List<CommuneDetail> getCommunes() {
            return communes;
        }

        public void setCommunes(List<CommuneDetail> communes) {
            this.communes = communes;
        }
    }

    public static class CommuneDetail {
        private UUID communeId;
        private String communeNom;
        private long totalMutuelles;
        private long mutuellesActives;

        // Getters & Setters
        public UUID getCommuneId() {
            return communeId;
        }

        public void setCommuneId(UUID communeId) {
            this.communeId = communeId;
        }

        public String getCommuneNom() {
            return communeNom;
        }

        public void setCommuneNom(String communeNom) {
            this.communeNom = communeNom;
        }

        public long getTotalMutuelles() {
            return totalMutuelles;
        }

        public void setTotalMutuelles(long totalMutuelles) {
            this.totalMutuelles = totalMutuelles;
        }

        public long getMutuellesActives() {
            return mutuellesActives;
        }

        public void setMutuellesActives(long mutuellesActives) {
            this.mutuellesActives = mutuellesActives;
        }
    }

    public static class Totaux {
        private long mutuelles;
        private long adherents;
        private long regions;
        private long provinces;
        private long communes;

        // Getters & Setters
        public long getMutuelles() {
            return mutuelles;
        }

        public void setMutuelles(long mutuelles) {
            this.mutuelles = mutuelles;
        }

        public long getAdherents() {
            return adherents;
        }

        public void setAdherents(long adherents) {
            this.adherents = adherents;
        }

        public long getRegions() {
            return regions;
        }

        public void setRegions(long regions) {
            this.regions = regions;
        }

        public long getProvinces() {
            return provinces;
        }

        public void setProvinces(long provinces) {
            this.provinces = provinces;
        }

        public long getCommunes() {
            return communes;
        }

        public void setCommunes(long communes) {
            this.communes = communes;
        }
    }
}
