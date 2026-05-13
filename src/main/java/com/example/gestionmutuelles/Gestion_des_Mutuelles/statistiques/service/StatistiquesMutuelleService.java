package com.example.gestionmutuelles.Gestion_des_Mutuelles.statistiques.service;

import com.example.gestionmutuelles.Entity.*;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.statistiques.dto.StatistiquesMutuelleResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.statistiques.dto.StatistiquesMutuelleResponse.*;
import com.example.gestionmutuelles.Mutuelle.Adherent.Repository.AdherentRepository;
import com.example.gestionmutuelles.Mutuelle.PersonneACharge.Repository.PersonneAChargeRepository;
import com.example.gestionmutuelles.Mutuelle.Parrain.repository.ParrainRepository;
import com.example.gestionmutuelles.Mutuelle.Localite.Repository.LocaliteRepository;
import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Repository.SystemeAdhesionRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.Repository.CotisationRepository;
import com.example.gestionmutuelles.Mutuelle.Convention.Repository.ConventionRepository;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Repository.ActeMedicalRepository;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Repository.BordereauRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class StatistiquesMutuelleService {

    private final MutuelleRepository mutuelleRepository;
    private final AdherentRepository adherentRepository;
    private final PersonneAChargeRepository personneAChargeRepository;
    private final ParrainRepository parrainRepository;
    private final LocaliteRepository localiteRepository;
    private final SystemeAdhesionRepository systemeAdhesionRepository;
    private final CotisationRepository cotisationRepository;
    private final ConventionRepository conventionRepository;
    private final ActeMedicalRepository acteMedicalRepository;
    private final BordereauRepository bordereauRepository;

    public StatistiquesMutuelleService(
            MutuelleRepository mutuelleRepository,
            AdherentRepository adherentRepository,
            PersonneAChargeRepository personneAChargeRepository,
            ParrainRepository parrainRepository,
            LocaliteRepository localiteRepository,
            SystemeAdhesionRepository systemeAdhesionRepository,
            CotisationRepository cotisationRepository,
            ConventionRepository conventionRepository,
            ActeMedicalRepository acteMedicalRepository,
            BordereauRepository bordereauRepository) {
        this.mutuelleRepository = mutuelleRepository;
        this.adherentRepository = adherentRepository;
        this.personneAChargeRepository = personneAChargeRepository;
        this.parrainRepository = parrainRepository;
        this.localiteRepository = localiteRepository;
        this.systemeAdhesionRepository = systemeAdhesionRepository;
        this.cotisationRepository = cotisationRepository;
        this.conventionRepository = conventionRepository;
        this.acteMedicalRepository = acteMedicalRepository;
        this.bordereauRepository = bordereauRepository;
    }

    /**
     * Récupère toutes les statistiques d'une mutuelle
     */
    public StatistiquesMutuelleResponse getStatistiquesMutuelle(UUID mutuelleId) {
        Mutuelle mutuelle = mutuelleRepository.findById(mutuelleId)
                .orElseThrow(() -> new RuntimeException("Mutuelle non trouvée"));

        StatistiquesMutuelleResponse response = new StatistiquesMutuelleResponse();

        // Informations de base
        response.setMutuelle(buildInfosMutuelle(mutuelle));

        // Statistiques générales
        response.setStatistiques(buildStatistiquesGenerales(mutuelleId));

        // Statistiques par système d'adhésion
        response.setSystemesAdhesion(buildSystemesAdhesionStats(mutuelleId));

        // Évolution des adhésions (12 derniers mois)
        response.setEvolutionAdhesions(buildEvolutionAdhesions(mutuelleId));

        // Statistiques des packs de soins
        // TODO: Activer quand les entités PackSoin et Prestation seront disponibles
        // response.setPacksSoins(buildStatistiquesPacksSoins(mutuelleId));

        // Statistiques des prestations
        // TODO: Activer quand les entités PackSoin et Prestation seront disponibles
        // response.setPrestations(buildStatistiquesPrestations());

        // Statistiques géographiques
        response.setGeographie(buildStatistiquesGeographiques(mutuelleId));

        // Statistiques financières
        response.setFinances(buildStatistiquesFinancieres(mutuelleId, mutuelle));

        // Statistiques de cotisations
        response.setCotisations(buildStatistiquesCotisations(mutuelleId));

        // Statistiques de santé
        response.setSante(buildStatistiquesSante(mutuelleId));

        return response;
    }

    private InfosMutuelle buildInfosMutuelle(Mutuelle mutuelle) {
        InfosMutuelle infos = new InfosMutuelle();
        infos.setId(mutuelle.getId().toString());
        infos.setNom(mutuelle.getNom());
        infos.setSigle(mutuelle.getAbbreviation()); // Utiliser abbreviation au lieu de sigle
        infos.setNumeroAgrement(null); // Champ non disponible dans l'entité
        infos.setDateAgrement(null); // Champ non disponible dans l'entité
        infos.setEstAgreee(mutuelle.getEstAgreee());
        infos.setCategorie(mutuelle.getType() != null ? mutuelle.getType().name() : null); // Utiliser type au lieu de
                                                                                           // categorie
        infos.setRegion(mutuelle.getRegion() != null ? mutuelle.getRegion().getNom() : null);
        infos.setEmail(mutuelle.getMail()); // Utiliser mail au lieu de email
        infos.setTelephone(mutuelle.getTelephone());
        return infos;
    }

    private StatistiquesGenerales buildStatistiquesGenerales(UUID mutuelleId) {
        StatistiquesGenerales stats = new StatistiquesGenerales();

        // Compter les adhérents par statut
        long adherentsActifs = countAdherentsByStatut(mutuelleId, "ACTIF");
        long adherentsInactifs = countAdherentsByStatut(mutuelleId, "INACTIF");
        long adherentsSuspendus = countAdherentsByStatut(mutuelleId, "SUSPENDU");

        stats.setNombreAdherents(adherentsActifs + adherentsInactifs + adherentsSuspendus);
        stats.setNombreAdherentsActifs(adherentsActifs);
        stats.setNombreAdherentsInactifs(adherentsInactifs);
        stats.setNombreAdherentsSuspendus(adherentsSuspendus);

        // Compter les personnes à charge
        long personnesAChargeActives = countPersonnesAChargeByStatut(mutuelleId, "ACTIF");
        long personnesACharge = personnesAChargeActives +
                countPersonnesAChargeByStatut(mutuelleId, "INACTIF") +
                countPersonnesAChargeByStatut(mutuelleId, "SUSPENDU");

        stats.setNombrePersonnesACharge(personnesACharge);
        stats.setNombrePersonnesAChargeActives(personnesAChargeActives);
        stats.setNombreTotalBeneficiaires(stats.getNombreAdherents() + personnesACharge);

        // Compter les parrains
        stats.setNombreParrains(parrainRepository.countByMutuelleId(mutuelleId));

        // Compter les localités
        stats.setNombreLocalites(localiteRepository.countByMutuelleId(mutuelleId));

        // Compter les systèmes d'adhésion
        stats.setNombreSystemesAdhesion(systemeAdhesionRepository.countByMutuelleId(mutuelleId));

        return stats;
    }

    private List<SystemeAdhesionStats> buildSystemesAdhesionStats(UUID mutuelleId) {
        List<SystemeAdhesion> systemes = systemeAdhesionRepository.findByMutuelleId(mutuelleId);

        return systemes.stream().map(systeme -> {
            SystemeAdhesionStats stats = new SystemeAdhesionStats();
            stats.setId(systeme.getId().toString());
            stats.setNom(systeme.getLibelle());
            stats.setType(systeme.getCode());
            stats.setMontantAdhesion(systeme.getMontantAdhesion());
            stats.setMontantCotisation(systeme.getMontantCotisation());

            // Compter adhérents par système
            stats.setNombreAdherents(countAdherentsBySysteme(systeme.getId()));
            stats.setNombrePersonnesACharge(countPersonnesAChargeBySysteme(systeme.getId()));

            return stats;
        }).collect(Collectors.toList());
    }

    private List<EvolutionMensuelle> buildEvolutionAdhesions(UUID mutuelleId) {
        List<EvolutionMensuelle> evolution = new ArrayList<>();
        YearMonth now = YearMonth.now();

        for (int i = 11; i >= 0; i--) {
            YearMonth mois = now.minusMonths(i);
            LocalDate debut = mois.atDay(1);
            LocalDate fin = mois.atEndOfMonth();

            EvolutionMensuelle ev = new EvolutionMensuelle();
            ev.setMois(mois.format(DateTimeFormatter.ofPattern("yyyy-MM")));
            ev.setNouveauxAdherents(countAdherentsCreatedBetween(mutuelleId, debut, fin));
            ev.setNouvellesPersonnesACharge(countPersonnesAChargeCreatedBetween(mutuelleId, debut, fin));
            ev.setTotalBeneficiaires(ev.getNouveauxAdherents() + ev.getNouvellesPersonnesACharge());

            evolution.add(ev);
        }

        return evolution;
    }

    // TODO: Activer quand les entités PackSoin et Prestation seront disponibles
    /*
     * private StatistiquesPacksSoins buildStatistiquesPacksSoins(UUID mutuelleId) {
     * StatistiquesPacksSoins stats = new StatistiquesPacksSoins();
     * 
     * List<PackSoin> packsActifs =
     * packSoinRepository.findByMutuelleIdAndActif(mutuelleId, true);
     * List<PackSoin> packsInactifs =
     * packSoinRepository.findByMutuelleIdAndActif(mutuelleId, false);
     * 
     * List<PackSoin> tousLesPacks = new ArrayList<>();
     * tousLesPacks.addAll(packsActifs);
     * tousLesPacks.addAll(packsInactifs);
     * 
     * stats.setNombrePacksTotal(tousLesPacks.size());
     * stats.setNombrePacksActifs(packsActifs.size());
     * 
     * List<StatistiquesPacksSoins.PackSoinStats> packStats =
     * tousLesPacks.stream().map(pack -> {
     * StatistiquesPacksSoins.PackSoinStats ps = new
     * StatistiquesPacksSoins.PackSoinStats();
     * ps.setId(pack.getId().toString());
     * ps.setCode(pack.getCode());
     * ps.setNom(pack.getNom());
     * ps.setMontantCotisation(pack.getMontantCotisation());
     * ps.setPeriodicite(pack.getPeriodicite().name());
     * ps.setActif(pack.getActif());
     * 
     * int nombrePrestations =
     * prestationsPackRepository.findByPackSoinId(pack.getId()).size();
     * ps.setNombrePrestations(nombrePrestations);
     * 
     * ps.setNombreSouscriptions(0L);
     * 
     * return ps;
     * }).collect(Collectors.toList());
     * 
     * stats.setPacks(packStats);
     * return stats;
     * }
     * 
     * private StatistiquesPrestations buildStatistiquesPrestations() {
     * StatistiquesPrestations stats = new StatistiquesPrestations();
     * 
     * long total = prestationRepository.count();
     * stats.setNombrePrestationsTotal(total);
     * 
     * long actives = prestationRepository.count((root, query, cb) ->
     * cb.equal(root.get("actif"), true)
     * );
     * stats.setNombrePrestationsActives(actives);
     * 
     * StatistiquesPrestations.RepartitionParCategorie repartition =
     * new StatistiquesPrestations.RepartitionParCategorie();
     * 
     * repartition.setConsultation(countPrestationsByCategorie(CategoriePrestation.
     * CONSULTATION));
     * repartition.setAnalyse(countPrestationsByCategorie(CategoriePrestation.
     * ANALYSE));
     * repartition.setHospitalisation(countPrestationsByCategorie(
     * CategoriePrestation.HOSPITALISATION));
     * repartition.setActe(countPrestationsByCategorie(CategoriePrestation.ACTE));
     * repartition.setMedicament(countPrestationsByCategorie(CategoriePrestation.
     * MEDICAMENT));
     * 
     * stats.setRepartitionCategories(repartition);
     * return stats;
     * }
     * 
     * private long countPrestationsByCategorie(CategoriePrestation categorie) {
     * return prestationRepository.count((root, query, cb) ->
     * cb.equal(root.get("categorie"), categorie)
     * );
     * }
     */

    private StatistiquesGeographiques buildStatistiquesGeographiques(UUID mutuelleId) {
        StatistiquesGeographiques geo = new StatistiquesGeographiques();
        List<Localite> localites = localiteRepository.findByMutuelleId(mutuelleId);

        List<StatistiquesGeographiques.LocaliteStats> localitesStats = localites.stream().map(localite -> {
            StatistiquesGeographiques.LocaliteStats stats = new StatistiquesGeographiques.LocaliteStats();
            stats.setId(localite.getId().toString());
            stats.setNom(localite.getNom());
            stats.setCommune(null); // Pas de relation commune dans l'entité Localite
            stats.setProvince(null); // Pas de relation province dans l'entité Localite
            stats.setNombreAdherents(countAdherentsByLocalite(localite.getId()));
            stats.setNombrePersonnesACharge(countPersonnesAChargeByLocalite(localite.getId()));
            return stats;
        }).collect(Collectors.toList());

        geo.setLocalites(localitesStats);
        return geo;
    }

    private StatistiquesFinancieres buildStatistiquesFinancieres(UUID mutuelleId, Mutuelle mutuelle) {
        StatistiquesFinancieres finances = new StatistiquesFinancieres();

        // Total adhésions encaissées (somme des montants d'adhésion de tous les
        // adhérents)
        BigDecimal totalAdhesions = sumMontantAdhesions(mutuelleId);
        finances.setTotalAdhesionsEncaissees(totalAdhesions != null ? totalAdhesions : BigDecimal.ZERO);

        // Total cotisations encaissées
        BigDecimal totalCotisations = sumMontantCotisations(mutuelleId);
        finances.setTotalCotisationsEncaissees(totalCotisations != null ? totalCotisations : BigDecimal.ZERO);

        // Montant total
        finances.setMontantTotalEncaisse(
                finances.getTotalAdhesionsEncaissees().add(finances.getTotalCotisationsEncaissees()));

        // Montant cotisation mensuelle attendue
        long adherentsActifs = countAdherentsByStatut(mutuelleId, "ACTIF");
        BigDecimal montantCotisation = mutuelle.getMontantCotisation() != null ? mutuelle.getMontantCotisation()
                : BigDecimal.ZERO;
        finances.setMontantCotisationMensuelleAttendue(
                montantCotisation.multiply(BigDecimal.valueOf(adherentsActifs)));

        return finances;
    }

    private StatistiquesCotisations buildStatistiquesCotisations(UUID mutuelleId) {
        StatistiquesCotisations cotisations = new StatistiquesCotisations();

        // Nombre total de cotisations
        cotisations.setNombreTotalCotisations(cotisationRepository.countByMutuelleId(mutuelleId));

        // Cotisations en règle / en retard (basé sur la période d'observation)
        LocalDate now = LocalDate.now();
        cotisations.setCotisationsEnRegle(countCotisationsEnRegle(mutuelleId, now));
        cotisations
                .setCotisationsEnRetard(cotisations.getNombreTotalCotisations() - cotisations.getCotisationsEnRegle());

        // Évolution des cotisations (12 derniers mois)
        cotisations.setEvolutionCotisations(buildEvolutionCotisations(mutuelleId));

        return cotisations;
    }

    private List<StatistiquesCotisations.CotisationMensuelle> buildEvolutionCotisations(UUID mutuelleId) {
        List<StatistiquesCotisations.CotisationMensuelle> evolution = new ArrayList<>();
        YearMonth now = YearMonth.now();

        for (int i = 11; i >= 0; i--) {
            YearMonth mois = now.minusMonths(i);
            LocalDate debut = mois.atDay(1);
            LocalDate fin = mois.atEndOfMonth();

            StatistiquesCotisations.CotisationMensuelle cotMens = new StatistiquesCotisations.CotisationMensuelle();
            cotMens.setMois(mois.format(DateTimeFormatter.ofPattern("yyyy-MM")));
            cotMens.setNombreCotisations(countCotisationsCreatedBetween(mutuelleId, debut, fin));
            cotMens.setMontantTotal(sumCotisationsMontantBetween(mutuelleId, debut, fin));

            evolution.add(cotMens);
        }

        return evolution;
    }

    private StatistiquesSante buildStatistiquesSante(UUID mutuelleId) {
        StatistiquesSante sante = new StatistiquesSante();

        // Nombre de conventions
        sante.setNombreConventions(conventionRepository.countByMutuelleIdAndDeletedAtIsNull(mutuelleId));

        // Nombre de centres de santé conventionnés
        sante.setNombreCentresSante(conventionRepository.countDistinctCentresSanteByMutuelleId(mutuelleId));

        // Nombre d'actes médicaux
        sante.setNombreActesMedicaux(acteMedicalRepository.countByMutuelleId(mutuelleId));

        // Nombre de bordereaux
        sante.setNombreBordereaux(bordereauRepository.countByMutuelleId(mutuelleId));

        // Montant total des actes
        BigDecimal montantActes = acteMedicalRepository.sumMontantByMutuelleId(mutuelleId);
        sante.setMontantTotalActes(montantActes != null ? montantActes : BigDecimal.ZERO);

        return sante;
    }

    // Méthodes utilitaires de comptage

    private long countAdherentsByStatut(UUID mutuelleId, String statut) {
        return adherentRepository.count((root, query, cb) -> cb.and(
                cb.equal(root.get("localite").get("mutuelleId"), mutuelleId),
                cb.equal(root.get("statut"), statut),
                cb.isNull(root.get("deletedAt"))));
    }

    private long countPersonnesAChargeByStatut(UUID mutuelleId, String statut) {
        return personneAChargeRepository.count((root, query, cb) -> cb.and(
                cb.equal(root.get("adherent").get("localite").get("mutuelleId"), mutuelleId),
                cb.equal(root.get("statut"), statut),
                cb.isNull(root.get("deletedAt"))));
    }

    private long countAdherentsBySysteme(UUID systemeId) {
        return adherentRepository.count((root, query, cb) -> cb.and(
                cb.equal(root.get("systemeAdhesionId"), systemeId),
                cb.isNull(root.get("deletedAt"))));
    }

    private long countPersonnesAChargeBySysteme(UUID systemeId) {
        // Personnes à charge liées aux adhérents de ce système
        return personneAChargeRepository.count((root, query, cb) -> cb.and(
                cb.equal(root.get("adherent").get("systemeAdhesionId"), systemeId),
                cb.isNull(root.get("deletedAt"))));
    }

    private long countAdherentsCreatedBetween(UUID mutuelleId, LocalDate debut, LocalDate fin) {
        return adherentRepository.count((root, query, cb) -> cb.and(
                cb.equal(root.get("localite").get("mutuelleId"), mutuelleId),
                cb.between(root.get("dateAdhesion"), debut, fin),
                cb.isNull(root.get("deletedAt"))));
    }

    private long countPersonnesAChargeCreatedBetween(UUID mutuelleId, LocalDate debut, LocalDate fin) {
        return personneAChargeRepository.count((root, query, cb) -> cb.and(
                cb.equal(root.get("adherent").get("localite").get("mutuelleId"), mutuelleId),
                cb.between(root.get("dateAdhesion"), debut, fin),
                cb.isNull(root.get("deletedAt"))));
    }

    private long countAdherentsByLocalite(UUID localiteId) {
        return adherentRepository.count((root, query, cb) -> cb.and(
                cb.equal(root.get("localite").get("id"), localiteId),
                cb.isNull(root.get("deletedAt"))));
    }

    private long countPersonnesAChargeByLocalite(UUID localiteId) {
        return personneAChargeRepository.count((root, query, cb) -> cb.and(
                cb.equal(root.get("adherent").get("localite").get("id"), localiteId),
                cb.isNull(root.get("deletedAt"))));
    }

    private BigDecimal sumMontantAdhesions(UUID mutuelleId) {
        // Somme basée sur les adhésions payées
        List<Adherent> adherents = adherentRepository.findAll((root, query, cb) -> cb.and(
                cb.equal(root.get("localite").get("mutuelleId"), mutuelleId),
                cb.isNull(root.get("deletedAt"))));

        return adherents.stream()
                .map(Adherent::getMontantAdhesion)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumMontantCotisations(UUID mutuelleId) {
        // Utiliser une requête native ou query method dans le repository
        return cotisationRepository.sumMontantPayeByMutuelleId(mutuelleId);
    }

    private long countCotisationsEnRegle(UUID mutuelleId, LocalDate dateRef) {
        // Cotisations dont la période d'observation couvre la date de référence
        return cotisationRepository.countEnRegleByMutuelleId(mutuelleId, dateRef.atStartOfDay());
    }

    private long countCotisationsCreatedBetween(UUID mutuelleId, LocalDate debut, LocalDate fin) {
        return cotisationRepository.countByMutuelleIdAndDateBetween(mutuelleId, debut.atStartOfDay(),
                fin.atTime(23, 59, 59));
    }

    private BigDecimal sumCotisationsMontantBetween(UUID mutuelleId, LocalDate debut, LocalDate fin) {
        BigDecimal sum = cotisationRepository.sumMontantByMutuelleIdAndDateBetween(mutuelleId, debut.atStartOfDay(),
                fin.atTime(23, 59, 59));
        return sum != null ? sum : BigDecimal.ZERO;
    }
}
