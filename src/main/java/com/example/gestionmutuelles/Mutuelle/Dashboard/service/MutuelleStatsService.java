package com.example.gestionmutuelles.Mutuelle.Dashboard.service;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.Repository.CotisationRepository;
import com.example.gestionmutuelles.Mutuelle.Adherent.Repository.AdherentRepository;
import com.example.gestionmutuelles.Mutuelle.Dashboard.dto.MutuelleStatsResponse;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.Bordereau;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutBordereau;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Repository.BordereauRepository;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Mutuelle.PersonneACharge.Repository.PersonneAChargeRepository;
import com.example.gestionmutuelles.Entity.Mutuelle;
import com.example.gestionmutuelles.Entity.Cotisation;
import com.example.gestionmutuelles.Entity.Adherent;
import com.example.gestionmutuelles.Entity.PersonneACharge;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Service pour les statistiques détaillées (mensuelles) d'une mutuelle
 */
@Service
@Transactional(readOnly = true)
public class MutuelleStatsService {

        private final MutuelleRepository mutuelleRepository;
        private final AdherentRepository adherentRepository;
        private final CotisationRepository cotisationRepository;
        private final BordereauRepository bordereauRepository;
        private final PersonneAChargeRepository personneAChargeRepository;

        public MutuelleStatsService(
                        MutuelleRepository mutuelleRepository,
                        AdherentRepository adherentRepository,
                        CotisationRepository cotisationRepository,
                        BordereauRepository bordereauRepository,
                        PersonneAChargeRepository personneAChargeRepository) {
                this.mutuelleRepository = mutuelleRepository;
                this.adherentRepository = adherentRepository;
                this.cotisationRepository = cotisationRepository;
                this.bordereauRepository = bordereauRepository;
                this.personneAChargeRepository = personneAChargeRepository;
        }

        /**
         * Récupère les statistiques mensuelles d'une mutuelle pour une année donnée
         * Si l'année n'est pas fournie, utilise l'année en cours
         * 
         * @param mutuelleId ID de la mutuelle
         * @param annee      Année (optionnelle, année en cours par défaut)
         * @return Statistiques mensuelles
         */
        public MutuelleStatsResponse getStatistiquesMenuelles(UUID mutuelleId, Integer annee) {
                // Vérifier que la mutuelle existe
                Mutuelle mutuelle = mutuelleRepository.findById(mutuelleId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Mutuelle non trouvée avec l'ID : " + mutuelleId));

                // Utiliser l'année courante par défaut
                if (annee == null) {
                        annee = LocalDate.now().getYear();
                }

                MutuelleStatsResponse response = new MutuelleStatsResponse();
                response.setMutuelleId(mutuelle.getId());
                response.setNomMutuelle(mutuelle.getNom());
                response.setAnnee(annee);

                // Récupérer TOUTES les cotisations payées pour cette mutuelle et année
                // On charge tout en mémoire et on filtre par mois
                Page<Cotisation> toutesLesCotisations = cotisationRepository.findAllActivesByMutuelleIdWithFilters(
                                mutuelleId, annee, null, null, null, null, null, Pageable.unpaged());

                // Récupérer TOUS les bordereaux de la mutuelle pour l'année
                Page<Bordereau> tousBordereaux = bordereauRepository.findByMutuelleIdWithFilters(
                                mutuelleId,
                                null, // tous les centres de santé
                                null, // tous les statuts
                                null, // pas de date début globale
                                null, // pas de date fin globale
                                Pageable.unpaged());

                // Récupérer tous les adhérents de la mutuelle
                Page<Adherent> tousAdherents = adherentRepository.findAllActivesByMutuelleId(
                                mutuelleId, Pageable.unpaged());

                // Récupérer toutes les personnes à charge de la mutuelle
                Page<PersonneACharge> toutesPersonnesACharge = personneAChargeRepository
                                .findAllActivesByMutuelleIdWithFilters(mutuelleId, null, null, null, null,
                                                Pageable.unpaged());

                // Créer les stats pour chaque mois
                List<MutuelleStatsResponse.MoisStats> moisStatsList = new ArrayList<>();
                String[] nomsMois = { "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
                                "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre" };

                for (int mois = 1; mois <= 12; mois++) {
                        MutuelleStatsResponse.MoisStats moisStats = new MutuelleStatsResponse.MoisStats();
                        moisStats.setMois(mois);
                        moisStats.setNomMois(nomsMois[mois - 1]);

                        // Dates du mois
                        LocalDate dateDebut = LocalDate.of(annee, mois, 1);
                        LocalDate dateFin = dateDebut.plusMonths(1).minusDays(1); // Dernier jour du mois

                        // Stats cotisations - filtrer par datePaiement du mois
                        BigDecimal montantCotisations = toutesLesCotisations.getContent().stream()
                                        .filter(c -> c.getDatePaiement() != null)
                                        .filter(c -> {
                                                LocalDate datePaiement = c.getDatePaiement().toLocalDate();
                                                return !datePaiement.isBefore(dateDebut)
                                                                && !datePaiement.isAfter(dateFin);
                                        })
                                        .map(c -> c.getMontantPaye() != null ? c.getMontantPaye() : BigDecimal.ZERO)
                                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                        long nombreCotisations = toutesLesCotisations.getContent().stream()
                                        .filter(c -> c.getDatePaiement() != null)
                                        .filter(c -> {
                                                LocalDate datePaiement = c.getDatePaiement().toLocalDate();
                                                return !datePaiement.isBefore(dateDebut)
                                                                && !datePaiement.isAfter(dateFin);
                                        })
                                        .count();

                        moisStats.setMontantCotisations(montantCotisations);
                        moisStats.setNombreCotisations(nombreCotisations);

                        // Stats adhésions (NEW adhésions du mois)
                        BigDecimal montantAdhesions = tousAdherents.getContent().stream()
                                        .filter(a -> a.getDateAdhesion() != null)
                                        .filter(a -> !a.getDateAdhesion().isBefore(dateDebut)
                                                        && !a.getDateAdhesion().isAfter(dateFin))
                                        .map(a -> a.getMontantAdhesion() != null ? a.getMontantAdhesion()
                                                        : BigDecimal.ZERO)
                                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                        long nombreNouvellesAdhesions = tousAdherents.getContent().stream()
                                        .filter(a -> a.getDateAdhesion() != null)
                                        .filter(a -> !a.getDateAdhesion().isBefore(dateDebut)
                                                        && !a.getDateAdhesion().isAfter(dateFin))
                                        .count();

                        moisStats.setMontantAdhesions(montantAdhesions);
                        moisStats.setNombreNouvellAdhesions(nombreNouvellesAdhesions);

                        // Stats remboursements (bordereaux) - filtrer par dateDebut/dateFin qui
                        // chevauche le mois
                        // Montant total dû : bordereaux VALIDE + PARTIELLEMENT_PAYE + REMBOURSE
                        BigDecimal montantAPaye = tousBordereaux.getContent().stream()
                                        .filter(b -> b.getDateDebut() != null && b.getDateFin() != null)
                                        .filter(b -> b.getStatut() == StatutBordereau.VALIDE
                                                        || b.getStatut() == StatutBordereau.PARTIELLEMENT_PAYE
                                                        || b.getStatut() == StatutBordereau.REMBOURSE)
                                        .filter(b -> !b.getDateFin().isBefore(dateDebut)
                                                        && !b.getDateDebut().isAfter(dateFin))
                                        .map(b -> b.getMontantTotal() != null ? b.getMontantTotal() : BigDecimal.ZERO)
                                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                        // Montant déjà payé
                        BigDecimal montantPaye = tousBordereaux.getContent().stream()
                                        .filter(b -> b.getDateDebut() != null && b.getDateFin() != null)
                                        .filter(b -> b.getStatut() == StatutBordereau.VALIDE
                                                        || b.getStatut() == StatutBordereau.PARTIELLEMENT_PAYE
                                                        || b.getStatut() == StatutBordereau.REMBOURSE)
                                        .filter(b -> !b.getDateFin().isBefore(dateDebut)
                                                        && !b.getDateDebut().isAfter(dateFin))
                                        .map(b -> b.getMontantPaye() != null ? b.getMontantPaye() : BigDecimal.ZERO)
                                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                        long nombreRemboursements = tousBordereaux.getContent().stream()
                                        .filter(b -> b.getDateDebut() != null && b.getDateFin() != null)
                                        .filter(b -> b.getStatut() == StatutBordereau.VALIDE
                                                        || b.getStatut() == StatutBordereau.PARTIELLEMENT_PAYE
                                                        || b.getStatut() == StatutBordereau.REMBOURSE)
                                        .filter(b -> !b.getDateFin().isBefore(dateDebut)
                                                        && !b.getDateDebut().isAfter(dateFin))
                                        .count();

                        moisStats.setMontantRemboursementAPaye(montantAPaye);
                        moisStats.setMontantRemboursementPaye(montantPaye);
                        moisStats.setNombreRemboursements(nombreRemboursements);

                        // Stats bénéficiaires (adhérents + personnes à charge ayant adhéré/été créés
                        // On compte les adhérents dont la dateAdhesion est dans le mois (non supprimés)
                        long totalAdherents = tousAdherents.getContent().stream()
                                        .filter(a -> a.getDeletedAt() == null)
                                        .filter(a -> a.getDateAdhesion() != null)
                                        .filter(a -> !a.getDateAdhesion().isBefore(dateDebut)
                                                        && !a.getDateAdhesion().isAfter(dateFin))
                                        .count();

                        // On compte les personnes à charge ayant adhéré pendant le mois (non
                        // supprimées)
                        long totalPersonnesACharge = toutesPersonnesACharge.getContent().stream()
                                        .filter(p -> p.getDeletedAt() == null)
                                        .filter(p -> p.getDateAdhesion() != null)
                                        .filter(p -> !p.getDateAdhesion().isBefore(dateDebut)
                                                        && !p.getDateAdhesion().isAfter(dateFin))
                                        .count();

                        long totalBeneficiaires = totalAdherents + totalPersonnesACharge;
                        moisStats.setTotalBeneficiaires(totalBeneficiaires);

                        moisStatsList.add(moisStats);
                }

                response.setMoisStats(moisStatsList);
                return response;
        }
}
