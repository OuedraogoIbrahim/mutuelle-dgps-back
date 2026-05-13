package com.example.gestionmutuelles.Mutuelle.Dashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO pour les statistiques du dashboard d'une mutuelle
 */
public class DashboardMutuelleResponse {

    private UUID mutuelleId;
    private String nomMutuelle;
    private BeneficiairesStats beneficiaires;
    private FinancesStats finances;
    private LocalDateTime timestamp;

    public DashboardMutuelleResponse() {
        this.timestamp = LocalDateTime.now();
    }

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

    public BeneficiairesStats getBeneficiaires() {
        return beneficiaires;
    }

    public void setBeneficiaires(BeneficiairesStats beneficiaires) {
        this.beneficiaires = beneficiaires;
    }

    public FinancesStats getFinances() {
        return finances;
    }

    public void setFinances(FinancesStats finances) {
        this.finances = finances;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Statistiques des bénéficiaires
     * Bénéficiaires = Adhérents + Personnes à charge
     */
    public static class BeneficiairesStats {
        // Adhérents
        private long totalAdherents;
        private long adherentsHommes;
        private long adherentsFemmes;

        // Personnes à charge
        private long totalPersonnesACharge;
        private long personnesAChargeHommes;
        private long personnesAChargeFemmes;

        // Total bénéficiaires
        private long totalBeneficiaires;
        private long totalHommes;
        private long totalFemmes;

        // Statistiques anciennes (conservées)
        private long adherentsActifs;
        private long adherentsSuspendus;
        private long personnesAChargeActives;
        private long personnesAChargeSuspendues;
        private long nouveauxAdherentsCeMois;

        // Adherents des 6 derniers mois
        private long adherentsDerniers6Mois;
        private long adherentsDerniers6MoisHommes;
        private long adherentsDerniers6MoisFemmes;
        private long adherentsDerniers6MoisActifs;
        private long adherentsDerniers6MoisSuspendus;

        // Getters & Setters
        public long getTotalBeneficiaires() {
            return totalBeneficiaires;
        }

        public void setTotalBeneficiaires(long totalBeneficiaires) {
            this.totalBeneficiaires = totalBeneficiaires;
        }

        public long getTotalAdherents() {
            return totalAdherents;
        }

        public void setTotalAdherents(long totalAdherents) {
            this.totalAdherents = totalAdherents;
        }

        public long getAdherentsHommes() {
            return adherentsHommes;
        }

        public void setAdherentsHommes(long adherentsHommes) {
            this.adherentsHommes = adherentsHommes;
        }

        public long getAdherentsFemmes() {
            return adherentsFemmes;
        }

        public void setAdherentsFemmes(long adherentsFemmes) {
            this.adherentsFemmes = adherentsFemmes;
        }

        public long getTotalPersonnesACharge() {
            return totalPersonnesACharge;
        }

        public void setTotalPersonnesACharge(long totalPersonnesACharge) {
            this.totalPersonnesACharge = totalPersonnesACharge;
        }

        public long getPersonnesAChargeHommes() {
            return personnesAChargeHommes;
        }

        public void setPersonnesAChargeHommes(long personnesAChargeHommes) {
            this.personnesAChargeHommes = personnesAChargeHommes;
        }

        public long getPersonnesAChargeFemmes() {
            return personnesAChargeFemmes;
        }

        public void setPersonnesAChargeFemmes(long personnesAChargeFemmes) {
            this.personnesAChargeFemmes = personnesAChargeFemmes;
        }

        public long getTotalHommes() {
            return totalHommes;
        }

        public void setTotalHommes(long totalHommes) {
            this.totalHommes = totalHommes;
        }

        public long getTotalFemmes() {
            return totalFemmes;
        }

        public void setTotalFemmes(long totalFemmes) {
            this.totalFemmes = totalFemmes;
        }

        public long getAdherentsActifs() {
            return adherentsActifs;
        }

        public void setAdherentsActifs(long adherentsActifs) {
            this.adherentsActifs = adherentsActifs;
        }

        public long getAdherentsSuspendus() {
            return adherentsSuspendus;
        }

        public void setAdherentsSuspendus(long adherentsSuspendus) {
            this.adherentsSuspendus = adherentsSuspendus;
        }

        public long getPersonnesAChargeActives() {
            return personnesAChargeActives;
        }

        public void setPersonnesAChargeActives(long personnesAChargeActives) {
            this.personnesAChargeActives = personnesAChargeActives;
        }

        public long getPersonnesAChargeSuspendues() {
            return personnesAChargeSuspendues;
        }

        public void setPersonnesAChargeSuspendues(long personnesAChargeSuspendues) {
            this.personnesAChargeSuspendues = personnesAChargeSuspendues;
        }

        public long getNouveauxAdherentsCeMois() {
            return nouveauxAdherentsCeMois;
        }

        public void setNouveauxAdherentsCeMois(long nouveauxAdherentsCeMois) {
            this.nouveauxAdherentsCeMois = nouveauxAdherentsCeMois;
        }

        public long getAdherentsDerniers6Mois() {
            return adherentsDerniers6Mois;
        }

        public void setAdherentsDerniers6Mois(long adherentsDerniers6Mois) {
            this.adherentsDerniers6Mois = adherentsDerniers6Mois;
        }

        public long getAdherentsDerniers6MoisHommes() {
            return adherentsDerniers6MoisHommes;
        }

        public void setAdherentsDerniers6MoisHommes(long adherentsDerniers6MoisHommes) {
            this.adherentsDerniers6MoisHommes = adherentsDerniers6MoisHommes;
        }

        public long getAdherentsDerniers6MoisFemmes() {
            return adherentsDerniers6MoisFemmes;
        }

        public void setAdherentsDerniers6MoisFemmes(long adherentsDerniers6MoisFemmes) {
            this.adherentsDerniers6MoisFemmes = adherentsDerniers6MoisFemmes;
        }

        public long getAdherentsDerniers6MoisActifs() {
            return adherentsDerniers6MoisActifs;
        }

        public void setAdherentsDerniers6MoisActifs(long adherentsDerniers6MoisActifs) {
            this.adherentsDerniers6MoisActifs = adherentsDerniers6MoisActifs;
        }

        public long getAdherentsDerniers6MoisSuspendus() {
            return adherentsDerniers6MoisSuspendus;
        }

        public void setAdherentsDerniers6MoisSuspendus(long adherentsDerniers6MoisSuspendus) {
            this.adherentsDerniers6MoisSuspendus = adherentsDerniers6MoisSuspendus;
        }
    }

    /**
     * Statistiques financières
     */
    public static class FinancesStats {
        private BigDecimal montantAdhesionsAnneeEnCours;
        private BigDecimal montantCotisationsAnneeEnCours;

        // Statistiques de remboursements (bordereaux)
        private BigDecimal montantTotalRemboursements; // Somme des montantTotal de tous les bordereaux
        private BigDecimal montantDejaRembourse; // Somme des montantPaye de tous les bordereaux
        private BigDecimal montantRestantAPayer; // Somme des montantRestant de tous les bordereaux

        // Getters & Setters
        public BigDecimal getMontantAdhesionsAnneeEnCours() {
            return montantAdhesionsAnneeEnCours;
        }

        public void setMontantAdhesionsAnneeEnCours(BigDecimal montantAdhesionsAnneeEnCours) {
            this.montantAdhesionsAnneeEnCours = montantAdhesionsAnneeEnCours;
        }

        public BigDecimal getMontantCotisationsAnneeEnCours() {
            return montantCotisationsAnneeEnCours;
        }

        public void setMontantCotisationsAnneeEnCours(BigDecimal montantCotisationsAnneeEnCours) {
            this.montantCotisationsAnneeEnCours = montantCotisationsAnneeEnCours;
        }

        public BigDecimal getMontantTotalRemboursements() {
            return montantTotalRemboursements;
        }

        public void setMontantTotalRemboursements(BigDecimal montantTotalRemboursements) {
            this.montantTotalRemboursements = montantTotalRemboursements;
        }

        public BigDecimal getMontantDejaRembourse() {
            return montantDejaRembourse;
        }

        public void setMontantDejaRembourse(BigDecimal montantDejaRembourse) {
            this.montantDejaRembourse = montantDejaRembourse;
        }

        public BigDecimal getMontantRestantAPayer() {
            return montantRestantAPayer;
        }

        public void setMontantRestantAPayer(BigDecimal montantRestantAPayer) {
            this.montantRestantAPayer = montantRestantAPayer;
        }
    }
}
