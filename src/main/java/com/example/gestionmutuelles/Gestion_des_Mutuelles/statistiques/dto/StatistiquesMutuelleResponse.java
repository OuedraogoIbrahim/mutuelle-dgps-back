package com.example.gestionmutuelles.Gestion_des_Mutuelles.statistiques.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * DTO pour les statistiques complètes d'une mutuelle
 */
public class StatistiquesMutuelleResponse {

    // Informations de base de la mutuelle
    private InfosMutuelle mutuelle;

    // Statistiques générales
    private StatistiquesGenerales statistiques;

    // Statistiques par système d'adhésion
    private List<SystemeAdhesionStats> systemesAdhesion;

    // Évolution des adhésions (pour courbes)
    private List<EvolutionMensuelle> evolutionAdhesions;

    // Statistiques des packs de soins
    private StatistiquesPacksSoins packsSoins;

    // Statistiques des prestations
    private StatistiquesPrestations prestations;

    // Statistiques géographiques
    private StatistiquesGeographiques geographie;

    // Statistiques financières
    private StatistiquesFinancieres finances;

    // Statistiques de cotisations
    private StatistiquesCotisations cotisations;

    // Statistiques de santé (conventions, actes)
    private StatistiquesSante sante;

    // Classes imbriquées

    public static class InfosMutuelle {
        private String id;
        private String nom;
        private String sigle;
        private String numeroAgrement;
        private LocalDate dateAgrement;
        private Boolean estAgreee;
        private String categorie;
        private String region;
        private String email;
        private String telephone;

        // Getters & Setters
        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public String getSigle() {
            return sigle;
        }

        public void setSigle(String sigle) {
            this.sigle = sigle;
        }

        public String getNumeroAgrement() {
            return numeroAgrement;
        }

        public void setNumeroAgrement(String numeroAgrement) {
            this.numeroAgrement = numeroAgrement;
        }

        public LocalDate getDateAgrement() {
            return dateAgrement;
        }

        public void setDateAgrement(LocalDate dateAgrement) {
            this.dateAgrement = dateAgrement;
        }

        public Boolean getEstAgreee() {
            return estAgreee;
        }

        public void setEstAgreee(Boolean estAgreee) {
            this.estAgreee = estAgreee;
        }

        public String getCategorie() {
            return categorie;
        }

        public void setCategorie(String categorie) {
            this.categorie = categorie;
        }

        public String getRegion() {
            return region;
        }

        public void setRegion(String region) {
            this.region = region;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getTelephone() {
            return telephone;
        }

        public void setTelephone(String telephone) {
            this.telephone = telephone;
        }
    }

    public static class StatistiquesGenerales {
        private long nombreAdherents;
        private long nombreAdherentsActifs;
        private long nombreAdherentsInactifs;
        private long nombreAdherentsSuspendus;
        private long nombrePersonnesACharge;
        private long nombrePersonnesAChargeActives;
        private long nombreTotalBeneficiaires;
        private long nombreParrains;
        private long nombreLocalites;
        private long nombreSystemesAdhesion;

        // Getters & Setters
        public long getNombreAdherents() {
            return nombreAdherents;
        }

        public void setNombreAdherents(long nombreAdherents) {
            this.nombreAdherents = nombreAdherents;
        }

        public long getNombreAdherentsActifs() {
            return nombreAdherentsActifs;
        }

        public void setNombreAdherentsActifs(long nombreAdherentsActifs) {
            this.nombreAdherentsActifs = nombreAdherentsActifs;
        }

        public long getNombreAdherentsInactifs() {
            return nombreAdherentsInactifs;
        }

        public void setNombreAdherentsInactifs(long nombreAdherentsInactifs) {
            this.nombreAdherentsInactifs = nombreAdherentsInactifs;
        }

        public long getNombreAdherentsSuspendus() {
            return nombreAdherentsSuspendus;
        }

        public void setNombreAdherentsSuspendus(long nombreAdherentsSuspendus) {
            this.nombreAdherentsSuspendus = nombreAdherentsSuspendus;
        }

        public long getNombrePersonnesACharge() {
            return nombrePersonnesACharge;
        }

        public void setNombrePersonnesACharge(long nombrePersonnesACharge) {
            this.nombrePersonnesACharge = nombrePersonnesACharge;
        }

        public long getNombrePersonnesAChargeActives() {
            return nombrePersonnesAChargeActives;
        }

        public void setNombrePersonnesAChargeActives(long nombrePersonnesAChargeActives) {
            this.nombrePersonnesAChargeActives = nombrePersonnesAChargeActives;
        }

        public long getNombreTotalBeneficiaires() {
            return nombreTotalBeneficiaires;
        }

        public void setNombreTotalBeneficiaires(long nombreTotalBeneficiaires) {
            this.nombreTotalBeneficiaires = nombreTotalBeneficiaires;
        }

        public long getNombreParrains() {
            return nombreParrains;
        }

        public void setNombreParrains(long nombreParrains) {
            this.nombreParrains = nombreParrains;
        }

        public long getNombreLocalites() {
            return nombreLocalites;
        }

        public void setNombreLocalites(long nombreLocalites) {
            this.nombreLocalites = nombreLocalites;
        }

        public long getNombreSystemesAdhesion() {
            return nombreSystemesAdhesion;
        }

        public void setNombreSystemesAdhesion(long nombreSystemesAdhesion) {
            this.nombreSystemesAdhesion = nombreSystemesAdhesion;
        }
    }

    public static class SystemeAdhesionStats {
        private String id;
        private String nom;
        private String type;
        private BigDecimal montantAdhesion;
        private BigDecimal montantCotisation;
        private long nombreAdherents;
        private long nombrePersonnesACharge;

        // Getters & Setters
        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public BigDecimal getMontantAdhesion() {
            return montantAdhesion;
        }

        public void setMontantAdhesion(BigDecimal montantAdhesion) {
            this.montantAdhesion = montantAdhesion;
        }

        public BigDecimal getMontantCotisation() {
            return montantCotisation;
        }

        public void setMontantCotisation(BigDecimal montantCotisation) {
            this.montantCotisation = montantCotisation;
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

    public static class EvolutionMensuelle {
        private String mois; // Format: "2026-01"
        private long nouveauxAdherents;
        private long nouvellesPersonnesACharge;
        private long totalBeneficiaires;

        // Getters & Setters
        public String getMois() {
            return mois;
        }

        public void setMois(String mois) {
            this.mois = mois;
        }

        public long getNouveauxAdherents() {
            return nouveauxAdherents;
        }

        public void setNouveauxAdherents(long nouveauxAdherents) {
            this.nouveauxAdherents = nouveauxAdherents;
        }

        public long getNouvellesPersonnesACharge() {
            return nouvellesPersonnesACharge;
        }

        public void setNouvellesPersonnesACharge(long nouvellesPersonnesACharge) {
            this.nouvellesPersonnesACharge = nouvellesPersonnesACharge;
        }

        public long getTotalBeneficiaires() {
            return totalBeneficiaires;
        }

        public void setTotalBeneficiaires(long totalBeneficiaires) {
            this.totalBeneficiaires = totalBeneficiaires;
        }
    }

    public static class StatistiquesPacksSoins {
        private long nombrePacksTotal;
        private long nombrePacksActifs;
        private List<PackSoinStats> packs;

        public static class PackSoinStats {
            private String id;
            private String code;
            private String nom;
            private BigDecimal montantCotisation;
            private String periodicite;
            private Boolean actif;
            private int nombrePrestations;
            private long nombreSouscriptions;

            // Getters & Setters
            public String getId() {
                return id;
            }

            public void setId(String id) {
                this.id = id;
            }

            public String getCode() {
                return code;
            }

            public void setCode(String code) {
                this.code = code;
            }

            public String getNom() {
                return nom;
            }

            public void setNom(String nom) {
                this.nom = nom;
            }

            public BigDecimal getMontantCotisation() {
                return montantCotisation;
            }

            public void setMontantCotisation(BigDecimal montantCotisation) {
                this.montantCotisation = montantCotisation;
            }

            public String getPeriodicite() {
                return periodicite;
            }

            public void setPeriodicite(String periodicite) {
                this.periodicite = periodicite;
            }

            public Boolean getActif() {
                return actif;
            }

            public void setActif(Boolean actif) {
                this.actif = actif;
            }

            public int getNombrePrestations() {
                return nombrePrestations;
            }

            public void setNombrePrestations(int nombrePrestations) {
                this.nombrePrestations = nombrePrestations;
            }

            public long getNombreSouscriptions() {
                return nombreSouscriptions;
            }

            public void setNombreSouscriptions(long nombreSouscriptions) {
                this.nombreSouscriptions = nombreSouscriptions;
            }
        }

        // Getters & Setters
        public long getNombrePacksTotal() {
            return nombrePacksTotal;
        }

        public void setNombrePacksTotal(long nombrePacksTotal) {
            this.nombrePacksTotal = nombrePacksTotal;
        }

        public long getNombrePacksActifs() {
            return nombrePacksActifs;
        }

        public void setNombrePacksActifs(long nombrePacksActifs) {
            this.nombrePacksActifs = nombrePacksActifs;
        }

        public List<PackSoinStats> getPacks() {
            return packs;
        }

        public void setPacks(List<PackSoinStats> packs) {
            this.packs = packs;
        }
    }

    public static class StatistiquesPrestations {
        private long nombrePrestationsTotal;
        private long nombrePrestationsActives;
        private RepartitionParCategorie repartitionCategories;

        public static class RepartitionParCategorie {
            private long consultation;
            private long analyse;
            private long hospitalisation;
            private long acte;
            private long medicament;

            // Getters & Setters
            public long getConsultation() {
                return consultation;
            }

            public void setConsultation(long consultation) {
                this.consultation = consultation;
            }

            public long getAnalyse() {
                return analyse;
            }

            public void setAnalyse(long analyse) {
                this.analyse = analyse;
            }

            public long getHospitalisation() {
                return hospitalisation;
            }

            public void setHospitalisation(long hospitalisation) {
                this.hospitalisation = hospitalisation;
            }

            public long getActe() {
                return acte;
            }

            public void setActe(long acte) {
                this.acte = acte;
            }

            public long getMedicament() {
                return medicament;
            }

            public void setMedicament(long medicament) {
                this.medicament = medicament;
            }
        }

        // Getters & Setters
        public long getNombrePrestationsTotal() {
            return nombrePrestationsTotal;
        }

        public void setNombrePrestationsTotal(long nombrePrestationsTotal) {
            this.nombrePrestationsTotal = nombrePrestationsTotal;
        }

        public long getNombrePrestationsActives() {
            return nombrePrestationsActives;
        }

        public void setNombrePrestationsActives(long nombrePrestationsActives) {
            this.nombrePrestationsActives = nombrePrestationsActives;
        }

        public RepartitionParCategorie getRepartitionCategories() {
            return repartitionCategories;
        }

        public void setRepartitionCategories(RepartitionParCategorie repartitionCategories) {
            this.repartitionCategories = repartitionCategories;
        }
    }

    public static class StatistiquesGeographiques {
        private List<LocaliteStats> localites;

        public static class LocaliteStats {
            private String id;
            private String nom;
            private String commune;
            private String province;
            private long nombreAdherents;
            private long nombrePersonnesACharge;

            // Getters & Setters
            public String getId() {
                return id;
            }

            public void setId(String id) {
                this.id = id;
            }

            public String getNom() {
                return nom;
            }

            public void setNom(String nom) {
                this.nom = nom;
            }

            public String getCommune() {
                return commune;
            }

            public void setCommune(String commune) {
                this.commune = commune;
            }

            public String getProvince() {
                return province;
            }

            public void setProvince(String province) {
                this.province = province;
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

        // Getters & Setters
        public List<LocaliteStats> getLocalites() {
            return localites;
        }

        public void setLocalites(List<LocaliteStats> localites) {
            this.localites = localites;
        }
    }

    public static class StatistiquesFinancieres {
        private BigDecimal totalAdhesionsEncaissees;
        private BigDecimal totalCotisationsEncaissees;
        private BigDecimal montantTotalEncaisse;
        private BigDecimal montantCotisationMensuelleAttendue;

        // Getters & Setters
        public BigDecimal getTotalAdhesionsEncaissees() {
            return totalAdhesionsEncaissees;
        }

        public void setTotalAdhesionsEncaissees(BigDecimal totalAdhesionsEncaissees) {
            this.totalAdhesionsEncaissees = totalAdhesionsEncaissees;
        }

        public BigDecimal getTotalCotisationsEncaissees() {
            return totalCotisationsEncaissees;
        }

        public void setTotalCotisationsEncaissees(BigDecimal totalCotisationsEncaissees) {
            this.totalCotisationsEncaissees = totalCotisationsEncaissees;
        }

        public BigDecimal getMontantTotalEncaisse() {
            return montantTotalEncaisse;
        }

        public void setMontantTotalEncaisse(BigDecimal montantTotalEncaisse) {
            this.montantTotalEncaisse = montantTotalEncaisse;
        }

        public BigDecimal getMontantCotisationMensuelleAttendue() {
            return montantCotisationMensuelleAttendue;
        }

        public void setMontantCotisationMensuelleAttendue(BigDecimal montantCotisationMensuelleAttendue) {
            this.montantCotisationMensuelleAttendue = montantCotisationMensuelleAttendue;
        }
    }

    public static class StatistiquesCotisations {
        private long nombreTotalCotisations;
        private long cotisationsEnRegle;
        private long cotisationsEnRetard;
        private List<CotisationMensuelle> evolutionCotisations;

        public static class CotisationMensuelle {
            private String mois;
            private long nombreCotisations;
            private BigDecimal montantTotal;

            // Getters & Setters
            public String getMois() {
                return mois;
            }

            public void setMois(String mois) {
                this.mois = mois;
            }

            public long getNombreCotisations() {
                return nombreCotisations;
            }

            public void setNombreCotisations(long nombreCotisations) {
                this.nombreCotisations = nombreCotisations;
            }

            public BigDecimal getMontantTotal() {
                return montantTotal;
            }

            public void setMontantTotal(BigDecimal montantTotal) {
                this.montantTotal = montantTotal;
            }
        }

        // Getters & Setters
        public long getNombreTotalCotisations() {
            return nombreTotalCotisations;
        }

        public void setNombreTotalCotisations(long nombreTotalCotisations) {
            this.nombreTotalCotisations = nombreTotalCotisations;
        }

        public long getCotisationsEnRegle() {
            return cotisationsEnRegle;
        }

        public void setCotisationsEnRegle(long cotisationsEnRegle) {
            this.cotisationsEnRegle = cotisationsEnRegle;
        }

        public long getCotisationsEnRetard() {
            return cotisationsEnRetard;
        }

        public void setCotisationsEnRetard(long cotisationsEnRetard) {
            this.cotisationsEnRetard = cotisationsEnRetard;
        }

        public List<CotisationMensuelle> getEvolutionCotisations() {
            return evolutionCotisations;
        }

        public void setEvolutionCotisations(List<CotisationMensuelle> evolutionCotisations) {
            this.evolutionCotisations = evolutionCotisations;
        }
    }

    public static class StatistiquesSante {
        private long nombreConventions;
        private long nombreCentresSante;
        private long nombreActesMedicaux;
        private long nombreBordereaux;
        private BigDecimal montantTotalActes;

        // Getters & Setters
        public long getNombreConventions() {
            return nombreConventions;
        }

        public void setNombreConventions(long nombreConventions) {
            this.nombreConventions = nombreConventions;
        }

        public long getNombreCentresSante() {
            return nombreCentresSante;
        }

        public void setNombreCentresSante(long nombreCentresSante) {
            this.nombreCentresSante = nombreCentresSante;
        }

        public long getNombreActesMedicaux() {
            return nombreActesMedicaux;
        }

        public void setNombreActesMedicaux(long nombreActesMedicaux) {
            this.nombreActesMedicaux = nombreActesMedicaux;
        }

        public long getNombreBordereaux() {
            return nombreBordereaux;
        }

        public void setNombreBordereaux(long nombreBordereaux) {
            this.nombreBordereaux = nombreBordereaux;
        }

        public BigDecimal getMontantTotalActes() {
            return montantTotalActes;
        }

        public void setMontantTotalActes(BigDecimal montantTotalActes) {
            this.montantTotalActes = montantTotalActes;
        }
    }

    // Getters & Setters principaux
    public InfosMutuelle getMutuelle() {
        return mutuelle;
    }

    public void setMutuelle(InfosMutuelle mutuelle) {
        this.mutuelle = mutuelle;
    }

    public StatistiquesGenerales getStatistiques() {
        return statistiques;
    }

    public void setStatistiques(StatistiquesGenerales statistiques) {
        this.statistiques = statistiques;
    }

    public List<SystemeAdhesionStats> getSystemesAdhesion() {
        return systemesAdhesion;
    }

    public void setSystemesAdhesion(List<SystemeAdhesionStats> systemesAdhesion) {
        this.systemesAdhesion = systemesAdhesion;
    }

    public List<EvolutionMensuelle> getEvolutionAdhesions() {
        return evolutionAdhesions;
    }

    public void setEvolutionAdhesions(List<EvolutionMensuelle> evolutionAdhesions) {
        this.evolutionAdhesions = evolutionAdhesions;
    }

    public StatistiquesPacksSoins getPacksSoins() {
        return packsSoins;
    }

    public void setPacksSoins(StatistiquesPacksSoins packsSoins) {
        this.packsSoins = packsSoins;
    }

    public StatistiquesPrestations getPrestations() {
        return prestations;
    }

    public void setPrestations(StatistiquesPrestations prestations) {
        this.prestations = prestations;
    }

    public StatistiquesGeographiques getGeographie() {
        return geographie;
    }

    public void setGeographie(StatistiquesGeographiques geographie) {
        this.geographie = geographie;
    }

    public StatistiquesFinancieres getFinances() {
        return finances;
    }

    public void setFinances(StatistiquesFinancieres finances) {
        this.finances = finances;
    }

    public StatistiquesCotisations getCotisations() {
        return cotisations;
    }

    public void setCotisations(StatistiquesCotisations cotisations) {
        this.cotisations = cotisations;
    }

    public StatistiquesSante getSante() {
        return sante;
    }

    public void setSante(StatistiquesSante sante) {
        this.sante = sante;
    }
}
