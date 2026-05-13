package com.example.gestionmutuelles.Gestion_des_Mutuelles.Dashboard.DTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO pour les statistiques globales du dashboard
 */
public class DashboardStatsResponse {

    private MutuellesStats mutuelles;
    private UtilisateursStats utilisateurs;
    private DocumentsStats documents;
    private AdherentsStats adherents;
    private AdhesionsStats adhesions;
    private SystemesAdhesionStats systemesAdhesion;
    private CentresSanteStats centresSante;
    private ConventionsStats conventions;
    private LocalDateTime timestamp;

    // Constructeurs
    public DashboardStatsResponse() {
        this.timestamp = LocalDateTime.now();
    }

    // Getters & Setters
    public MutuellesStats getMutuelles() {
        return mutuelles;
    }

    public void setMutuelles(MutuellesStats mutuelles) {
        this.mutuelles = mutuelles;
    }

    public UtilisateursStats getUtilisateurs() {
        return utilisateurs;
    }

    public void setUtilisateurs(UtilisateursStats utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    public DocumentsStats getDocuments() {
        return documents;
    }

    public void setDocuments(DocumentsStats documents) {
        this.documents = documents;
    }

    public AdherentsStats getAdherents() {
        return adherents;
    }

    public void setAdherents(AdherentsStats adherents) {
        this.adherents = adherents;
    }

    public AdhesionsStats getAdhesions() {
        return adhesions;
    }

    public void setAdhesions(AdhesionsStats adhesions) {
        this.adhesions = adhesions;
    }

    public SystemesAdhesionStats getSystemesAdhesion() {
        return systemesAdhesion;
    }

    public void setSystemesAdhesion(SystemesAdhesionStats systemesAdhesion) {
        this.systemesAdhesion = systemesAdhesion;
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

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    // Classes internes pour structurer les stats
    public static class MutuellesStats {
        private long total;
        private long actives;
        private long suspendues;
        private long radiees;
        private long agreees;
        private long nonAgreees;
        private Map<String, Long> parType;
        private List<RegionStats> parRegion;
        private BigDecimal montantTotalCotisations;
        private BigDecimal cotisationMoyenne;

        // Getters & Setters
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

        public long getSuspendues() {
            return suspendues;
        }

        public void setSuspendues(long suspendues) {
            this.suspendues = suspendues;
        }

        public long getRadiees() {
            return radiees;
        }

        public void setRadiees(long radiees) {
            this.radiees = radiees;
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

        public Map<String, Long> getParType() {
            return parType;
        }

        public void setParType(Map<String, Long> parType) {
            this.parType = parType;
        }

        public List<RegionStats> getParRegion() {
            return parRegion;
        }

        public void setParRegion(List<RegionStats> parRegion) {
            this.parRegion = parRegion;
        }

        public BigDecimal getMontantTotalCotisations() {
            return montantTotalCotisations;
        }

        public void setMontantTotalCotisations(BigDecimal montantTotalCotisations) {
            this.montantTotalCotisations = montantTotalCotisations;
        }

        public BigDecimal getCotisationMoyenne() {
            return cotisationMoyenne;
        }

        public void setCotisationMoyenne(BigDecimal cotisationMoyenne) {
            this.cotisationMoyenne = cotisationMoyenne;
        }
    }

    public static class RegionStats {
        private String regionNom;
        private String regionId;
        private long total;
        private long actives;

        public RegionStats(String regionNom, String regionId, long total, long actives) {
            this.regionNom = regionNom;
            this.regionId = regionId;
            this.total = total;
            this.actives = actives;
        }

        // Getters & Setters
        public String getRegionNom() {
            return regionNom;
        }

        public void setRegionNom(String regionNom) {
            this.regionNom = regionNom;
        }

        public String getRegionId() {
            return regionId;
        }

        public void setRegionId(String regionId) {
            this.regionId = regionId;
        }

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
    }

    public static class UtilisateursStats {
        private long total;
        private long actifs;
        private long inactifs;
        private Map<String, Long> parRole;
        private long nouveauxCeMois;

        // Getters & Setters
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

        public Map<String, Long> getParRole() {
            return parRole;
        }

        public void setParRole(Map<String, Long> parRole) {
            this.parRole = parRole;
        }

        public long getNouveauxCeMois() {
            return nouveauxCeMois;
        }

        public void setNouveauxCeMois(long nouveauxCeMois) {
            this.nouveauxCeMois = nouveauxCeMois;
        }
    }

    public static class DocumentsStats {
        private long total;
        private long publies;
        private long brouillons;
        private long archives;
        private Map<String, Long> parType;
        private long tailleTotal;
        private LocalDateTime dernierUpload;

        // Getters & Setters
        public long getTotal() {
            return total;
        }

        public void setTotal(long total) {
            this.total = total;
        }

        public long getPublies() {
            return publies;
        }

        public void setPublies(long publies) {
            this.publies = publies;
        }

        public long getBrouillons() {
            return brouillons;
        }

        public void setBrouillons(long brouillons) {
            this.brouillons = brouillons;
        }

        public long getArchives() {
            return archives;
        }

        public void setArchives(long archives) {
            this.archives = archives;
        }

        public Map<String, Long> getParType() {
            return parType;
        }

        public void setParType(Map<String, Long> parType) {
            this.parType = parType;
        }

        public long getTailleTotal() {
            return tailleTotal;
        }

        public void setTailleTotal(long tailleTotal) {
            this.tailleTotal = tailleTotal;
        }

        public LocalDateTime getDernierUpload() {
            return dernierUpload;
        }

        public void setDernierUpload(LocalDateTime dernierUpload) {
            this.dernierUpload = dernierUpload;
        }
    }

    public static class AdherentsStats {
        private long total;
        private long actifs;
        private long suspendus;
        private long nouveauxCeMois;
        private long avecPersonnesACharge;
        private long totalPersonnesACharge;

        // Getters & Setters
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

        public long getSuspendus() {
            return suspendus;
        }

        public void setSuspendus(long suspendus) {
            this.suspendus = suspendus;
        }

        public long getNouveauxCeMois() {
            return nouveauxCeMois;
        }

        public void setNouveauxCeMois(long nouveauxCeMois) {
            this.nouveauxCeMois = nouveauxCeMois;
        }

        public long getAvecPersonnesACharge() {
            return avecPersonnesACharge;
        }

        public void setAvecPersonnesACharge(long avecPersonnesACharge) {
            this.avecPersonnesACharge = avecPersonnesACharge;
        }

        public long getTotalPersonnesACharge() {
            return totalPersonnesACharge;
        }

        public void setTotalPersonnesACharge(long totalPersonnesACharge) {
            this.totalPersonnesACharge = totalPersonnesACharge;
        }
    }

    // Nouvelles classes pour les statistiques des adhésions et systèmes d'adhésion
    public static class AdhesionsStats {
        private long total;
        private long enAttente;
        private long actives;
        private long expirees;
        private long rejetees;
        private Map<String, Long> parMutuelle;
        private Map<String, Long> parSystemeAdhesion;
        private BigDecimal montantTotalCollecte;
        private long nouveauCeMois;

        // Getters & Setters
        public long getTotal() {
            return total;
        }

        public void setTotal(long total) {
            this.total = total;
        }

        public long getEnAttente() {
            return enAttente;
        }

        public void setEnAttente(long enAttente) {
            this.enAttente = enAttente;
        }

        public long getActives() {
            return actives;
        }

        public void setActives(long actives) {
            this.actives = actives;
        }

        public long getExpirees() {
            return expirees;
        }

        public void setExpirees(long expirees) {
            this.expirees = expirees;
        }

        public long getRejetees() {
            return rejetees;
        }

        public void setRejetees(long rejetees) {
            this.rejetees = rejetees;
        }

        public Map<String, Long> getParMutuelle() {
            return parMutuelle;
        }

        public void setParMutuelle(Map<String, Long> parMutuelle) {
            this.parMutuelle = parMutuelle;
        }

        public Map<String, Long> getParSystemeAdhesion() {
            return parSystemeAdhesion;
        }

        public void setParSystemeAdhesion(Map<String, Long> parSystemeAdhesion) {
            this.parSystemeAdhesion = parSystemeAdhesion;
        }

        public BigDecimal getMontantTotalCollecte() {
            return montantTotalCollecte;
        }

        public void setMontantTotalCollecte(BigDecimal montantTotalCollecte) {
            this.montantTotalCollecte = montantTotalCollecte;
        }

        public long getNouveauCeMois() {
            return nouveauCeMois;
        }

        public void setNouveauCeMois(long nouveauCeMois) {
            this.nouveauCeMois = nouveauCeMois;
        }
    }

    public static class SystemesAdhesionStats {
        private long total;
        private long actifs;
        private long inactifs;
        private Map<String, Long> parMutuelle;
        private BigDecimal montantAdhesionMoyen;
        private BigDecimal montantCotisationMoyen;
        private long totalAdhesionsUtilisees;

        // Getters & Setters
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

        public Map<String, Long> getParMutuelle() {
            return parMutuelle;
        }

        public void setParMutuelle(Map<String, Long> parMutuelle) {
            this.parMutuelle = parMutuelle;
        }

        public BigDecimal getMontantAdhesionMoyen() {
            return montantAdhesionMoyen;
        }

        public void setMontantAdhesionMoyen(BigDecimal montantAdhesionMoyen) {
            this.montantAdhesionMoyen = montantAdhesionMoyen;
        }

        public BigDecimal getMontantCotisationMoyen() {
            return montantCotisationMoyen;
        }

        public void setMontantCotisationMoyen(BigDecimal montantCotisationMoyen) {
            this.montantCotisationMoyen = montantCotisationMoyen;
        }

        public long getTotalAdhesionsUtilisees() {
            return totalAdhesionsUtilisees;
        }

        public void setTotalAdhesionsUtilisees(long totalAdhesionsUtilisees) {
            this.totalAdhesionsUtilisees = totalAdhesionsUtilisees;
        }
    }

    public static class CentresSanteStats {
        private long total;
        private long actifs;
        private long inactifs;
        private Map<String, Long> parStatut;

        // Getters & Setters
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

        public Map<String, Long> getParStatut() {
            return parStatut;
        }

        public void setParStatut(Map<String, Long> parStatut) {
            this.parStatut = parStatut;
        }
    }

    public static class ConventionsStats {
        private long total;
        private long actives;
        private long inactives;
        private Map<String, Long> parStatut;

        // Getters & Setters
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

        public Map<String, Long> getParStatut() {
            return parStatut;
        }

        public void setParStatut(Map<String, Long> parStatut) {
            this.parStatut = parStatut;
        }
    }
}
