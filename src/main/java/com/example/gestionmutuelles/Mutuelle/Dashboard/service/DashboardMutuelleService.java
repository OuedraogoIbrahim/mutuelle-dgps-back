package com.example.gestionmutuelles.Mutuelle.Dashboard.service;

import com.example.gestionmutuelles.Entity.Adherent;
import com.example.gestionmutuelles.Entity.Mutuelle;
import com.example.gestionmutuelles.Entity.PersonneACharge;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.Repository.CotisationRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Mutuelle.Adherent.Repository.AdherentRepository;
import com.example.gestionmutuelles.Mutuelle.Dashboard.dto.DashboardMutuelleResponse;
import com.example.gestionmutuelles.Mutuelle.PersonneACharge.Repository.PersonneAChargeRepository;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.Bordereau;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutBordereau;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Repository.BordereauRepository;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service pour gérer le dashboard d'une mutuelle
 */
@Service
@Transactional(readOnly = true)
public class DashboardMutuelleService {

        private final MutuelleRepository mutuelleRepository;
        private final AdherentRepository adherentRepository;
        private final PersonneAChargeRepository personneAChargeRepository;
        private final CotisationRepository cotisationRepository;
        private final BordereauRepository bordereauRepository;

        public DashboardMutuelleService(
                        MutuelleRepository mutuelleRepository,
                        AdherentRepository adherentRepository,
                        PersonneAChargeRepository personneAChargeRepository,
                        CotisationRepository cotisationRepository,
                        BordereauRepository bordereauRepository) {
                this.mutuelleRepository = mutuelleRepository;
                this.adherentRepository = adherentRepository;
                this.personneAChargeRepository = personneAChargeRepository;
                this.cotisationRepository = cotisationRepository;
                this.bordereauRepository = bordereauRepository;
        }

        /**
         * Récupère les statistiques du dashboard pour une mutuelle
         */
        public DashboardMutuelleResponse getStatistiquesMutuelle(UUID mutuelleId) {
                // Vérifier que la mutuelle existe
                Mutuelle mutuelle = mutuelleRepository.findById(mutuelleId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Mutuelle non trouvée avec l'ID : " + mutuelleId));

                DashboardMutuelleResponse response = new DashboardMutuelleResponse();
                response.setMutuelleId(mutuelle.getId());
                response.setNomMutuelle(mutuelle.getNom());

                // Statistiques des bénéficiaires
                response.setBeneficiaires(getStatistiquesBeneficiaires(mutuelleId));

                // Statistiques financières
                response.setFinances(getStatistiquesFinances(mutuelleId));

                return response;
        }

        /**
         * Statistiques des bénéficiaires (adhérents + personnes à charge)
         */
        private DashboardMutuelleResponse.BeneficiairesStats getStatistiquesBeneficiaires(UUID mutuelleId) {
                DashboardMutuelleResponse.BeneficiairesStats stats = new DashboardMutuelleResponse.BeneficiairesStats();

                // Récupérer tous les adhérents de la mutuelle
                Page<Adherent> adherentsPage = adherentRepository.findAllActivesByMutuelleId(mutuelleId,
                                Pageable.unpaged());
                List<Adherent> adherents = adherentsPage.getContent();

                // Statistiques des adhérents
                long totalAdherents = adherents.size();
                long adherentsHommes = adherents.stream()
                                .filter(a -> "M".equalsIgnoreCase(a.getSexe()))
                                .count();
                long adherentsFemmes = adherents.stream()
                                .filter(a -> "F".equalsIgnoreCase(a.getSexe()))
                                .count();
                long adherentsActifs = adherents.stream()
                                .filter(a -> "ACTIF".equals(a.getStatut()))
                                .count();
                long adherentsSuspendus = totalAdherents - adherentsActifs;

                stats.setTotalAdherents(totalAdherents);
                stats.setAdherentsHommes(adherentsHommes);
                stats.setAdherentsFemmes(adherentsFemmes);
                stats.setAdherentsActifs(adherentsActifs);
                stats.setAdherentsSuspendus(adherentsSuspendus);

                // Nouveaux adhérents ce mois
                LocalDateTime debutMois = LocalDate.now().withDayOfMonth(1).atStartOfDay();
                long nouveauxCeMois = adherents.stream()
                                .filter(a -> a.getCreatedAt() != null && a.getCreatedAt().isAfter(debutMois))
                                .count();
                stats.setNouveauxAdherentsCeMois(nouveauxCeMois);

                // Adhérents des 6 derniers mois
                LocalDateTime debut6Mois = LocalDate.now().minusMonths(6).atStartOfDay();
                List<Adherent> adherentsDerniers6Mois = adherents.stream()
                                .filter(a -> a.getCreatedAt() != null && a.getCreatedAt().isAfter(debut6Mois))
                                .toList();

                long totalAdherentsDerniers6Mois = adherentsDerniers6Mois.size();
                long adherentsDerniers6MoisHommes = adherentsDerniers6Mois.stream()
                                .filter(a -> "M".equalsIgnoreCase(a.getSexe()))
                                .count();
                long adherentsDerniers6MoisFemmes = adherentsDerniers6Mois.stream()
                                .filter(a -> "F".equalsIgnoreCase(a.getSexe()))
                                .count();
                long adherentsDerniers6MoisActifs = adherentsDerniers6Mois.stream()
                                .filter(a -> "ACTIF".equals(a.getStatut()))
                                .count();
                long adherentsDerniers6MoisSuspendus = totalAdherentsDerniers6Mois - adherentsDerniers6MoisActifs;

                stats.setAdherentsDerniers6Mois(totalAdherentsDerniers6Mois);
                stats.setAdherentsDerniers6MoisHommes(adherentsDerniers6MoisHommes);
                stats.setAdherentsDerniers6MoisFemmes(adherentsDerniers6MoisFemmes);
                stats.setAdherentsDerniers6MoisActifs(adherentsDerniers6MoisActifs);
                stats.setAdherentsDerniers6MoisSuspendus(adherentsDerniers6MoisSuspendus);

                // Récupérer toutes les personnes à charge de la mutuelle
                Page<PersonneACharge> personnesAChargePage = personneAChargeRepository
                                .findAllActivesByMutuelleIdWithFilters(mutuelleId, null, null, null, null,
                                                Pageable.unpaged());
                List<PersonneACharge> personnesACharge = personnesAChargePage.getContent();

                // Statistiques des personnes à charge
                long totalPersonnesACharge = personnesACharge.size();
                long personnesAChargeHommes = personnesACharge.stream()
                                .filter(p -> "M".equalsIgnoreCase(p.getSexe()))
                                .count();
                long personnesAChargeFemmes = personnesACharge.stream()
                                .filter(p -> "F".equalsIgnoreCase(p.getSexe()))
                                .count();
                long personnesAChargeActives = personnesACharge.stream()
                                .filter(p -> "ACTIF".equals(p.getStatut()))
                                .count();
                long personnesAChargeSuspendues = totalPersonnesACharge - personnesAChargeActives;

                stats.setTotalPersonnesACharge(totalPersonnesACharge);
                stats.setPersonnesAChargeHommes(personnesAChargeHommes);
                stats.setPersonnesAChargeFemmes(personnesAChargeFemmes);
                stats.setPersonnesAChargeActives(personnesAChargeActives);
                stats.setPersonnesAChargeSuspendues(personnesAChargeSuspendues);

                // Total des bénéficiaires = adhérents + personnes à charge
                stats.setTotalBeneficiaires(totalAdherents + totalPersonnesACharge);
                stats.setTotalHommes(adherentsHommes + personnesAChargeHommes);
                stats.setTotalFemmes(adherentsFemmes + personnesAChargeFemmes);

                return stats;
        }

        /**
         * Statistiques financières
         */
        private DashboardMutuelleResponse.FinancesStats getStatistiquesFinances(UUID mutuelleId) {
                DashboardMutuelleResponse.FinancesStats stats = new DashboardMutuelleResponse.FinancesStats();

                int anneeEnCours = LocalDate.now().getYear();

                // Montant des adhésions pour l'année en cours (tous les adhérents, actifs et
                // inactifs)
                Page<Adherent> adherentsPage = adherentRepository.findAllActivesByMutuelleId(mutuelleId,
                                Pageable.unpaged());
                List<Adherent> adherents = adherentsPage.getContent();

                // Inclut tous les adhérents (actifs et inactifs) qui ont adhéré cette année
                BigDecimal montantAdhesions = adherents.stream()
                                .filter(a -> a.getDateAdhesion() != null
                                                && a.getDateAdhesion().getYear() == anneeEnCours)
                                .map(Adherent::getMontantAdhesion)
                                .filter(montant -> montant != null)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                stats.setMontantAdhesionsAnneeEnCours(montantAdhesions);

                // Montant des cotisations pour l'année en cours
                // On utilise le repository des cotisations avec un filtre sur l'année
                BigDecimal montantCotisations = cotisationRepository
                                .findAllActivesByMutuelleIdWithFilters(mutuelleId, anneeEnCours, null, null, null, null,
                                                null,
                                                Pageable.unpaged())
                                .getContent()
                                .stream()
                                .map(cotisation -> cotisation.getMontantPaye())
                                .filter(montant -> montant != null)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                stats.setMontantCotisationsAnneeEnCours(montantCotisations);

                // Statistiques de remboursements (bordereaux)
                // Récupérer tous les bordereaux (pour filtrer selon les besoins)
                Page<Bordereau> tousBordereaux = bordereauRepository.findByMutuelleIdWithFilters(
                                mutuelleId,
                                null, // tous les centres de santé
                                null, // tous les statuts
                                null, // pas de filtre sur date début
                                null, // pas de filtre sur date fin
                                Pageable.unpaged());

                // Montant total dû : bordereaux VALIDE + PARTIELLEMENT_PAYE + REMBOURSE
                // (tous ceux qui sont entrés dans le cycle de paiement)
                BigDecimal montantTotalRemboursements = tousBordereaux.stream()
                                .filter(b -> b.getStatut() == StatutBordereau.VALIDE
                                                || b.getStatut() == StatutBordereau.PARTIELLEMENT_PAYE
                                                || b.getStatut() == StatutBordereau.REMBOURSE)
                                .map(Bordereau::getMontantTotal)
                                .filter(montant -> montant != null)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                // Montant déjà payé : uniquement sur bordereaux VALIDE, PARTIELLEMENT_PAYE,
                // REMBOURSE
                // (exclut ENVOYE, SOUMIS, BROUILLON)
                BigDecimal montantDejaRembourse = tousBordereaux.stream()
                                .filter(b -> b.getStatut() == StatutBordereau.VALIDE
                                                || b.getStatut() == StatutBordereau.PARTIELLEMENT_PAYE
                                                || b.getStatut() == StatutBordereau.REMBOURSE)
                                .map(Bordereau::getMontantPaye)
                                .filter(montant -> montant != null)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                // Montant restant : uniquement sur bordereaux VALIDE et PARTIELLEMENT_PAYE
                // (exclut REMBOURSE car complètement payé)
                BigDecimal montantRestantAPayer = tousBordereaux.stream()
                                .filter(b -> b.getStatut() == StatutBordereau.VALIDE
                                                || b.getStatut() == StatutBordereau.PARTIELLEMENT_PAYE)
                                .map(Bordereau::getMontantRestant)
                                .filter(montant -> montant != null)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                stats.setMontantTotalRemboursements(montantTotalRemboursements);
                stats.setMontantDejaRembourse(montantDejaRembourse);
                stats.setMontantRestantAPayer(montantRestantAPayer);

                return stats;
        }
}
