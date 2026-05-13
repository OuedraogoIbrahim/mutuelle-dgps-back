package com.example.gestionmutuelles.centre_sante.ActeMedical.Service;

import com.example.gestionmutuelles.Entity.*;
import com.example.gestionmutuelles.Mutuelle.Adherent.Repository.AdherentRepository;
import com.example.gestionmutuelles.Mutuelle.PersonneACharge.Repository.PersonneAChargeRepository;
import com.example.gestionmutuelles.Mutuelle.Convention.Repository.ConventionRepository;
import com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.Repository.InterMutualiteRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.Repository.CotisationRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.service.repository.ServiceRepository;
import com.example.gestionmutuelles.Mutuelle.TypeService.repository.TypeServiceRepository;
import com.example.gestionmutuelles.Mutuelle.Pack.repository.PackRepository;
import com.example.gestionmutuelles.centre_sante.CentreSanteRepository;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.ActeMedical;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.LigneActeMedical;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.LigneActeMedicalInterMutualite;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.ActeMedicalPayeeParBeneficiaire;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.LigneActeMedicalPayeeParBeneficiaire;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutActeMedical;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Repository.ActeMedicalRepository;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Repository.LigneActeMedicalRepository;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Repository.ActeMedicalInterMutualiteRepository;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Repository.LigneActeMedicalInterMutualiteRepository;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Repository.ActeMedicalPayeeParBeneficiaireRepository;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Repository.LigneActeMedicalPayeeParBeneficiaireRepository;
import com.example.gestionmutuelles.centre_sante.ActeMedical.dto.*;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class ActeMedicalService {

        private static final Logger logger = LoggerFactory.getLogger(ActeMedicalService.class);

        private final ActeMedicalRepository acteMedicalRepository;
        private final LigneActeMedicalRepository ligneActeMedicalRepository;
        private final ActeMedicalPayeeParBeneficiaireRepository acteMedicalPayeeParBeneficiaireRepository;
        private final LigneActeMedicalPayeeParBeneficiaireRepository ligneActeMedicalPayeeParBeneficiaireRepository;
        private final AdherentRepository adherentRepository;
        private final PersonneAChargeRepository personneAChargeRepository;
        private final CentreSanteRepository centreSanteRepository;
        private final ConventionRepository conventionRepository;
        private final InterMutualiteRepository interMutualiteRepository;
        private final MutuelleRepository mutuelleRepository;
        private final CotisationRepository cotisationRepository;
        private final ServiceRepository serviceRepository;
        private final TypeServiceRepository typeServiceRepository;
        private final PackRepository packRepository;
        private final ActeMedicalInterMutualiteRepository acteMedicalInterMutualiteRepository;
        private final LigneActeMedicalInterMutualiteRepository ligneActeMedicalInterMutualiteRepository;

        public ActeMedicalService(
                        ActeMedicalRepository acteMedicalRepository,
                        LigneActeMedicalRepository ligneActeMedicalRepository,
                        AdherentRepository adherentRepository,
                        PersonneAChargeRepository personneAChargeRepository,
                        CentreSanteRepository centreSanteRepository,
                        ConventionRepository conventionRepository,
                        InterMutualiteRepository interMutualiteRepository,
                        MutuelleRepository mutuelleRepository,
                        CotisationRepository cotisationRepository,
                        ServiceRepository serviceRepository,
                        TypeServiceRepository typeServiceRepository,
                        PackRepository packRepository,
                        ActeMedicalInterMutualiteRepository acteMedicalInterMutualiteRepository,
                        LigneActeMedicalInterMutualiteRepository ligneActeMedicalInterMutualiteRepository,
                        ActeMedicalPayeeParBeneficiaireRepository acteMedicalPayeeParBeneficiaireRepository,
                        LigneActeMedicalPayeeParBeneficiaireRepository ligneActeMedicalPayeeParBeneficiaireRepository) {
                this.acteMedicalRepository = acteMedicalRepository;
                this.ligneActeMedicalRepository = ligneActeMedicalRepository;
                this.acteMedicalPayeeParBeneficiaireRepository = acteMedicalPayeeParBeneficiaireRepository;
                this.ligneActeMedicalPayeeParBeneficiaireRepository = ligneActeMedicalPayeeParBeneficiaireRepository;
                this.adherentRepository = adherentRepository;
                this.personneAChargeRepository = personneAChargeRepository;
                this.centreSanteRepository = centreSanteRepository;
                this.conventionRepository = conventionRepository;
                this.interMutualiteRepository = interMutualiteRepository;
                this.mutuelleRepository = mutuelleRepository;
                this.cotisationRepository = cotisationRepository;
                this.serviceRepository = serviceRepository;
                this.typeServiceRepository = typeServiceRepository;
                this.packRepository = packRepository;
                this.acteMedicalInterMutualiteRepository = acteMedicalInterMutualiteRepository;
                this.ligneActeMedicalInterMutualiteRepository = ligneActeMedicalInterMutualiteRepository;
        }

        /**
         * Vérifie l'éligibilité d'un bénéficiaire pour les soins
         */
        public EligibiliteResponse verifierEligibilite(EligibiliteRequest request, UUID centreSanteId) {
                // 1. Vérifier si c'est un UUID ou un matricule
                Adherent adherent = null;
                PersonneACharge personneACharge = null;
                Mutuelle mutuelle = null;
                UUID beneficiaireId = null;
                String beneficiaireNom = null;
                String beneficiairePrenom = null;
                String numeroCarteAdherent = null;

                // Essayer d'abord de parser comme UUID
                try {
                        UUID id = UUID.fromString(request.identifiantBeneficiaire());

                        // Chercher d'abord un adhérent par ID
                        adherent = adherentRepository.findActiveById(id).orElse(null);

                        // Si pas trouvé, chercher une personne à charge par ID
                        if (adherent == null) {
                                personneACharge = personneAChargeRepository.findActiveById(id).orElse(null);
                        }
                } catch (IllegalArgumentException e) {
                        // Ce n'est pas un UUID, chercher un adhérent par matricule
                        adherent = adherentRepository.findByMatricule(request.identifiantBeneficiaire()).orElse(null);
                }

                // Si aucun bénéficiaire trouvé
                if (adherent == null && personneACharge == null) {
                        return EligibiliteResponse.nonEligible(
                                        "Aucun bénéficiaire trouvé avec l'identifiant : "
                                                        + request.identifiantBeneficiaire());
                }

                // Traiter le cas adhérent
                if (adherent != null) {
                        beneficiaireId = adherent.getId();
                        beneficiaireNom = adherent.getNom();
                        beneficiairePrenom = adherent.getPrenom();
                        numeroCarteAdherent = adherent.getMatricule();

                        // Vérifier le statut de l'adhérent
                        if (!"ACTIF".equals(adherent.getStatut())) {
                                return EligibiliteResponse.nonEligible(
                                                "L'adhérent n'est pas actif. Statut actuel : " + adherent.getStatut());
                        }

                        // Récupérer la mutuelle de l'adhérent via la localité
                        if (adherent.getLocalite() != null && adherent.getLocalite().getMutuelleId() != null) {
                                mutuelle = mutuelleRepository.findById(adherent.getLocalite().getMutuelleId())
                                                .orElseThrow(() -> new ResourceNotFoundException(
                                                                "Mutuelle non trouvée"));
                        } else {
                                return EligibiliteResponse.nonEligible("L'adhérent n'est rattaché à aucune mutuelle");
                        }
                }
                // Traiter le cas personne à charge
                else {
                        beneficiaireId = personneACharge.getId();
                        beneficiaireNom = personneACharge.getNom();
                        beneficiairePrenom = personneACharge.getPrenom();
                        numeroCarteAdherent = personneACharge.getAdherent() != null
                                        ? personneACharge.getAdherent().getMatricule()
                                                        + "-" + personneACharge.getId().toString().substring(0, 8)
                                        : personneACharge.getId().toString();

                        // Vérifier le statut de la personne à charge
                        if (!"ACTIF".equals(personneACharge.getStatut())) {
                                return EligibiliteResponse.nonEligible(
                                                "Le bénéficiaire n'est pas actif. Statut actuel : "
                                                                + personneACharge.getStatut());
                        }

                        // Récupérer la mutuelle via l'adhérent titulaire
                        if (personneACharge.getAdherent() != null &&
                                        personneACharge.getAdherent().getLocalite() != null &&
                                        personneACharge.getAdherent().getLocalite().getMutuelleId() != null) {
                                mutuelle = mutuelleRepository.findById(
                                                personneACharge.getAdherent().getLocalite().getMutuelleId())
                                                .orElseThrow(() -> new ResourceNotFoundException(
                                                                "Mutuelle non trouvée"));
                        } else {
                                return EligibiliteResponse.nonEligible(
                                                "Le bénéficiaire n'est rattaché à aucune mutuelle via son adhérent titulaire");
                        }
                }

                // 2. Vérifier si la mutuelle a une convention active avec le centre de santé
                CentreSante centreSante = centreSanteRepository.findById(centreSanteId)
                                .orElseThrow(() -> new ResourceNotFoundException("Centre de santé non trouvé"));

                LocalDate aujourdhui = LocalDate.now();
                Convention convention = conventionRepository.findConventionActiveByMutuelleAndCentre(
                                mutuelle.getId(),
                                centreSanteId).orElse(null);

                // Fallback: Si pas de convention classique, chercher via inter-mutuelle
                EligibiliteResponse.MutuelleViaInterMutuelleInfo mutuelleViaInterMutuelle = null;
                BigDecimal tauxViaInterMutuelle = null;

                if (convention == null) {
                        // Chercher les conventions inter-mutuelle de la mutuelle
                        List<InterMutualite> interMutualites = interMutualiteRepository
                                        .findActiveConventionsByMutuelleId(mutuelle.getId());

                        if (!interMutualites.isEmpty()) {
                                // Pour chaque partenaire, vérifier la convention avec le centre
                                BigDecimal maxTaux = BigDecimal.ZERO;
                                Mutuelle mutuelleMeilleurTaux = null;

                                for (InterMutualite inter : interMutualites) {
                                        // Déterminer le partenaire (l'autre mutuelle dans la convention)
                                        Mutuelle mutuellePartenaire = inter.getMutuelle1().getId()
                                                        .equals(mutuelle.getId())
                                                                        ? inter.getMutuelle2()
                                                                        : inter.getMutuelle1();

                                        Convention convPartner = conventionRepository
                                                        .findConventionActiveByMutuelleAndCentre(
                                                                        mutuellePartenaire.getId(),
                                                                        centreSanteId)
                                                        .orElse(null);

                                        if (convPartner != null && convPartner.getTauxCouverture() != null) {
                                                if (convPartner.getTauxCouverture()
                                                                .compareTo(maxTaux) > 0) {
                                                        maxTaux = convPartner.getTauxCouverture();
                                                        mutuelleMeilleurTaux = mutuellePartenaire;
                                                }
                                        }
                                }

                                // Si un partenaire avec convention trouvé
                                if (mutuelleMeilleurTaux != null) {
                                        mutuelleViaInterMutuelle = new EligibiliteResponse.MutuelleViaInterMutuelleInfo(
                                                        mutuelleMeilleurTaux.getId(),
                                                        mutuelleMeilleurTaux.getNom());
                                        tauxViaInterMutuelle = maxTaux;
                                }
                        }

                        // Si toujours pas de convention trouvée
                        if (convention == null && mutuelleViaInterMutuelle == null) {
                                return EligibiliteResponse.nonEligible(
                                                "Aucune convention active entre la mutuelle " + mutuelle.getNom() +
                                                                " et le centre de santé " + centreSante.getNom());
                        }
                }

                // 3. Vérifier que la cotisation est à jour
                boolean cotisationAJour = false;
                if (adherent != null) {
                        cotisationAJour = cotisationRepository.existsCotisationPayeeForAdherent(
                                        adherent.getId(),
                                        aujourdhui.getYear());
                } else if (personneACharge != null) {
                        cotisationAJour = cotisationRepository.existsCotisationPayeeForPersonneACharge(
                                        personneACharge.getId(),
                                        aujourdhui.getYear());
                }

                if (!cotisationAJour) {
                        return EligibiliteResponse.nonEligible(
                                        "La cotisation pour l'année " + aujourdhui.getYear() + " n'est pas à jour");
                }

                // 3.1 Vérifier que la date de début de soins est arrivée
                Cotisation cotisationValide = null;
                if (adherent != null) {
                        cotisationValide = cotisationRepository.findCotisationPayeeForAdherent(adherent.getId(),
                                        aujourdhui.getYear());
                } else if (personneACharge != null) {
                        cotisationValide = cotisationRepository.findCotisationPayeeForPersonneACharge(
                                        personneACharge.getId(), aujourdhui.getYear());
                }

                if (cotisationValide != null && cotisationValide.getDateDebutSoins() != null) {
                        if (cotisationValide.getDateDebutSoins().isAfter(LocalDateTime.now())) {
                                return EligibiliteResponse.nonEligible(
                                                "La date de début de soins n'est pas encore arrivée. Début de soins le : "
                                                                + cotisationValide.getDateDebutSoins());
                        }
                }

                // Créer une variable finale pour utiliser dans les streams
                final Mutuelle finalMutuelle = mutuelle;

                // 4. Récupérer les services standards disponibles pour la mutuelle
                List<com.example.gestionmutuelles.Entity.Service> servicesDisponibles = new ArrayList<>();

                // Récupérer les services standards ACTIFS filtrés
                List<com.example.gestionmutuelles.Entity.Service> servicesStandards = serviceRepository
                                .findAllStandardServicesActive()
                                .stream()
                                .filter(s -> s.getMutuelleId() == null
                                                || s.getMutuelleId().equals(finalMutuelle.getId()))
                                .collect(Collectors.toList());
                servicesDisponibles.addAll(servicesStandards);

                // Si la cotisation est liée à un pack, ajouter les services du pack
                if (cotisationValide != null && !cotisationValide.getEstStandard()
                                && cotisationValide.getPackId() != null) {
                        List<java.util.UUID> serviceIds = packRepository
                                        .findServiceIdsByPackId(cotisationValide.getPackId());
                        for (java.util.UUID serviceId : serviceIds) {
                                serviceRepository
                                                .findActiveByIdAndStatut(serviceId,
                                                                com.example.gestionmutuelles.Enum.StatutMutuelle.ACTIVE)
                                                .ifPresent(servicesDisponibles::add);
                        }
                }

                // Convertir en ServiceInfo et éliminer les doublons par ID
                List<EligibiliteResponse.ServiceInfo> servicesInfo = servicesDisponibles.stream()
                                .distinct()
                                .map(service -> new EligibiliteResponse.ServiceInfo(
                                                service.getId(),
                                                service.getCode(),
                                                service.getLibelle(),
                                                service.getDescription(),
                                                service.getTypeServiceId()))
                                .collect(Collectors.toList());

                // 5. Récupérer les types de services uniques associés aux services disponibles
                List<UUID> typeServiceIds = servicesDisponibles.stream()
                                .map(com.example.gestionmutuelles.Entity.Service::getTypeServiceId)
                                .filter(id -> id != null)
                                .distinct()
                                .collect(Collectors.toList());

                List<EligibiliteResponse.TypeServiceInfo> typesServicesInfo = new ArrayList<>();
                for (UUID typeServiceId : typeServiceIds) {
                        typeServiceRepository.findById(typeServiceId)
                                        .ifPresent(typeService -> typesServicesInfo
                                                        .add(new EligibiliteResponse.TypeServiceInfo(
                                                                        typeService.getId(),
                                                                        typeService.getCode(),
                                                                        typeService.getLibelle())));
                }

                // 6. Bénéficiaire éligible
                if (convention != null) {
                        // Cas classique: convention directe avec la mutuelle
                        return EligibiliteResponse.eligible(
                                        new EligibiliteResponse.BeneficiaireInfo(
                                                        beneficiaireId,
                                                        beneficiaireNom,
                                                        beneficiairePrenom,
                                                        numeroCarteAdherent,
                                                        adherent != null ? "ADHERENT" : "PERSONNE_A_CHARGE",
                                                        true, // actif (déjà vérifié)
                                                        true // aJourCotisation (déjà vérifié)
                                        ),
                                        new EligibiliteResponse.MutuelleInfo(
                                                        mutuelle.getId(),
                                                        mutuelle.getNom(),
                                                        mutuelle.getCode()),
                                        new EligibiliteResponse.ConventionInfo(
                                                        convention.getId(),
                                                        convention.getReference(),
                                                        convention.getDateDebut(),
                                                        convention.getTauxCouverture()),
                                        servicesInfo,
                                        typesServicesInfo);
                } else {
                        // Cas inter-mutuelle: convention via un partenaire
                        return EligibiliteResponse.eligibleViaInterMutuelle(
                                        new EligibiliteResponse.BeneficiaireInfo(
                                                        beneficiaireId,
                                                        beneficiaireNom,
                                                        beneficiairePrenom,
                                                        numeroCarteAdherent,
                                                        adherent != null ? "ADHERENT" : "PERSONNE_A_CHARGE",
                                                        true, // actif (déjà vérifié)
                                                        true // aJourCotisation (déjà vérifié)
                                        ),
                                        new EligibiliteResponse.MutuelleInfo(
                                                        mutuelle.getId(),
                                                        mutuelle.getNom(),
                                                        mutuelle.getCode()),
                                        new EligibiliteResponse.ConventionInfo(
                                                        null, // pas de convention directe
                                                        null,
                                                        null,
                                                        tauxViaInterMutuelle), // taux du partenaire
                                        servicesInfo,
                                        typesServicesInfo,
                                        mutuelleViaInterMutuelle);
                }
        }

        /**
         * Récupère la convention active pour un bénéficiaire et un centre de santé
         */
        public ConventionActiveResponse getConventionActive(UUID beneficiaireId, UUID centreSanteId) {
                // Récupérer le bénéficiaire (adhérent ou personne à charge)
                Adherent adherent = adherentRepository.findById(beneficiaireId).orElse(null);
                PersonneACharge personneACharge = null;
                Mutuelle mutuelle = null;

                if (adherent != null) {
                        if (adherent.getLocalite() != null && adherent.getLocalite().getMutuelleId() != null) {
                                mutuelle = mutuelleRepository.findById(adherent.getLocalite().getMutuelleId())
                                                .orElseThrow(() -> new ResourceNotFoundException(
                                                                "Mutuelle non trouvée"));
                        }
                } else {
                        personneACharge = personneAChargeRepository.findById(beneficiaireId)
                                        .orElseThrow(() -> new ResourceNotFoundException("Bénéficiaire non trouvé"));
                        if (personneACharge.getAdherent() != null &&
                                        personneACharge.getAdherent().getLocalite() != null &&
                                        personneACharge.getAdherent().getLocalite().getMutuelleId() != null) {
                                mutuelle = mutuelleRepository.findById(
                                                personneACharge.getAdherent().getLocalite().getMutuelleId())
                                                .orElseThrow(() -> new ResourceNotFoundException(
                                                                "Mutuelle non trouvée"));
                        }
                }

                if (mutuelle == null) {
                        throw new ResourceNotFoundException("Aucune mutuelle trouvée pour ce bénéficiaire");
                }

                // Récupérer la convention active
                LocalDate aujourdhui = LocalDate.now();
                Convention convention = conventionRepository.findConventionActiveByMutuelleAndCentre(
                                mutuelle.getId(),
                                centreSanteId).orElseThrow(
                                                () -> new ResourceNotFoundException(
                                                                "Aucune convention active trouvée entre la mutuelle et le centre de santé"));

                return new ConventionActiveResponse(
                                convention.getId(),
                                convention.getReference(),
                                convention.getDateDebut(),
                                convention.getTauxCouverture());
        }

        /**
         * Crée un acte médical
         */
        @Transactional
        public ActeMedicalResponse creerActeMedical(ActeMedicalRequest request, UUID centreSanteId) {
                // Vérifier si c'est une création via inter-mutuelle
                if (request.mutuelleViaInterMutuelleId() != null) {
                        return creerActeMedicalInterMutuelle(request, centreSanteId);
                } else {
                        return creerActeMedicalClassique(request, centreSanteId);
                }
        }

        /**
         * Crée un acte médical payé par le bénéficiaire
         */
        @Transactional
        public ActeMedicalResponse creerActeMedicalPayeeParBeneficiaire(ActeMedicalRequest request,
                        UUID centreSanteId) {
                // 1. Vérifier l'éligibilité du bénéficiaire pour obtenir la convention et
                // mutuelle
                EligibiliteRequest eligibiliteRequest = new EligibiliteRequest(request.beneficiaireId().toString(),
                                null);
                EligibiliteResponse eligibilite = verifierEligibilite(eligibiliteRequest, centreSanteId);

                if (!eligibilite.eligible()) {
                        throw new IllegalStateException("Bénéficiaire non éligible : " + eligibilite.message());
                }

                // Vérifier que c'est réellement une convention classique (pas inter-mutuelle)
                if (eligibilite.convention().id() == null) {
                        throw new IllegalStateException(
                                        "Le bénéficiaire n'a pas de convention classique avec sa mutuelle. " +
                                                        "Une convention inter-mutuelle a été détectée.");
                }

                // 2. Récupérer les entités nécessaires
                Adherent adherent = adherentRepository.findById(request.beneficiaireId()).orElse(null);
                PersonneACharge personneACharge = null;

                if (adherent == null) {
                        personneACharge = personneAChargeRepository.findById(request.beneficiaireId())
                                        .orElseThrow(() -> new ResourceNotFoundException("Bénéficiaire non trouvé"));
                }

                CentreSante centreSante = centreSanteRepository.findById(centreSanteId)
                                .orElseThrow(() -> new ResourceNotFoundException("Centre de santé non trouvé"));

                Convention convention = conventionRepository.findById(eligibilite.convention().id())
                                .orElseThrow(() -> new ResourceNotFoundException("Convention non trouvée"));

                Mutuelle mutuelle = mutuelleRepository.findById(eligibilite.mutuelle().id())
                                .orElseThrow(() -> new ResourceNotFoundException("Mutuelle non trouvée"));

                // 3. Créer l'acte médical payé par le bénéficiaire
                ActeMedicalPayeeParBeneficiaire acteMedical = new ActeMedicalPayeeParBeneficiaire();
                acteMedical.setDateActe(request.dateActe());

                // Définir le bénéficiaire (adhérent ou personne à charge)
                if (adherent != null) {
                        acteMedical.setAdherent(adherent);
                } else {
                        acteMedical.setPersonneACharge(personneACharge);
                }

                acteMedical.setCentreSante(centreSante);
                acteMedical.setConvention(convention);
                acteMedical.setMutuelle(mutuelle);
                acteMedical.setEstRembourceMutuelle(false);

                // 4. Créer les lignes d'acte médical
                BigDecimal montantTotal = BigDecimal.ZERO;
                for (LigneActeMedicalRequest ligneRequest : request.lignes()) {
                        LigneActeMedicalPayeeParBeneficiaire ligne = new LigneActeMedicalPayeeParBeneficiaire();
                        ligne.setActeMedicalPayeeParBeneficiaire(acteMedical);
                        ligne.setTypeSoins(ligneRequest.typeSoins());
                        ligne.setServiceSoins(ligneRequest.serviceSoins());
                        ligne.setMontant(ligneRequest.montant());

                        montantTotal = montantTotal.add(ligneRequest.montant());
                        acteMedical.getLignes().add(ligne);
                }

                // 5. Calculer les parts
                acteMedical.setMontantTotal(montantTotal);
                acteMedical.setPartBeneficiaire(montantTotal);
                acteMedical.setPartMutuelle(BigDecimal.ZERO);

                // 6. Sauvegarder
                ActeMedicalPayeeParBeneficiaire savedActe = acteMedicalPayeeParBeneficiaireRepository.save(acteMedical);

                return ActeMedicalResponse.fromEntity(savedActe);
        }

        /**
         * Crée un acte médical classique (convention directe centre ↔ mutuelle)
         */
        private ActeMedicalResponse creerActeMedicalClassique(ActeMedicalRequest request, UUID centreSanteId) {
                // 1. Vérifier l'éligibilité du bénéficiaire
                EligibiliteRequest eligibiliteRequest = new EligibiliteRequest(request.beneficiaireId().toString(),
                                null);
                EligibiliteResponse eligibilite = verifierEligibilite(eligibiliteRequest, centreSanteId);

                if (!eligibilite.eligible()) {
                        throw new IllegalStateException("Bénéficiaire non éligible : " + eligibilite.message());
                }

                // Vérifier que c'est réellement une convention classique (pas inter-mutuelle)
                if (eligibilite.convention().id() == null) {
                        throw new IllegalStateException(
                                        "Le bénéficiaire n'a pas de convention classique avec sa mutuelle. " +
                                                        "Une convention inter-mutuelle a été détectée. Veuillez fournir mutuellePrestaireId dans la requête.");
                }

                // 2. Récupérer les entités nécessaires
                Adherent adherent = adherentRepository.findById(request.beneficiaireId()).orElse(null);
                PersonneACharge personneACharge = null;

                if (adherent == null) {
                        personneACharge = personneAChargeRepository.findById(request.beneficiaireId())
                                        .orElseThrow(() -> new ResourceNotFoundException("Bénéficiaire non trouvé"));
                }

                CentreSante centreSante = centreSanteRepository.findById(centreSanteId)
                                .orElseThrow(() -> new ResourceNotFoundException("Centre de santé non trouvé"));

                Convention convention = conventionRepository.findById(eligibilite.convention().id())
                                .orElseThrow(() -> new ResourceNotFoundException("Convention non trouvée"));

                Mutuelle mutuelle = mutuelleRepository.findById(eligibilite.mutuelle().id())
                                .orElseThrow(() -> new ResourceNotFoundException("Mutuelle non trouvée"));

                // 3. Créer l'acte médical
                ActeMedical acteMedical = new ActeMedical();
                acteMedical.setDateActe(request.dateActe());

                // Définir le bénéficiaire (adhérent ou personne à charge)
                if (adherent != null) {
                        acteMedical.setAdherent(adherent);
                } else {
                        acteMedical.setPersonneACharge(personneACharge);
                }

                acteMedical.setCentreSante(centreSante);
                acteMedical.setConvention(convention);
                acteMedical.setMutuelle(mutuelle);
                acteMedical.setStatut(StatutActeMedical.EN_ATTENTE);

                // 4. Créer les lignes d'acte médical et calculer les montants
                BigDecimal montantTotal = BigDecimal.ZERO;

                for (LigneActeMedicalRequest ligneRequest : request.lignes()) {
                        LigneActeMedical ligne = new LigneActeMedical();
                        ligne.setActeMedical(acteMedical);
                        ligne.setTypeSoins(ligneRequest.typeSoins());
                        ligne.setServiceSoins(ligneRequest.serviceSoins());
                        ligne.setMontant(ligneRequest.montant());

                        acteMedical.addLigne(ligne);
                        montantTotal = montantTotal.add(ligneRequest.montant());
                }

                // 5. Calculer la répartition des coûts
                acteMedical.setMontantTotal(montantTotal);

                BigDecimal tauxCouverture = convention.getTauxCouverture();
                BigDecimal partMutuelle = montantTotal
                                .multiply(tauxCouverture)
                                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                BigDecimal partBeneficiaire = montantTotal.subtract(partMutuelle);

                acteMedical.setPartMutuelle(partMutuelle);
                acteMedical.setPartBeneficiaire(partBeneficiaire);

                // 6. Sauvegarder
                ActeMedical savedActe = acteMedicalRepository.save(acteMedical);
                logger.info("✅ Acte classique créé avec succès - ID: {}", savedActe.getId());

                return ActeMedicalResponse.fromEntity(savedActe);
        }

        /**
         * Crée un acte médical via inter-mutuelle:
         * - ActeMedicalInterMutualite (remboursement)
         * - ActeMedical classique (facturation du centre vers mutuelle prestataire)
         */
        private ActeMedicalResponse creerActeMedicalInterMutuelle(ActeMedicalRequest request, UUID centreSanteId) {
                // 1. Récupérer le bénéficiaire et sa mutuelle
                Adherent adherent = adherentRepository.findById(request.beneficiaireId()).orElse(null);
                PersonneACharge personneACharge = null;

                if (adherent == null) {
                        personneACharge = personneAChargeRepository.findById(request.beneficiaireId())
                                        .orElseThrow(() -> new ResourceNotFoundException("Bénéficiaire non trouvé"));
                }

                // Récupérer la mutuelle du bénéficiaire
                UUID mutuelleBeneficiaireId = null;
                if (adherent != null) {
                        mutuelleBeneficiaireId = adherent.getLocalite().getMutuelleId();
                } else if (personneACharge != null && personneACharge.getAdherent() != null) {
                        mutuelleBeneficiaireId = personneACharge.getAdherent().getLocalite().getMutuelleId();
                }

                if (mutuelleBeneficiaireId == null) {
                        throw new ResourceNotFoundException("Mutuelle bénéficiaire non trouvée");
                }

                Mutuelle mutuelleBeneficiaire = mutuelleRepository.findById(mutuelleBeneficiaireId)
                                .orElseThrow(() -> new ResourceNotFoundException("Mutuelle bénéficiaire non trouvée"));

                // 2. Récupérer la mutuelle prestataire (celle de l'inter-mutuelle)
                Mutuelle mutuellePrestataire = mutuelleRepository.findById(request.mutuelleViaInterMutuelleId())
                                .orElseThrow(() -> new ResourceNotFoundException("Mutuelle prestataire non trouvée"));

                // 3. Récupérer la convention inter-mutuelle
                InterMutualite interMutualite = interMutualiteRepository
                                .findByMutuellePairAndStatut(mutuelleBeneficiaire.getId(),
                                                mutuellePrestataire.getId(),
                                                com.example.gestionmutuelles.Enum.StatutConvention.ACTIVE)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Convention inter-mutuelle non trouvée"));

                // 4. Récupérer le centre de santé
                CentreSante centreSante = centreSanteRepository.findById(centreSanteId)
                                .orElseThrow(() -> new ResourceNotFoundException("Centre de santé non trouvé"));

                // 5. Récupérer la convention entre la mutuelle prestataire et le centre
                Convention conventionNormale = conventionRepository
                                .findConventionActiveByMutuelleAndCentre(mutuellePrestataire.getId(), centreSanteId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Convention entre la mutuelle prestataire et le centre non trouvée"));

                // 6. Créer l'acte médical inter-mutuelle
                ActeMedicalInterMutualite acteMedicalInterMutualite = new ActeMedicalInterMutualite();
                acteMedicalInterMutualite.setDateActe(request.dateActe());
                acteMedicalInterMutualite.setBeneficiaireId(request.beneficiaireId());
                acteMedicalInterMutualite.setMutuelleBeneficiaire(mutuelleBeneficiaire);
                acteMedicalInterMutualite.setMutuellePrestataire(mutuellePrestataire);
                acteMedicalInterMutualite.setCentreSante(centreSante);
                acteMedicalInterMutualite.setConvention(interMutualite);
                acteMedicalInterMutualite.setStatut(StatutActeMedical.EN_ATTENTE);

                // 7. Créer les lignes d'acte inter-mutuelle et calculer le montant total
                BigDecimal montantTotal = BigDecimal.ZERO;
                for (LigneActeMedicalRequest ligneRequest : request.lignes()) {
                        LigneActeMedicalInterMutualite ligne = new LigneActeMedicalInterMutualite();
                        ligne.setActeMedicalInterMutualite(acteMedicalInterMutualite);
                        ligne.setTypeSoins(ligneRequest.typeSoins());
                        ligne.setServiceSoins(ligneRequest.serviceSoins());
                        ligne.setMontant(ligneRequest.montant());

                        acteMedicalInterMutualite.addLigne(ligne);
                        montantTotal = montantTotal.add(ligneRequest.montant());
                }
                acteMedicalInterMutualite.setMontant(montantTotal);

                // 8. Calculer la répartition des coûts (taux de la convention prestataire ↔
                // centre)
                BigDecimal tauxCouverture = conventionNormale.getTauxCouverture();
                BigDecimal partMutuelle = montantTotal
                                .multiply(tauxCouverture)
                                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                BigDecimal partBeneficiaire = montantTotal.subtract(partMutuelle);

                acteMedicalInterMutualite.setPartMutuelle(partMutuelle);
                acteMedicalInterMutualite.setPartBeneficiaire(partBeneficiaire);

                // 9. Sauvegarder l'acte inter-mutuelle
                ActeMedicalInterMutualite savedActeInterMutuelle = acteMedicalInterMutualiteRepository
                                .save(acteMedicalInterMutualite);
                logger.info("✅ Acte inter-mutuelle créé avec succès - ID: {}", savedActeInterMutuelle.getId());

                // 10. CRÉER AUSSI l'acte classique pour la facturation du centre vers la
                // mutuelle prestataire
                try {
                        ActeMedical acteNormal = new ActeMedical();
                        acteNormal.setDateActe(request.dateActe());
                        acteNormal.setAdherent(adherent);
                        acteNormal.setPersonneACharge(personneACharge);
                        acteNormal.setMutuelle(mutuellePrestataire); // Lié à la mutuelle prestataire pour la
                                                                     // facturation
                        acteNormal.setCentreSante(centreSante);
                        acteNormal.setConvention(conventionNormale); // Convention prestataire ↔ centre
                        acteNormal.setStatut(StatutActeMedical.EN_ATTENTE);
                        acteNormal.setMontantTotal(montantTotal);
                        acteNormal.setPartMutuelle(partMutuelle);
                        acteNormal.setPartBeneficiaire(partBeneficiaire);

                        // Créer les lignes d'acte classique
                        for (LigneActeMedicalRequest ligneRequest : request.lignes()) {
                                LigneActeMedical ligneNormale = new LigneActeMedical();
                                ligneNormale.setActeMedical(acteNormal);
                                ligneNormale.setTypeSoins(ligneRequest.typeSoins());
                                ligneNormale.setServiceSoins(ligneRequest.serviceSoins());
                                ligneNormale.setMontant(ligneRequest.montant());
                                acteNormal.addLigne(ligneNormale);
                        }

                        ActeMedical savedActeNormal = acteMedicalRepository.save(acteNormal);
                        logger.info("✅ Acte classique créé avec succès - ID: {} (pour facturation du centre vers mutuelle prestataire)",
                                        savedActeNormal.getId());
                } catch (Exception e) {
                        logger.error("❌ ERREUR lors de la création de l'acte classique: {}", e.getMessage(), e);
                        throw new RuntimeException("Erreur lors de la création de l'acte classique pour la facturation",
                                        e);
                }

                // 11. Retourner la réponse (basée sur l'acte inter-mutuelle)
                return ActeMedicalResponse.fromInterMutuelleEntity(savedActeInterMutuelle);
        }

        /**
         * Liste les actes médicaux d'un centre de santé avec filtres optionnels
         */
        public Page<ActeMedicalResponse> getActesMedicaux(
                        UUID centreSanteId,
                        UUID mutuelleId,
                        StatutActeMedical statut,
                        LocalDate dateDebut,
                        LocalDate dateFin,
                        Pageable pageable) {
                return acteMedicalRepository.findByCentreSanteIdWithFilters(
                                centreSanteId, mutuelleId, statut, dateDebut, dateFin, pageable)
                                .map(ActeMedicalResponse::fromEntity);
        }

        /**
         * Récupère la liste des mutuelles ayant une convention active avec le centre de
         * santé
         */
        public Page<MutuelleConventionResponse> getMutuellesAvecConventions(UUID centreSanteId, Pageable pageable) {
                CentreSante centreSante = centreSanteRepository.findById(centreSanteId)
                                .orElseThrow(() -> new ResourceNotFoundException("Centre de santé non trouvé"));

                return conventionRepository.findConventionsActivesByCentreSante(centreSanteId, pageable)
                                .map(convention -> new MutuelleConventionResponse(
                                                convention.getMutuelle().getId(),
                                                convention.getMutuelle().getNom()));
        }

        /**
         * Récupère un acte médical par son ID
         */
        public ActeMedicalResponse getActeMedical(UUID acteMedicalId) {
                ActeMedical acteMedical = acteMedicalRepository.findById(acteMedicalId)
                                .orElseThrow(() -> new ResourceNotFoundException("Acte médical non trouvé"));

                return ActeMedicalResponse.fromEntity(acteMedical);
        }

        /**
         * Liste les actes médicaux payés par bénéficiaires d'un centre de santé
         * avec filtres optionnels et calcul du montant total perçu
         */
        public ActeMedicalPayeeParBeneficiaireResponse getActesPayeesParBeneficiaires(
                        UUID centreSanteId,
                        UUID mutuelleId,
                        LocalDate dateDebut,
                        LocalDate dateFin,
                        Pageable pageable) {
                Page<ActeMedicalPayeeParBeneficiaire> page = acteMedicalPayeeParBeneficiaireRepository
                                .findByCentreSanteIdWithFilters(
                                                centreSanteId, mutuelleId, dateDebut, dateFin, pageable);

                // Calculer la somme totale de tous les actes avec les mêmes critères
                List<ActeMedicalPayeeParBeneficiaire> tousLesActes = acteMedicalPayeeParBeneficiaireRepository
                                .findByCentreSanteIdWithoutPagination(
                                                centreSanteId, mutuelleId, dateDebut, dateFin);

                BigDecimal montantTotalPercu = tousLesActes.stream()
                                .map(ActeMedicalPayeeParBeneficiaire::getMontantTotal)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                Page<ActeMedicalResponse> pageResponse = page.map(ActeMedicalResponse::fromEntity);

                return new ActeMedicalPayeeParBeneficiaireResponse(montantTotalPercu, pageResponse);
        }

        /**
         * Récupère un acte médical payé par bénéficiaire par son ID
         * avec vérification du centre de santé
         */
        public ActeMedicalResponse getActePayeeParBeneficiaire(UUID acteMedicalId, UUID centreSanteId) {
                ActeMedicalPayeeParBeneficiaire acteMedical = acteMedicalPayeeParBeneficiaireRepository
                                .findById(acteMedicalId)
                                .orElseThrow(() -> new ResourceNotFoundException("Acte médical non trouvé"));

                // Vérifier que l'acte appartient bien au centre de santé
                if (!acteMedical.getCentreSante().getId().equals(centreSanteId)) {
                        throw new ResourceNotFoundException("Acte médical non trouvé pour ce centre de santé");
                }

                return ActeMedicalResponse.fromEntity(acteMedical);
        }
}