package com.example.gestionmutuelles.Admin.Dashboard.service;

import com.example.gestionmutuelles.Admin.Dashboard.dto.DashboardAdminResponse;
import com.example.gestionmutuelles.Admin.Dashboard.dto.DashboardAdminResponse.*;
import com.example.gestionmutuelles.Admin.Dashboard.dto.PrestationsStats;
import com.example.gestionmutuelles.Enum.StatutDocument;
import com.example.gestionmutuelles.Enum.TypeMutuelle;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.Repository.CotisationRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.Repository.FederationRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Entity.Mutuelle;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.repository.RegionRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.repository.CommuneRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.repository.ProvinceRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DOCUMENT.Repository.DocumentRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.structure_accompagnement.repository.StructureAccompagnementRepository;
import com.example.gestionmutuelles.Mutuelle.Adherent.Repository.AdherentRepository;
import com.example.gestionmutuelles.Mutuelle.Parrain.repository.ParrainRepository;
import com.example.gestionmutuelles.Mutuelle.PersonneACharge.Repository.PersonneAChargeRepository;
import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Entity.CentreSante;
import com.example.gestionmutuelles.Entity.Convention;
import com.example.gestionmutuelles.Entity.Cotisation;
import com.example.gestionmutuelles.Enum.StatutCentreSante;
import com.example.gestionmutuelles.Enum.StatutUser;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.UserRepository;
import com.example.gestionmutuelles.centre_sante.CentreSanteRepository;
import com.example.gestionmutuelles.Mutuelle.Convention.Repository.ConventionRepository;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Repository.BordereauRepository;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Repository.ActeMedicalRepository;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutBordereau;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutActeMedical;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Service pour gérer le dashboard administrateur
 */
@Service
@Transactional(readOnly = true)
public class DashboardAdminService {

        private final MutuelleRepository mutuelleRepository;
        private final FederationRepository federationRepository;
        private final RegionRepository regionRepository;
        private final CommuneRepository communeRepository;
        private final ProvinceRepository provinceRepository;
        private final DocumentRepository documentRepository;
        private final StructureAccompagnementRepository structureAccompagnementRepository;
        private final AdherentRepository adherentRepository;
        private final PersonneAChargeRepository personneAChargeRepository;
        private final ParrainRepository parrainRepository;
        private final CotisationRepository cotisationRepository;
        private final UserRepository userRepository;
        private final CentreSanteRepository centreSanteRepository;
        private final ConventionRepository conventionRepository;
        private final BordereauRepository bordereauRepository;
        private final ActeMedicalRepository acteMedicalRepository;

        public DashboardAdminService(
                        MutuelleRepository mutuelleRepository,
                        FederationRepository federationRepository,
                        RegionRepository regionRepository,
                        CommuneRepository communeRepository,
                        ProvinceRepository provinceRepository,
                        DocumentRepository documentRepository,
                        StructureAccompagnementRepository structureAccompagnementRepository,
                        AdherentRepository adherentRepository,
                        PersonneAChargeRepository personneAChargeRepository,
                        ParrainRepository parrainRepository,
                        CotisationRepository cotisationRepository,
                        UserRepository userRepository,
                        CentreSanteRepository centreSanteRepository,
                        ConventionRepository conventionRepository,
                        BordereauRepository bordereauRepository,
                        ActeMedicalRepository acteMedicalRepository) {
                this.mutuelleRepository = mutuelleRepository;
                this.federationRepository = federationRepository;
                this.regionRepository = regionRepository;
                this.communeRepository = communeRepository;
                this.provinceRepository = provinceRepository;
                this.documentRepository = documentRepository;
                this.structureAccompagnementRepository = structureAccompagnementRepository;
                this.adherentRepository = adherentRepository;
                this.personneAChargeRepository = personneAChargeRepository;
                this.parrainRepository = parrainRepository;
                this.cotisationRepository = cotisationRepository;
                this.userRepository = userRepository;
                this.centreSanteRepository = centreSanteRepository;
                this.conventionRepository = conventionRepository;
                this.bordereauRepository = bordereauRepository;
                this.acteMedicalRepository = acteMedicalRepository;
        }

        /**
         * Récupère toutes les statistiques du dashboard admin
         */
        public DashboardAdminResponse getStatistiquesDashboard(Integer annee) {
                return getStatistiquesDashboard(annee, null, null);
        }

        /**
         * Récupère toutes les statistiques du dashboard admin avec filtres optionnels
         * 
         * @param annee         L'année à filtrer (optionnel)
         * @param centreSanteId Le centre de santé à filtrer (optionnel)
         * @param mutuelleId    La mutuelle à filtrer (optionnel)
         */
        public DashboardAdminResponse getStatistiquesDashboard(Integer annee, UUID centreSanteId, UUID mutuelleId) {
                DashboardAdminResponse response = new DashboardAdminResponse();

                // Utiliser l'année en cours si non spécifiée
                int anneeCible = (annee != null) ? annee : LocalDate.now().getYear();

                // 1. Statistiques globales
                response.setStatistiquesGlobales(getStatistiquesGlobales());

                // 2. Bénéficiaires des 6 derniers mois (adhérents + personnes à charge)
                response.setBeneficiairesSixDerniersMois(getBeneficiairesSixDerniersMois());

                // 3. Adhérents des 6 derniers mois (adhérents uniquement)
                response.setAdherentsSixDerniersMois(getAdherentsSixDerniersMois());

                // 4. Mutuelles par catégorie
                response.setMutuellesParCategorie(getMutuellesParCategorie());

                // 5. Régions avec le plus de mutuelles (top 10)
                response.setRegionsAvecPlusDeMutuelles(getRegionsAvecPlusDeMutuelles());

                // 6. Cotisations par mois pour l'année
                response.setCotisationsParMois(getCotisationsParMois(anneeCible));

                // 7. Top 5 mutuelles par bénéficiaires
                response.setTopMutuellesBeneficiaires(getTopMutuellesByBeneficiaires());

                // 8. Top 5 mutuelles par cotisations payées
                response.setTopMutellesCotisations(getTopMutellesByCotisations(anneeCible));

                // 9. Statistiques des prestations et remboursements (avec filtres optionnels)
                response.setPrestationsStats(getPrestationsStats(centreSanteId, mutuelleId));

                return response;
        }

        /**
         * Calcule les statistiques globales
         */
        private StatistiquesGlobales getStatistiquesGlobales() {
                StatistiquesGlobales stats = new StatistiquesGlobales();

                // Mutuelles
                stats.setTotalMutuelles(mutuelleRepository.count());
                stats.setTotalMutuellesAgrees(mutuelleRepository.countByEstAgreee(true));
                stats.setTotalMutuellesNonAgrees(mutuelleRepository.countByEstAgreee(false));

                // Fédérations et unions (via requêtes personnalisées si nécessaire)
                stats.setTotalFederations(federationRepository.count());
                stats.setTotalUnions(mutuelleRepository.countByUnionIdIsNotNull());

                // Structures et divisions administratives
                stats.setTotalStructuresAccompagnement(structureAccompagnementRepository.count());
                stats.setTotalRegions(regionRepository.count());
                stats.setTotalCommunes(communeRepository.count());
                stats.setTotalProvinces(provinceRepository.count());

                // Documents et actualités
                stats.setTotalActualitesPubliees(0L); // TODO: implémenter quand entité Actualité sera créée
                stats.setTotalDocumentations(documentRepository.countByStatut(StatutDocument.PUBLIE));

                // Parrains et bénéficiaires
                stats.setTotalParrains(parrainRepository.countByDeletedAtIsNull());

                long totalAdherents = adherentRepository.countByDeletedAtIsNull();
                long totalPersonnesACharge = personneAChargeRepository.countByDeletedAtIsNull();

                stats.setTotalAdherents(totalAdherents);
                stats.setTotalPersonnesACharge(totalPersonnesACharge);
                stats.setTotalBeneficiaires(totalAdherents + totalPersonnesACharge);

                // Centres de santé
                stats.setTotalCentresSante(centreSanteRepository.count());

                // Utilisateurs
                stats.setUtilisateurs(getStatistiquesUtilisateurs());

                // Centres de santé détaillés
                stats.setCentresSante(getStatistiquesCentresSante());

                // Conventions
                stats.setConventions(getStatistiquesConventions());

                return stats;
        }

        /**
         * Récupère le nombre d'adhérents + personnes à charge des 6 derniers mois
         * basé sur la date d'adhésion
         */
        private DashboardAdminResponse.BeneficiairesSixDerniersMois getBeneficiairesSixDerniersMois() {
                DashboardAdminResponse.BeneficiairesSixDerniersMois result = new DashboardAdminResponse.BeneficiairesSixDerniersMois();
                List<DashboardAdminResponse.BeneficiairesSixDerniersMois.MoisData> donnees = new ArrayList<>();

                YearMonth moisActuel = YearMonth.now();

                // Boucle sur les 6 derniers mois
                for (int i = 5; i >= 0; i--) {
                        YearMonth mois = moisActuel.minusMonths(i);
                        LocalDate debut = mois.atDay(1);
                        LocalDate fin = mois.atEndOfMonth();

                        // Compter les adhérents + personnes à charge par date d'adhésion
                        long countAdherents = adherentRepository.countByDateAdhesionBetweenAndDeletedAtIsNull(debut,
                                        fin);
                        long countPersonnesACharge = personneAChargeRepository
                                        .countByDateAdhesionBetweenAndDeletedAtIsNull(debut,
                                                        fin);
                        long count = countAdherents + countPersonnesACharge;

                        String moisNom = mois.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH) + " "
                                        + mois.getYear();
                        String moisCode = mois.toString(); // Format: 2026-02

                        donnees.add(new DashboardAdminResponse.BeneficiairesSixDerniersMois.MoisData(moisCode, moisNom,
                                        count));
                }

                result.setDonnees(donnees);
                return result;
        }

        /**
         * Récupère les adhérents des 6 derniers mois (adhérents uniquement, sans
         * personnes à charge)
         */
        private DashboardAdminResponse.AdherentsSixDerniersMois getAdherentsSixDerniersMois() {
                DashboardAdminResponse.AdherentsSixDerniersMois result = new DashboardAdminResponse.AdherentsSixDerniersMois();
                List<DashboardAdminResponse.AdherentsSixDerniersMois.MoisData> donnees = new ArrayList<>();

                YearMonth moisActuel = YearMonth.now();

                // Boucle sur les 6 derniers mois
                for (int i = 5; i >= 0; i--) {
                        YearMonth mois = moisActuel.minusMonths(i);
                        LocalDate debut = mois.atDay(1);
                        LocalDate fin = mois.atEndOfMonth();

                        // Compter les adhérents uniquement par date d'adhésion
                        long countAdherents = adherentRepository.countByDateAdhesionBetweenAndDeletedAtIsNull(debut,
                                        fin);

                        String moisNom = mois.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH) + " "
                                        + mois.getYear();
                        String moisCode = mois.toString(); // Format: 2026-02

                        donnees.add(new DashboardAdminResponse.AdherentsSixDerniersMois.MoisData(moisCode, moisNom,
                                        countAdherents));
                }

                result.setDonnees(donnees);
                return result;
        }

        /**
         * Récupère la répartition des mutuelles par catégorie
         */
        private MutuellesParCategorie getMutuellesParCategorie() {
                MutuellesParCategorie stats = new MutuellesParCategorie();

                stats.setCommunautaire(mutuelleRepository.countByType(TypeMutuelle.COMMUNAUTAIRE));
                stats.setProfessionnelle(mutuelleRepository.countByType(TypeMutuelle.PROFESSIONNELLE));
                stats.setInitiativeMutualiste(mutuelleRepository.countByType(TypeMutuelle.INITIATIVE_MUTUALISTE));
                stats.setAutre(mutuelleRepository.countByType(TypeMutuelle.AUTRE));

                return stats;
        }

        /**
         * Récupère les régions avec le plus de mutuelles
         */
        private List<RegionMutuelles> getRegionsAvecPlusDeMutuelles() {
                // Récupérer toutes les mutuelles avec leur région
                List<Object[]> results = mutuelleRepository.countMutuellesParRegion();

                return results.stream()
                                .map(row -> new RegionMutuelles(
                                                (String) row[0], // Nom de la région
                                                ((Number) row[1]).longValue() // Nombre de mutuelles
                                ))
                                .sorted((a, b) -> Long.compare(b.getNombreMutuelles(), a.getNombreMutuelles()))
                                .limit(10)
                                .collect(Collectors.toList());
        }

        /**
         * Récupère les montants de cotisations par mois pour une année donnée
         */
        private List<CotisationsMensuelle> getCotisationsParMois(int annee) {
                List<CotisationsMensuelle> result = new ArrayList<>();

                // Boucle sur les 12 mois de l'année
                for (int mois = 1; mois <= 12; mois++) {
                        YearMonth yearMonth = YearMonth.of(annee, mois);

                        // Récupérer le montant total des cotisations de ce mois
                        BigDecimal montantTotal = cotisationRepository.sumMontantPayeByYearAndMonth(annee, mois);
                        if (montantTotal == null) {
                                montantTotal = BigDecimal.ZERO;
                        }

                        String moisNom = yearMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH);
                        String moisCode = yearMonth.toString(); // Format: 2026-01

                        result.add(new CotisationsMensuelle(moisCode, moisNom, montantTotal));
                }

                return result;
        }

        /**
         * Récupère les statistiques des utilisateurs
         */
        private DashboardAdminResponse.UtilisateursStats getStatistiquesUtilisateurs() {
                DashboardAdminResponse.UtilisateursStats stats = new DashboardAdminResponse.UtilisateursStats();

                List<User> users = userRepository.findAll();

                stats.setTotal(users.size());
                stats.setActifs((int) users.stream()
                                .filter(u -> u.getStatut() != null && u.getStatut() == StatutUser.ACTIF).count());
                stats.setInactifs((int) users.stream()
                                .filter(u -> u.getStatut() == null || u.getStatut() != StatutUser.ACTIF).count());

                // Par rôle - Exclure SUPER_ADMIN
                Map<String, Long> parRole = users.stream()
                                .filter(u -> u.getRole() != null && !"SUPER_ADMIN".equals(u.getRole().getNom()))
                                .collect(Collectors.groupingBy(u -> u.getRole().getNom(), Collectors.counting()));
                stats.setParRole(parRole);

                // Nouveaux ce mois
                LocalDate debutMois = LocalDate.now().withDayOfMonth(1);
                long nouveauxCeMois = users.stream()
                                .filter(u -> u.getCreatedAt() != null
                                                && (u.getCreatedAt().toLocalDate().isAfter(debutMois)
                                                                || u.getCreatedAt().toLocalDate().isEqual(debutMois)))
                                .count();
                stats.setNouveauxCeMois(nouveauxCeMois);

                return stats;
        }

        /**
         * Récupère les statistiques des centres de santé
         */
        private DashboardAdminResponse.CentresSanteStats getStatistiquesCentresSante() {
                DashboardAdminResponse.CentresSanteStats stats = new DashboardAdminResponse.CentresSanteStats();

                // Récupérer les centres de santé non supprimés
                List<CentreSante> centresSante = centreSanteRepository.findAll().stream()
                                .filter(c -> c.getDeletedAt() == null)
                                .collect(Collectors.toList());

                stats.setTotal(centresSante.size());
                stats.setActifs((int) centresSante.stream().filter(c -> c.getStatut() == StatutCentreSante.ACTIF)
                                .count());
                stats.setInactifs((int) centresSante.stream().filter(c -> c.getStatut() == StatutCentreSante.INACTIF)
                                .count());

                // Par statut
                Map<String, Long> parStatut = centresSante.stream()
                                .collect(Collectors.groupingBy(
                                                c -> c.getStatut() != null ? c.getStatut().toString() : "UNKNOWN",
                                                Collectors.counting()));
                stats.setParStatut(parStatut);

                return stats;
        }

        /**
         * Récupère les statistiques des conventions
         */
        private DashboardAdminResponse.ConventionsStats getStatistiquesConventions() {
                DashboardAdminResponse.ConventionsStats stats = new DashboardAdminResponse.ConventionsStats();

                // Récupérer les conventions non supprimées
                List<Convention> conventions = conventionRepository.findAll().stream()
                                .filter(c -> c.getDeletedAt() == null)
                                .collect(Collectors.toList());

                stats.setTotal(conventions.size());
                stats.setActives((int) conventions.stream()
                                .filter(c -> c.getEstActif() != null && c.getEstActif())
                                .count());
                stats.setInactives((int) conventions.stream()
                                .filter(c -> c.getEstActif() == null || !c.getEstActif())
                                .count());

                // Par statut (actif/inactif)
                Map<String, Long> parStatut = conventions.stream()
                                .collect(Collectors.groupingBy(
                                                c -> (c.getEstActif() != null && c.getEstActif()) ? "ACTIVE"
                                                                : "INACTIVE",
                                                Collectors.counting()));
                stats.setParStatut(parStatut);

                return stats;
        }

        /**
         * Récupère le top 5 des mutuelles par nombre de bénéficiaires (adhérents +
         * personnes à charge)
         */
        private List<DashboardAdminResponse.MutuelleTopBeneficiaires> getTopMutuellesByBeneficiaires() {
                List<Mutuelle> mutuelles = mutuelleRepository.findAll();

                return mutuelles.stream()
                                .map(m -> {
                                        // Compter les adhérents actifs (non supprimés) par mutuelle
                                        long adherents = adherentRepository.findAll().stream()
                                                        .filter(a -> a.getLocalite() != null
                                                                        && a.getLocalite().getMutuelleId() != null
                                                                        && a.getLocalite().getMutuelleId()
                                                                                        .equals(m.getId())
                                                                        && a.getDeletedAt() == null)
                                                        .count();

                                        // Compter les personnes à charge actives (non supprimées) par mutuelle
                                        long personnesACharge = personneAChargeRepository.findAll().stream()
                                                        .filter(p -> p.getAdherent() != null
                                                                        && p.getAdherent().getLocalite() != null
                                                                        && p.getAdherent().getLocalite()
                                                                                        .getMutuelleId() != null
                                                                        && p.getAdherent().getLocalite().getMutuelleId()
                                                                                        .equals(m.getId())
                                                                        && p.getDeletedAt() == null)
                                                        .count();

                                        long total = adherents + personnesACharge;
                                        return new DashboardAdminResponse.MutuelleTopBeneficiaires(
                                                        m.getId().toString(),
                                                        m.getNom(),
                                                        total,
                                                        adherents,
                                                        personnesACharge);
                                })
                                .filter(item -> item.getNombreBeneficiaires() > 0)
                                .sorted((a, b) -> Long.compare(b.getNombreBeneficiaires(), a.getNombreBeneficiaires()))
                                .limit(5)
                                .collect(Collectors.toList());
        }

        /**
         * Récupère le top 5 des mutuelles par cotisations payées pour une année donnée
         */
        private List<DashboardAdminResponse.MutuelleTopCotisations> getTopMutellesByCotisations(int annee) {
                List<Mutuelle> mutuelles = mutuelleRepository.findAll();

                return mutuelles.stream()
                                .map(m -> {
                                        // Récupérer toutes les cotisations pour cette mutuelle et année
                                        BigDecimal montantTotal = cotisationRepository.findAll().stream()
                                                        .filter(c -> c.getAnnee() != null
                                                                        && c.getAnnee() == annee
                                                                        && c.getDeletedAt() == null
                                                                        && ((c.getAdherent() != null
                                                                                        && c.getAdherent()
                                                                                                        .getLocalite() != null
                                                                                        && c.getAdherent().getLocalite()
                                                                                                        .getMutuelleId() != null
                                                                                        && c.getAdherent().getLocalite()
                                                                                                        .getMutuelleId()
                                                                                                        .equals(m.getId()))
                                                                                        ||
                                                                                        (c.getPersonneACharge() != null
                                                                                                        && c.getPersonneACharge()
                                                                                                                        .getAdherent() != null
                                                                                                        && c.getPersonneACharge()
                                                                                                                        .getAdherent()
                                                                                                                        .getLocalite() != null
                                                                                                        && c.getPersonneACharge()
                                                                                                                        .getAdherent()
                                                                                                                        .getLocalite()
                                                                                                                        .getMutuelleId() != null
                                                                                                        && c.getPersonneACharge()
                                                                                                                        .getAdherent()
                                                                                                                        .getLocalite()
                                                                                                                        .getMutuelleId()
                                                                                                                        .equals(m.getId()))))
                                                        .map(Cotisation::getMontantPaye)
                                                        .filter(mp -> mp != null)
                                                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                                        return new DashboardAdminResponse.MutuelleTopCotisations(
                                                        m.getId().toString(),
                                                        m.getNom(),
                                                        montantTotal);
                                })
                                .filter(item -> item.getMontantCotisationPaye().compareTo(BigDecimal.ZERO) > 0)
                                .sorted((a, b) -> b.getMontantCotisationPaye().compareTo(a.getMontantCotisationPaye()))
                                .limit(5)
                                .collect(Collectors.toList());
        }

        /**
         * Calcule les statistiques des prestations et remboursements par mois
         * Récupère les actes médicaux avec les statuts VALIDE et REMBOURSE
         * Groupe par mois et calcule : montantTotal, partBeneficiaire, partMutuelle
         * 
         * @param centreSanteId Filtre optionnel sur le centre de santé
         * @param mutuelleId    Filtre optionnel sur la mutuelle
         */
        private PrestationsStats getPrestationsStats(UUID centreSanteId, UUID mutuelleId) {
                PrestationsStats stats = new PrestationsStats();

                // Récupérer tous les actes médicaux avec statuts VALIDE ou REMBOURSE
                List<com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.ActeMedical> actes = acteMedicalRepository
                                .findAll().stream()
                                .filter(a -> a.getStatut() == StatutActeMedical.VALIDE
                                                || a.getStatut() == StatutActeMedical.REMBOURSE)
                                .filter(a -> centreSanteId == null || (a.getCentreSante() != null
                                                && a.getCentreSante().getId().equals(centreSanteId)))
                                .filter(a -> mutuelleId == null || (a.getMutuelle() != null
                                                && a.getMutuelle().getId().equals(mutuelleId)))
                                .collect(Collectors.toList());

                if (actes.isEmpty()) {
                        return stats;
                }

                // Grouper par YearMonth (dateActe)
                Map<YearMonth, List<com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.ActeMedical>> actesParMois = actes
                                .stream()
                                .collect(Collectors.groupingBy(a -> YearMonth.from(a.getDateActe())));

                // Trier les mois et créer les données
                List<PrestationsStats.PrestationsMensuelle> donnees = new ArrayList<>();

                actesParMois.entrySet().stream()
                                .sorted(Map.Entry.comparingByKey())
                                .forEach(entry -> {
                                        YearMonth mois = entry.getKey();
                                        List<com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.ActeMedical> actesDelaMois = entry
                                                        .getValue();

                                        // Calculer les totaux pour ce mois
                                        BigDecimal montantTotal = actesDelaMois.stream()
                                                        .map(com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.ActeMedical::getMontantTotal)
                                                        .filter(m -> m != null)
                                                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                                        BigDecimal partBeneficiaire = actesDelaMois.stream()
                                                        .map(com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.ActeMedical::getPartBeneficiaire)
                                                        .filter(m -> m != null)
                                                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                                        BigDecimal partMutuelle = actesDelaMois.stream()
                                                        .map(com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.ActeMedical::getPartMutuelle)
                                                        .filter(m -> m != null)
                                                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                                        // Ajouter à la liste avec noms de mois
                                        String moisCode = mois.toString();
                                        String moisNom = mois.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH)
                                                        + " " + mois.getYear();

                                        donnees.add(new PrestationsStats.PrestationsMensuelle(
                                                        moisCode,
                                                        moisNom,
                                                        montantTotal,
                                                        partBeneficiaire,
                                                        partMutuelle));
                                });

                stats.setDonnees(donnees);
                return stats;
        }
}
