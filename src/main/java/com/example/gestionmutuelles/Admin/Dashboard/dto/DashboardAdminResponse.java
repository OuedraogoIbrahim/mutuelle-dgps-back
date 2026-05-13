package com.example.gestionmutuelles.Admin.Dashboard.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO pour les statistiques du dashboard administrateur
 */
public class DashboardAdminResponse {

    // Statistiques globales
    private StatistiquesGlobales statistiquesGlobales;

    // Données pour les graphiques
    private BeneficiairesSixDerniersMois beneficiairesSixDerniersMois;
    private AdherentsSixDerniersMois adherentsSixDerniersMois;
    private MutuellesParCategorie mutuellesParCategorie;
    private List<RegionMutuelles> regionsAvecPlusDeMutuelles;
    private List<CotisationsMensuelle> cotisationsParMois;
    private List<MutuelleTopBeneficiaires> topMutuellesBeneficiaires;
    private List<MutuelleTopCotisations> topMutellesCotisations;
    private PrestationsStats prestationsStats;

    // Classes imbriquées pour les statistiques globales
    public static class StatistiquesGlobales {
        private long totalMutuelles;
        private long totalMutuellesAgrees;
        private long totalMutuellesNonAgrees;
        private long totalFederations;
        private long totalUnions;
        private long totalStructuresAccompagnement;
        private long totalRegions;
        private long totalCommunes;
        private long totalProvinces;
        private long totalActualitesPubliees;
        private long totalDocumentations;
        private long totalParrains;
        private long totalBeneficiaires;
        private long totalPersonnesACharge;
        private long totalAdherents;
        private long totalCentresSante;
        private UtilisateursStats utilisateurs;
        private CentresSanteStats centresSante;
        private ConventionsStats conventions;

        // Getters et Setters
        public long getTotalMutuelles() {
            return totalMutuelles;
        }

        public void setTotalMutuelles(long totalMutuelles) {
            this.totalMutuelles = totalMutuelles;
        }

        public long getTotalMutuellesAgrees() {
            return totalMutuellesAgrees;
        }

        public void setTotalMutuellesAgrees(long totalMutuellesAgrees) {
            this.totalMutuellesAgrees = totalMutuellesAgrees;
        }

        public long getTotalMutuellesNonAgrees() {
            return totalMutuellesNonAgrees;
        }

        public void setTotalMutuellesNonAgrees(long totalMutuellesNonAgrees) {
            this.totalMutuellesNonAgrees = totalMutuellesNonAgrees;
        }

        public long getTotalFederations() {
            return totalFederations;
        }

        public void setTotalFederations(long totalFederations) {
            this.totalFederations = totalFederations;
        }

        public long getTotalUnions() {
            return totalUnions;
        }

        public void setTotalUnions(long totalUnions) {
            this.totalUnions = totalUnions;
        }

        public long getTotalStructuresAccompagnement() {
            return totalStructuresAccompagnement;
        }

        public void setTotalStructuresAccompagnement(long totalStructuresAccompagnement) {
            this.totalStructuresAccompagnement = totalStructuresAccompagnement;
        }

        public long getTotalRegions() {
            return totalRegions;
        }

        public void setTotalRegions(long totalRegions) {
            this.totalRegions = totalRegions;
        }

        public long getTotalCommunes() {
            return totalCommunes;
        }

        public void setTotalCommunes(long totalCommunes) {
            this.totalCommunes = totalCommunes;
        }

        public long getTotalProvinces() {
            return totalProvinces;
        }

        public void setTotalProvinces(long totalProvinces) {
            this.totalProvinces = totalProvinces;
        }

        public long getTotalActualitesPubliees() {
            return totalActualitesPubliees;
        }

        public void setTotalActualitesPubliees(long totalActualitesPubliees) {
            this.totalActualitesPubliees = totalActualitesPubliees;
        }

        public long getTotalDocumentations() {
            return totalDocumentations;
        }

        public void setTotalDocumentations(long totalDocumentations) {
            this.totalDocumentations = totalDocumentations;
        }

        public long getTotalParrains() {
            return totalParrains;
        }

        public void setTotalParrains(long totalParrains) {
            this.totalParrains = totalParrains;
        }

        public long getTotalBeneficiaires() {
            return totalBeneficiaires;
        }

        public void setTotalBeneficiaires(long totalBeneficiaires) {
            this.totalBeneficiaires = totalBeneficiaires;
        }

        public long getTotalPersonnesACharge() {
            return totalPersonnesACharge;
        }

        public void setTotalPersonnesACharge(long totalPersonnesACharge) {
            this.totalPersonnesACharge = totalPersonnesACharge;
        }

        public long getTotalAdherents() {
            return totalAdherents;
        }

        public void setTotalAdherents(long totalAdherents) {
            this.totalAdherents = totalAdherents;
        }

        public long getTotalCentresSante() {
            return totalCentresSante;
        }

        public void setTotalCentresSante(long totalCentresSante) {
            this.totalCentresSante = totalCentresSante;
        }

        public UtilisateursStats getUtilisateurs() {
            return utilisateurs;
        }

        public void setUtilisateurs(UtilisateursStats utilisateurs) {
            this.utilisateurs = utilisateurs;
        }

        public CentresSanteStats getCentresSante() {
            return centresSante;
        }

        public void setCentresSante(CentresSanteStats centresSante) {
            this.centresSante = centresSante;
        }

        public ConventionsStats getConventions() {
            return conventions;
        }

        public void setConventions(ConventionsStats conventions) {
            this.conventions = conventions;
        }
    }

    // Adhérents des 6 derniers mois
    public static class BeneficiairesSixDerniersMois {
        private List<MoisData> donnees;

        public List<MoisData> getDonnees() {
            return donnees;
        }

        public void setDonnees(List<MoisData> donnees) {
            this.donnees = donnees;
        }

        public static class MoisData {
            private String mois; // Format: "2026-01", "2026-02", etc.
            private String moisNom; // Format: "Janvier 2026", "Février 2026", etc.
            private long nombre; // Adhérents + Personnes à charge

            public MoisData(String mois, String moisNom, long nombre) {
                this.mois = mois;
                this.moisNom = moisNom;
                this.nombre = nombre;
            }

            public String getMois() {
                return mois;
            }

            public void setMois(String mois) {
                this.mois = mois;
            }

            public String getMoisNom() {
                return moisNom;
            }

            public void setMoisNom(String moisNom) {
                this.moisNom = moisNom;
            }

            public long getNombre() {
                return nombre;
            }

            public void setNombre(long nombre) {
                this.nombre = nombre;
            }
        }
    }

    public static class AdherentsSixDerniersMois {
        private List<MoisData> donnees;

        public List<MoisData> getDonnees() {
            return donnees;
        }

        public void setDonnees(List<MoisData> donnees) {
            this.donnees = donnees;
        }

        public static class MoisData {
            private String mois; // Format: "2026-01", "2026-02", etc.
            private String moisNom; // Format: "Janvier 2026", "Février 2026", etc.
            private long nombreAdherents; // Adhérents uniquement

            public MoisData(String mois, String moisNom, long nombreAdherents) {
                this.mois = mois;
                this.moisNom = moisNom;
                this.nombreAdherents = nombreAdherents;
            }

            public String getMois() {
                return mois;
            }

            public void setMois(String mois) {
                this.mois = mois;
            }

            public String getMoisNom() {
                return moisNom;
            }

            public void setMoisNom(String moisNom) {
                this.moisNom = moisNom;
            }

            public long getNombreAdherents() {
                return nombreAdherents;
            }

            public void setNombreAdherents(long nombreAdherents) {
                this.nombreAdherents = nombreAdherents;
            }
        }
    }

    // Mutuelles par catégorie
    public static class MutuellesParCategorie {
        private long communautaire;
        private long professionnelle;
        private long initiativeMutualiste;
        private long autre;

        public long getCommunautaire() {
            return communautaire;
        }

        public void setCommunautaire(long communautaire) {
            this.communautaire = communautaire;
        }

        public long getProfessionnelle() {
            return professionnelle;
        }

        public void setProfessionnelle(long professionnelle) {
            this.professionnelle = professionnelle;
        }

        public long getInitiativeMutualiste() {
            return initiativeMutualiste;
        }

        public void setInitiativeMutualiste(long initiativeMutualiste) {
            this.initiativeMutualiste = initiativeMutualiste;
        }

        public long getAutre() {
            return autre;
        }

        public void setAutre(long autre) {
            this.autre = autre;
        }
    }

    // Régions avec le plus de mutuelles
    public static class RegionMutuelles {
        private String regionNom;
        private long nombreMutuelles;

        public RegionMutuelles(String regionNom, long nombreMutuelles) {
            this.regionNom = regionNom;
            this.nombreMutuelles = nombreMutuelles;
        }

        public String getRegionNom() {
            return regionNom;
        }

        public void setRegionNom(String regionNom) {
            this.regionNom = regionNom;
        }

        public long getNombreMutuelles() {
            return nombreMutuelles;
        }

        public void setNombreMutuelles(long nombreMutuelles) {
            this.nombreMutuelles = nombreMutuelles;
        }
    }

    // Cotisations mensuelles
    public static class CotisationsMensuelle {
        private String mois; // Format: "2026-01", "2026-02", etc.
        private String moisNom; // Format: "Janvier", "Février", etc.
        private BigDecimal montantTotal;

        public CotisationsMensuelle(String mois, String moisNom, BigDecimal montantTotal) {
            this.mois = mois;
            this.moisNom = moisNom;
            this.montantTotal = montantTotal;
        }

        public String getMois() {
            return mois;
        }

        public void setMois(String mois) {
            this.mois = mois;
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
    }

    // Statistiques des utilisateurs
    public static class UtilisateursStats {
        private long total;
        private long actifs;
        private long inactifs;
        private java.util.Map<String, Long> parRole;
        private long nouveauxCeMois;

        public long getTotal() {
            return total;
        }

        public void setTotal(long total) {
            this.total = total;
        }

        public long getActifs() {
            return actifs;
        }

        public void setActifs(long actifs) {
            this.actifs = actifs;
        }

        public long getInactifs() {
            return inactifs;
        }

        public void setInactifs(long inactifs) {
            this.inactifs = inactifs;
        }

        public java.util.Map<String, Long> getParRole() {
            return parRole;
        }

        public void setParRole(java.util.Map<String, Long> parRole) {
            this.parRole = parRole;
        }

        public long getNouveauxCeMois() {
            return nouveauxCeMois;
        }

        public void setNouveauxCeMois(long nouveauxCeMois) {
            this.nouveauxCeMois = nouveauxCeMois;
        }
    }

    // Statistiques des centres de santé
    public static class CentresSanteStats {
        private long total;
        private long actifs;
        private long inactifs;
        private java.util.Map<String, Long> parStatut;

        public long getTotal() {
            return total;
        }

        public void setTotal(long total) {
            this.total = total;
        }

        public long getActifs() {
            return actifs;
        }

        public void setActifs(long actifs) {
            this.actifs = actifs;
        }

        public long getInactifs() {
            return inactifs;
        }

        public void setInactifs(long inactifs) {
            this.inactifs = inactifs;
        }

        public java.util.Map<String, Long> getParStatut() {
            return parStatut;
        }

        public void setParStatut(java.util.Map<String, Long> parStatut) {
            this.parStatut = parStatut;
        }
    }

    // Statistiques des conventions
    public static class ConventionsStats {
        private long total;
        private long actives;
        private long inactives;
        private java.util.Map<String, Long> parStatut;

        public long getTotal() {
            return total;
        }

        public void setTotal(long total) {
            this.total = total;
        }

        public long getActives() {
            return actives;
        }

        public void setActives(long actives) {
            this.actives = actives;
        }

        public long getInactives() {
            return inactives;
        }

        public void setInactives(long inactives) {
            this.inactives = inactives;
        }

        public java.util.Map<String, Long> getParStatut() {
            return parStatut;
        }

        public void setParStatut(java.util.Map<String, Long> parStatut) {
            this.parStatut = parStatut;
        }
    }

    // Top 5 mutuelles par bénéficiaires
    public static class MutuelleTopBeneficiaires {
        private String mutuelleId;
        private String mutuelleNom;
        private long nombreBeneficiaires;
        private long nombreAdherents;
        private long nombrePersonnesACharge;

        public MutuelleTopBeneficiaires(String mutuelleId, String mutuelleNom, long nombreBeneficiaires,
                long nombreAdherents, long nombrePersonnesACharge) {
            this.mutuelleId = mutuelleId;
            this.mutuelleNom = mutuelleNom;
            this.nombreBeneficiaires = nombreBeneficiaires;
            this.nombreAdherents = nombreAdherents;
            this.nombrePersonnesACharge = nombrePersonnesACharge;
        }

        public String getMutuelleId() {
            return mutuelleId;
        }

        public void setMutuelleId(String mutuelleId) {
            this.mutuelleId = mutuelleId;
        }

        public String getMutuelleNom() {
            return mutuelleNom;
        }

        public void setMutuelleNom(String mutuelleNom) {
            this.mutuelleNom = mutuelleNom;
        }

        public long getNombreBeneficiaires() {
            return nombreBeneficiaires;
        }

        public void setNombreBeneficiaires(long nombreBeneficiaires) {
            this.nombreBeneficiaires = nombreBeneficiaires;
        }

        public long getNombreAdherents() {
            return nombreAdherents;
        }

        public void setNombreAdherents(long nombreAdherents) {
            this.nombreAdherents = nombreAdherents;
        }

        public long getNombrePersonnesACharge() {
            return nombrePersonnesACharge;
        }

        public void setNombrePersonnesACharge(long nombrePersonnesACharge) {
            this.nombrePersonnesACharge = nombrePersonnesACharge;
        }
    }

    // Top 5 mutuelles par cotisations payées
    public static class MutuelleTopCotisations {
        private String mutuelleId;
        private String mutuelleNom;
        private BigDecimal montantCotisationPaye;

        public MutuelleTopCotisations(String mutuelleId, String mutuelleNom, BigDecimal montantCotisationPaye) {
            this.mutuelleId = mutuelleId;
            this.mutuelleNom = mutuelleNom;
            this.montantCotisationPaye = montantCotisationPaye;
        }

        public String getMutuelleId() {
            return mutuelleId;
        }

        public void setMutuelleId(String mutuelleId) {
            this.mutuelleId = mutuelleId;
        }

        public String getMutuelleNom() {
            return mutuelleNom;
        }

        public void setMutuelleNom(String mutuelleNom) {
            this.mutuelleNom = mutuelleNom;
        }

        public BigDecimal getMontantCotisationPaye() {
            return montantCotisationPaye;
        }

        public void setMontantCotisationPaye(BigDecimal montantCotisationPaye) {
            this.montantCotisationPaye = montantCotisationPaye;
        }
    }

    // Getters et Setters principaux
    public StatistiquesGlobales getStatistiquesGlobales() {
        return statistiquesGlobales;
    }

    public void setStatistiquesGlobales(StatistiquesGlobales statistiquesGlobales) {
        this.statistiquesGlobales = statistiquesGlobales;
    }

    public BeneficiairesSixDerniersMois getBeneficiairesSixDerniersMois() {
        return beneficiairesSixDerniersMois;
    }

    public void setBeneficiairesSixDerniersMois(BeneficiairesSixDerniersMois beneficiairesSixDerniersMois) {
        this.beneficiairesSixDerniersMois = beneficiairesSixDerniersMois;
    }

    public AdherentsSixDerniersMois getAdherentsSixDerniersMois() {
        return adherentsSixDerniersMois;
    }

    public void setAdherentsSixDerniersMois(AdherentsSixDerniersMois adherentsSixDerniersMois) {
        this.adherentsSixDerniersMois = adherentsSixDerniersMois;
    }

    public MutuellesParCategorie getMutuellesParCategorie() {
        return mutuellesParCategorie;
    }

    public void setMutuellesParCategorie(MutuellesParCategorie mutuellesParCategorie) {
        this.mutuellesParCategorie = mutuellesParCategorie;
    }

    public List<RegionMutuelles> getRegionsAvecPlusDeMutuelles() {
        return regionsAvecPlusDeMutuelles;
    }

    public void setRegionsAvecPlusDeMutuelles(List<RegionMutuelles> regionsAvecPlusDeMutuelles) {
        this.regionsAvecPlusDeMutuelles = regionsAvecPlusDeMutuelles;
    }

    public List<CotisationsMensuelle> getCotisationsParMois() {
        return cotisationsParMois;
    }

    public void setCotisationsParMois(List<CotisationsMensuelle> cotisationsParMois) {
        this.cotisationsParMois = cotisationsParMois;
    }

    public List<MutuelleTopBeneficiaires> getTopMutuellesBeneficiaires() {
        return topMutuellesBeneficiaires;
    }

    public void setTopMutuellesBeneficiaires(List<MutuelleTopBeneficiaires> topMutuellesBeneficiaires) {
        this.topMutuellesBeneficiaires = topMutuellesBeneficiaires;
    }

    public List<MutuelleTopCotisations> getTopMutellesCotisations() {
        return topMutellesCotisations;
    }

    public void setTopMutellesCotisations(List<MutuelleTopCotisations> topMutellesCotisations) {
        this.topMutellesCotisations = topMutellesCotisations;
    }

    public PrestationsStats getPrestationsStats() {
        return prestationsStats;
    }

    public void setPrestationsStats(PrestationsStats prestationsStats) {
        this.prestationsStats = prestationsStats;
    }
}
