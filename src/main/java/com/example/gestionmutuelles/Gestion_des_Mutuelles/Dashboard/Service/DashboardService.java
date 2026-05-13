package com.example.gestionmutuelles.Gestion_des_Mutuelles.Dashboard.Service;

import com.example.gestionmutuelles.Entity.*;
import com.example.gestionmutuelles.Enum.StatutAdhesion;
import com.example.gestionmutuelles.Enum.StatutCentreSante;
import com.example.gestionmutuelles.Enum.StatutDocument;
import com.example.gestionmutuelles.Enum.StatutMutuelle;
import com.example.gestionmutuelles.Enum.StatutUser;
import com.example.gestionmutuelles.Enum.TypeMutuelle;
import com.example.gestionmutuelles.Mutuelle.Adherent.Repository.AdherentRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Dashboard.DTO.DashboardStatsResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Dashboard.DTO.RepartitionGeographiqueResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Dashboard.DTO.StatsFinancieresResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DOCUMENT.Repository.DocumentRepository;
import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Repository.SystemeAdhesionRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.UserRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.repository.RegionRepository;
import com.example.gestionmutuelles.centre_sante.CentreSanteRepository;
import com.example.gestionmutuelles.Mutuelle.Convention.Repository.ConventionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service pour gérer les statistiques du dashboard administrateur
 */
@Service
@Transactional(readOnly = true)
public class DashboardService {

        private final MutuelleRepository mutuelleRepository;
        private final UserRepository userRepository;
        private final DocumentRepository documentRepository;
        private final AdherentRepository adherentRepository;
        private final RegionRepository regionRepository;
        private final SystemeAdhesionRepository systemeAdhesionRepository;
        private final CentreSanteRepository centreSanteRepository;
        private final ConventionRepository conventionRepository;

        public DashboardService(MutuelleRepository mutuelleRepository,
                        UserRepository userRepository,
                        DocumentRepository documentRepository,
                        AdherentRepository adherentRepository,
                        RegionRepository regionRepository,
                        SystemeAdhesionRepository systemeAdhesionRepository,
                        CentreSanteRepository centreSanteRepository,
                        ConventionRepository conventionRepository) {
                this.mutuelleRepository = mutuelleRepository;
                this.userRepository = userRepository;
                this.documentRepository = documentRepository;
                this.adherentRepository = adherentRepository;
                this.regionRepository = regionRepository;
                this.systemeAdhesionRepository = systemeAdhesionRepository;
                this.centreSanteRepository = centreSanteRepository;
                this.conventionRepository = conventionRepository;
        }

        /**
         * Récupère les statistiques globales du dashboard
         */
        public DashboardStatsResponse getStatistiquesGlobales() {
                DashboardStatsResponse response = new DashboardStatsResponse();

                response.setMutuelles(getStatistiquesMutuelles());
                response.setUtilisateurs(getStatistiquesUtilisateurs());
                response.setDocuments(getStatistiquesDocuments());
                response.setAdherents(getStatistiquesAdherents());
                response.setAdhesions(getStatistiquesAdhesions());
                response.setSystemesAdhesion(getStatistiquesSystemesAdhesion());
                response.setCentresSante(getStatistiquesCentresSante());
                response.setConventions(getStatistiquesConventions());

                return response;
        }

        /**
         * Statistiques sur les mutuelles
         */
        private DashboardStatsResponse.MutuellesStats getStatistiquesMutuelles() {
                DashboardStatsResponse.MutuellesStats stats = new DashboardStatsResponse.MutuellesStats();

                List<Mutuelle> mutuelles = mutuelleRepository.findAll();

                stats.setTotal(mutuelles.size());
                stats.setActives(mutuelles.stream().filter(m -> m.getStatut() == StatutMutuelle.ACTIVE).count());
                stats.setSuspendues(0L); // Statut SUSPENDUE non implémenté
                stats.setRadiees(mutuelles.stream().filter(m -> m.getStatut() == StatutMutuelle.INACTIVE).count());
                stats.setAgreees(mutuelles.stream().filter(Mutuelle::getEstAgreee).count());
                stats.setNonAgreees(mutuelles.stream().filter(m -> !m.getEstAgreee()).count());

                // Par type
                Map<String, Long> parType = mutuelles.stream()
                                .collect(Collectors.groupingBy(
                                                m -> m.getType() != null ? m.getType().name() : "INCONNU",
                                                Collectors.counting()));
                stats.setParType(parType);

                // Par région
                List<DashboardStatsResponse.RegionStats> parRegion = mutuelles.stream()
                                .filter(m -> m.getRegion() != null)
                                .collect(Collectors.groupingBy(Mutuelle::getRegion))
                                .entrySet().stream()
                                .map(entry -> {
                                        Region region = entry.getKey();
                                        List<Mutuelle> mutuellesRegion = entry.getValue();
                                        long actives = mutuellesRegion.stream()
                                                        .filter(m -> m.getStatut() == StatutMutuelle.ACTIVE).count();

                                        return new DashboardStatsResponse.RegionStats(
                                                        region.getNom(),
                                                        region.getId().toString(),
                                                        mutuellesRegion.size(),
                                                        actives);
                                })
                                .sorted(Comparator.comparing(DashboardStatsResponse.RegionStats::getTotal).reversed())
                                .collect(Collectors.toList());
                stats.setParRegion(parRegion);

                // Cotisations
                BigDecimal montantTotal = mutuelles.stream()
                                .map(Mutuelle::getMontantCotisation)
                                .filter(Objects::nonNull)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);
                stats.setMontantTotalCotisations(montantTotal);

                long mutuellesAvecCotisation = mutuelles.stream()
                                .filter(m -> m.getMontantCotisation() != null)
                                .count();

                if (mutuellesAvecCotisation > 0) {
                        BigDecimal moyenne = montantTotal.divide(
                                        BigDecimal.valueOf(mutuellesAvecCotisation),
                                        2,
                                        RoundingMode.HALF_UP);
                        stats.setCotisationMoyenne(moyenne);
                } else {
                        stats.setCotisationMoyenne(BigDecimal.ZERO);
                }

                return stats;
        }

        /**
         * Statistiques sur les utilisateurs
         */
        private DashboardStatsResponse.UtilisateursStats getStatistiquesUtilisateurs() {
                DashboardStatsResponse.UtilisateursStats stats = new DashboardStatsResponse.UtilisateursStats();

                List<User> users = userRepository.findAll();

                stats.setTotal(users.size());
                stats.setActifs(users.stream()
                                .filter(u -> u.getStatut() != null && u.getStatut() == StatutUser.ACTIF).count());
                stats.setInactifs(users.stream()
                                .filter(u -> u.getStatut() == null || u.getStatut() != StatutUser.ACTIF).count());

                // Par rôle - Exclure SUPER_ADMIN
                Map<String, Long> parRole = users.stream()
                                .filter(u -> u.getRole() != null && !"SUPER_ADMIN".equals(u.getRole().getNom()))
                                .collect(Collectors.groupingBy(u -> u.getRole().getNom(), Collectors.counting()));
                stats.setParRole(parRole);

                // Nouveaux ce mois
                LocalDateTime debutMois = LocalDate.now().withDayOfMonth(1).atStartOfDay();
                long nouveauxCeMois = users.stream()
                                .filter(u -> u.getCreatedAt() != null && u.getCreatedAt().isAfter(debutMois))
                                .count();
                stats.setNouveauxCeMois(nouveauxCeMois);

                return stats;
        }

        /**
         * Statistiques sur les documents
         */
        private DashboardStatsResponse.DocumentsStats getStatistiquesDocuments() {
                DashboardStatsResponse.DocumentsStats stats = new DashboardStatsResponse.DocumentsStats();

                List<Document> documents = documentRepository.findAll();

                stats.setTotal(documents.size());
                stats.setPublies(documents.stream()
                                .filter(d -> d.getStatut() == StatutDocument.PUBLIE).count());
                stats.setBrouillons(documents.stream()
                                .filter(d -> d.getStatut() == StatutDocument.BROUILLON).count());
                stats.setArchives(documents.stream()
                                .filter(d -> d.getStatut() == StatutDocument.ARCHIVE).count());

                // Par type de fichier
                Map<String, Long> parType = documents.stream()
                                .collect(Collectors.groupingBy(d -> {
                                        String type = d.getTypeFichier();
                                        if (type == null)
                                                return "inconnu";
                                        if (type.contains("pdf"))
                                                return "pdf";
                                        if (type.contains("word") || type.contains("doc"))
                                                return "doc";
                                        if (type.contains("excel") || type.contains("xls"))
                                                return "xls";
                                        return "autre";
                                }, Collectors.counting()));
                stats.setParType(parType);

                // Taille totale
                long tailleTotal = documents.stream()
                                .map(Document::getTailleFichier)
                                .filter(Objects::nonNull)
                                .mapToLong(Long::longValue)
                                .sum();
                stats.setTailleTotal(tailleTotal);

                // Dernier upload
                documents.stream()
                                .map(Document::getDateCreation)
                                .filter(Objects::nonNull)
                                .max(LocalDateTime::compareTo)
                                .ifPresent(stats::setDernierUpload);

                return stats;
        }

        /**
         * Statistiques sur les adhérents
         */
        private DashboardStatsResponse.AdherentsStats getStatistiquesAdherents() {
                DashboardStatsResponse.AdherentsStats stats = new DashboardStatsResponse.AdherentsStats();

                List<Adherent> adherents = adherentRepository.findAll();

                stats.setTotal(adherents.size());
                stats.setActifs(adherents.stream().filter(a -> "ACTIF".equals(a.getStatut())).count());
                stats.setSuspendus(adherents.stream().filter(a -> !"ACTIF".equals(a.getStatut())).count());

                // Nouveaux ce mois - Note: Nécessite un champ dateCreation dans Adherent
                // Pour l'instant mis à 0 car le champ n'existe peut-être pas
                stats.setNouveauxCeMois(0);

                // Adhérents avec personnes à charge
                long avecPersonnesACharge = adherents.stream()
                                .filter(a -> a.getPersonnesACharge() != null && !a.getPersonnesACharge().isEmpty())
                                .count();
                stats.setAvecPersonnesACharge(avecPersonnesACharge);

                // Total personnes à charge
                long totalPersonnesACharge = adherents.stream()
                                .filter(a -> a.getPersonnesACharge() != null)
                                .mapToLong(a -> a.getPersonnesACharge().size())
                                .sum();
                stats.setTotalPersonnesACharge(totalPersonnesACharge);

                return stats;
        }

        /**
         * Statistiques sur les adhésions
         */
        private DashboardStatsResponse.AdhesionsStats getStatistiquesAdhesions() {
                DashboardStatsResponse.AdhesionsStats stats = new DashboardStatsResponse.AdhesionsStats();

                // TODO: Réactiver quand AdhesionRepository sera disponible
                /*
                 * List<Adhesion> adhesions = adhesionRepository.findAll();
                 * 
                 * stats.setTotal(adhesions.size());
                 * stats.setEnAttente(adhesions.stream()
                 * .filter(a -> a.getStatut() == StatutAdhesion.EN_ATTENTE).count());
                 * stats.setActives(adhesions.stream()
                 * .filter(a -> a.getStatut() == StatutAdhesion.ACTIVE).count());
                 * stats.setExpirees(adhesions.stream()
                 * .filter(a -> a.getStatut() == StatutAdhesion.SUSPENDUE).count());
                 * stats.setRejetees(adhesions.stream()
                 * .filter(a -> a.getStatut() == StatutAdhesion.RESILIEE).count());
                 * 
                 * // Par mutuelle
                 * Map<String, Long> parMutuelle = adhesions.stream()
                 * .filter(a -> a.getMutuelle() != null)
                 * .collect(Collectors.groupingBy(a -> a.getMutuelle().getNom(),
                 * Collectors.counting()));
                 * stats.setParMutuelle(parMutuelle);
                 * 
                 * // Par système d'adhésion
                 * Map<String, Long> parSysteme = adhesions.stream()
                 * .filter(a -> a.getSystemeAdhesion() != null)
                 * .collect(Collectors.groupingBy(a -> a.getSystemeAdhesion().getLibelle(),
                 * Collectors.counting()));
                 * stats.setParSystemeAdhesion(parSysteme);
                 */

                // Valeurs par défaut
                stats.setTotal(0);
                stats.setEnAttente(0);
                stats.setActives(0);
                stats.setExpirees(0);
                stats.setRejetees(0);
                stats.setParMutuelle(new HashMap<>());
                stats.setParSystemeAdhesion(new HashMap<>());

                // TODO: Réactiver quand AdhesionRepository sera disponible
                // Montant total collecté
                // BigDecimal montantTotal = adhesions.stream()
                // .filter(a -> a.getMontant() != null)
                // .map(a -> BigDecimal.valueOf(a.getMontant()))
                // .reduce(BigDecimal.ZERO, BigDecimal::add);
                stats.setMontantTotalCollecte(BigDecimal.ZERO);

                // Nouvelles adhésions ce mois
                // LocalDateTime debutMois = LocalDate.now().withDayOfMonth(1).atStartOfDay();
                // long nouveauCeMois = adhesions.stream()
                // .filter(a -> a.getDateAdhesion() != null &&
                // a.getDateAdhesion().isAfter(debutMois))
                // .count();
                stats.setNouveauCeMois(0);

                return stats;
        }

        /**
         * Statistiques sur les systèmes d'adhésion
         */
        private DashboardStatsResponse.SystemesAdhesionStats getStatistiquesSystemesAdhesion() {
                DashboardStatsResponse.SystemesAdhesionStats stats = new DashboardStatsResponse.SystemesAdhesionStats();

                List<SystemeAdhesion> systemes = systemeAdhesionRepository.findAll();

                stats.setTotal(systemes.size());
                stats.setActifs(systemes.stream()
                                .filter(s -> "ACTIF".equals(s.getStatut())).count());
                stats.setInactifs(systemes.stream()
                                .filter(s -> "INACTIF".equals(s.getStatut())).count());

                // Par mutuelle
                Map<String, Long> parMutuelle = systemes.stream()
                                .filter(s -> s.getMutuelle() != null)
                                .collect(Collectors.groupingBy(s -> s.getMutuelle().getNom(), Collectors.counting()));
                stats.setParMutuelle(parMutuelle);

                // Montant d'adhésion moyen
                long countAvecAdhesion = systemes.stream()
                                .filter(s -> s.getMontantAdhesion() != null
                                                && s.getMontantAdhesion().compareTo(BigDecimal.ZERO) > 0)
                                .count();
                if (countAvecAdhesion > 0) {
                        BigDecimal totalAdhesion = systemes.stream()
                                        .filter(s -> s.getMontantAdhesion() != null)
                                        .map(SystemeAdhesion::getMontantAdhesion)
                                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                        stats.setMontantAdhesionMoyen(totalAdhesion.divide(
                                        BigDecimal.valueOf(countAvecAdhesion), 2, RoundingMode.HALF_UP));
                } else {
                        stats.setMontantAdhesionMoyen(BigDecimal.ZERO);
                }

                // Montant de cotisation moyen
                long countAvecCotisation = systemes.stream()
                                .filter(s -> s.getMontantCotisation() != null
                                                && s.getMontantCotisation().compareTo(BigDecimal.ZERO) > 0)
                                .count();
                if (countAvecCotisation > 0) {
                        BigDecimal totalCotisation = systemes.stream()
                                        .filter(s -> s.getMontantCotisation() != null)
                                        .map(SystemeAdhesion::getMontantCotisation)
                                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                        stats.setMontantCotisationMoyen(totalCotisation.divide(
                                        BigDecimal.valueOf(countAvecCotisation), 2, RoundingMode.HALF_UP));
                } else {
                        stats.setMontantCotisationMoyen(BigDecimal.ZERO);
                }

                // Total adhésions utilisant ces systèmes
                // TODO: Réactiver quand AdhesionRepository sera disponible
                stats.setTotalAdhesionsUtilisees(0L); // adhesionRepository.count();

                return stats;
        }

        /**
         * Répartition géographique des mutuelles
         */
        public RepartitionGeographiqueResponse getRepartitionGeographique() {
                RepartitionGeographiqueResponse response = new RepartitionGeographiqueResponse();

                List<Region> regions = regionRepository.findAll();
                List<Mutuelle> mutuelles = mutuelleRepository.findAll();
                List<Adherent> adherents = adherentRepository.findAll();

                List<RepartitionGeographiqueResponse.RegionDetail> regionsDetails = regions.stream()
                                .map(region -> {
                                        RepartitionGeographiqueResponse.RegionDetail detail = new RepartitionGeographiqueResponse.RegionDetail();

                                        detail.setRegionId(region.getId());
                                        detail.setRegionNom(region.getNom());

                                        // Mutuelles de cette région
                                        List<Mutuelle> mutuellesRegion = mutuelles.stream()
                                                        .filter(m -> m.getRegion() != null
                                                                        && m.getRegion().getId().equals(region.getId()))
                                                        .collect(Collectors.toList());

                                        detail.setTotalMutuelles(mutuellesRegion.size());
                                        detail.setMutuellesActives(mutuellesRegion.stream()
                                                        .filter(m -> m.getStatut() == StatutMutuelle.ACTIVE).count());
                                        detail.setMutuellesAgreees(mutuellesRegion.stream()
                                                        .filter(Mutuelle::getEstAgreee).count());

                                        // Adhérents de cette région
                                        // Note: La localité ne contient plus de région, utiliser une autre approche
                                        long adherentsRegion = 0; // À implémenter avec la nouvelle structure
                                        detail.setTotalAdherents(adherentsRegion);

                                        // Provinces et communes - à implémenter si nécessaire
                                        detail.setProvinces(new ArrayList<>());

                                        return detail;
                                })
                                .sorted(Comparator.comparing(
                                                RepartitionGeographiqueResponse.RegionDetail::getTotalMutuelles)
                                                .reversed())
                                .collect(Collectors.toList());

                response.setRegions(regionsDetails);

                // Totaux
                RepartitionGeographiqueResponse.Totaux totaux = new RepartitionGeographiqueResponse.Totaux();
                totaux.setMutuelles(mutuelles.size());
                totaux.setAdherents(adherents.size());
                totaux.setRegions(regions.size());
                totaux.setProvinces(0); // À calculer si nécessaire
                totaux.setCommunes(0); // À calculer si nécessaire

                response.setTotaux(totaux);

                return response;
        }

        /**
         * Statistiques financières
         */
        public StatsFinancieresResponse getStatistiquesFinancieres() {
                StatsFinancieresResponse response = new StatsFinancieresResponse();

                List<Mutuelle> mutuelles = mutuelleRepository.findAll();
                List<BigDecimal> cotisations = mutuelles.stream()
                                .map(Mutuelle::getMontantCotisation)
                                .filter(Objects::nonNull)
                                .sorted()
                                .collect(Collectors.toList());

                StatsFinancieresResponse.CotisationsStats cotisationsStats = new StatsFinancieresResponse.CotisationsStats();

                if (!cotisations.isEmpty()) {
                        // Montants
                        BigDecimal total = cotisations.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
                        BigDecimal moyenne = total.divide(BigDecimal.valueOf(cotisations.size()), 2,
                                        RoundingMode.HALF_UP);
                        BigDecimal mediane = cotisations.get(cotisations.size() / 2);

                        cotisationsStats.setMontantTotal(total);
                        cotisationsStats.setMontantMoyen(moyenne);
                        cotisationsStats.setMontantMedian(mediane);
                        cotisationsStats.setMontantMin(cotisations.get(0));
                        cotisationsStats.setMontantMax(cotisations.get(cotisations.size() - 1));

                        // Par type
                        StatsFinancieresResponse.ParTypeStats parType = new StatsFinancieresResponse.ParTypeStats();

                        Map<TypeMutuelle, List<Mutuelle>> parTypeMutuelle = mutuelles.stream()
                                        .filter(m -> m.getType() != null && m.getMontantCotisation() != null)
                                        .collect(Collectors.groupingBy(Mutuelle::getType));

                        parTypeMutuelle.forEach((type, mutuellesList) -> {
                                BigDecimal totalType = mutuellesList.stream()
                                                .map(Mutuelle::getMontantCotisation)
                                                .reduce(BigDecimal.ZERO, BigDecimal::add);
                                BigDecimal moyenneType = totalType.divide(BigDecimal.valueOf(mutuellesList.size()), 2,
                                                RoundingMode.HALF_UP);

                                StatsFinancieresResponse.TypeCotisation typeCotisation = new StatsFinancieresResponse.TypeCotisation(
                                                totalType, moyenneType, mutuellesList.size());

                                if (type == TypeMutuelle.COMMUNAUTAIRE) {
                                        parType.setCommunautaire(typeCotisation);
                                } else if (type == TypeMutuelle.PROFESSIONNELLE) {
                                        parType.setProfessionnelle(typeCotisation);
                                } else {
                                        parType.setEntreprise(typeCotisation); // AUTRE
                                }
                        });

                        cotisationsStats.setParType(parType);

                        // Par région
                        List<StatsFinancieresResponse.TrancheRegion> parRegion = mutuelles.stream()
                                        .filter(m -> m.getRegion() != null && m.getMontantCotisation() != null)
                                        .collect(Collectors.groupingBy(Mutuelle::getRegion))
                                        .entrySet().stream()
                                        .map(entry -> {
                                                BigDecimal totalRegion = entry.getValue().stream()
                                                                .map(Mutuelle::getMontantCotisation)
                                                                .reduce(BigDecimal.ZERO, BigDecimal::add);
                                                BigDecimal moyenneRegion = totalRegion.divide(
                                                                BigDecimal.valueOf(entry.getValue().size()),
                                                                2,
                                                                RoundingMode.HALF_UP);
                                                return new StatsFinancieresResponse.TrancheRegion(
                                                                entry.getKey().getNom(),
                                                                totalRegion,
                                                                moyenneRegion);
                                        })
                                        .sorted(Comparator.comparing(StatsFinancieresResponse.TrancheRegion::getTotal)
                                                        .reversed())
                                        .collect(Collectors.toList());

                        cotisationsStats.setParTrancheRegion(parRegion);
                }

                response.setCotisations(cotisationsStats);

                // Stats adhérents finance
                StatsFinancieresResponse.AdherentsFinance adherentsFinance = new StatsFinancieresResponse.AdherentsFinance();
                long totalAdherents = adherentRepository.count();
                adherentsFinance.setTotalAdherents(totalAdherents);

                if (totalAdherents > 0 && !cotisations.isEmpty()) {
                        BigDecimal cotisationMoyenne = cotisationsStats.getMontantMoyen();
                        adherentsFinance.setCotisationMoyenneParAdherent(cotisationMoyenne);
                } else {
                        adherentsFinance.setCotisationMoyenneParAdherent(BigDecimal.ZERO);
                }

                response.setAdherents(adherentsFinance);

                return response;
        }

        /**
         * Statistiques sur les centres de santé
         */
        private DashboardStatsResponse.CentresSanteStats getStatistiquesCentresSante() {
                DashboardStatsResponse.CentresSanteStats stats = new DashboardStatsResponse.CentresSanteStats();

                List<CentreSante> centresSante = centreSanteRepository.findAll();

                stats.setTotal(centresSante.size());
                stats.setActifs(centresSante.stream().filter(c -> c.getStatut() == StatutCentreSante.ACTIF).count());
                stats.setInactifs(centresSante.stream().filter(c -> c.getStatut() == StatutCentreSante.INACTIF).count());

                // Par statut
                Map<String, Long> parStatut = centresSante.stream()
                                .collect(Collectors.groupingBy(
                                        c -> c.getStatut() != null ? c.getStatut().toString() : "UNKNOWN",
                                        Collectors.counting()));
                stats.setParStatut(parStatut);

                return stats;
        }

        /**
         * Statistiques sur les conventions
         */
        private DashboardStatsResponse.ConventionsStats getStatistiquesConventions() {
                DashboardStatsResponse.ConventionsStats stats = new DashboardStatsResponse.ConventionsStats();

                List<Convention> conventions = conventionRepository.findAll();

                stats.setTotal(conventions.size());
                stats.setActives(conventions.stream()
                                .filter(c -> c.getEstActif() != null && c.getEstActif() && c.getDeletedAt() == null)
                                .count());
                stats.setInactives(conventions.stream()
                                .filter(c -> (c.getEstActif() == null || !c.getEstActif()) && c.getDeletedAt() == null)
                                .count());

                // Par statut (actif/inactif)
                Map<String, Long> parStatut = conventions.stream()
                                .filter(c -> c.getDeletedAt() == null)
                                .collect(Collectors.groupingBy(
                                        c -> (c.getEstActif() != null && c.getEstActif()) ? "ACTIVE" : "INACTIVE",
                                        Collectors.counting()));
                stats.setParStatut(parStatut);

                return stats;
        }
}
