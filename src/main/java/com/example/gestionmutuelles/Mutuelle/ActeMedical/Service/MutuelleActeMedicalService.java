package com.example.gestionmutuelles.Mutuelle.ActeMedical.Service;

import com.example.gestionmutuelles.Entity.*;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.Repository.CotisationRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.service.repository.ServiceRepository;
import com.example.gestionmutuelles.Mutuelle.Adherent.Repository.AdherentRepository;
import com.example.gestionmutuelles.Mutuelle.Convention.Repository.ConventionRepository;
import com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.Repository.InterMutualiteRepository;
import com.example.gestionmutuelles.Mutuelle.Pack.repository.PackRepository;
import com.example.gestionmutuelles.Mutuelle.PersonneACharge.Repository.PersonneAChargeRepository;
import com.example.gestionmutuelles.Mutuelle.TypeService.repository.TypeServiceRepository;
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
import com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutActeMedical;
import com.example.gestionmutuelles.Enum.StatutActeInterMutualite;
import com.example.gestionmutuelles.centre_sante.CentreSanteRepository;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service pour la gestion des actes médicaux par les mutuelles
 * Réutilise la logique du service côté centre, mais avec mutuelleId au lieu de
 * centreSanteId
 */
@Service
public class MutuelleActeMedicalService {

        private static final Logger logger = LoggerFactory.getLogger(MutuelleActeMedicalService.class);

        private final ActeMedicalRepository acteMedicalRepository;
        private final LigneActeMedicalRepository ligneActeMedicalRepository;
        private final ActeMedicalInterMutualiteRepository acteMedicalInterMutualiteRepository;
        private final LigneActeMedicalInterMutualiteRepository ligneActeMedicalInterMutualiteRepository;
        private final ActeMedicalPayeeParBeneficiaireRepository acteMedicalPayeeParBeneficiaireRepository;
        private final LigneActeMedicalPayeeParBeneficiaireRepository ligneActeMedicalPayeeParBeneficiaireRepository;
        private final AdherentRepository adherentRepository;
        private final PersonneAChargeRepository personneAChargeRepository;
        private final CentreSanteRepository centreSanteRepository;
        private final ConventionRepository conventionRepository;
        private final MutuelleRepository mutuelleRepository;
        private final CotisationRepository cotisationRepository;
        private final ServiceRepository serviceRepository;
        private final TypeServiceRepository typeServiceRepository;
        private final PackRepository packRepository;
        private final InterMutualiteRepository interMutualiteRepository;

        public MutuelleActeMedicalService(
                        ActeMedicalRepository acteMedicalRepository,
                        LigneActeMedicalRepository ligneActeMedicalRepository,
                        ActeMedicalInterMutualiteRepository acteMedicalInterMutualiteRepository,
                        LigneActeMedicalInterMutualiteRepository ligneActeMedicalInterMutualiteRepository,
                        ActeMedicalPayeeParBeneficiaireRepository acteMedicalPayeeParBeneficiaireRepository,
                        LigneActeMedicalPayeeParBeneficiaireRepository ligneActeMedicalPayeeParBeneficiaireRepository,
                        AdherentRepository adherentRepository,
                        PersonneAChargeRepository personneAChargeRepository,
                        CentreSanteRepository centreSanteRepository,
                        ConventionRepository conventionRepository,
                        MutuelleRepository mutuelleRepository,
                        CotisationRepository cotisationRepository,
                        ServiceRepository serviceRepository,
                        TypeServiceRepository typeServiceRepository,
                        PackRepository packRepository,
                        InterMutualiteRepository interMutualiteRepository) {
                this.acteMedicalRepository = acteMedicalRepository;
                this.ligneActeMedicalRepository = ligneActeMedicalRepository;
                this.acteMedicalInterMutualiteRepository = acteMedicalInterMutualiteRepository;
                this.ligneActeMedicalInterMutualiteRepository = ligneActeMedicalInterMutualiteRepository;
                this.acteMedicalPayeeParBeneficiaireRepository = acteMedicalPayeeParBeneficiaireRepository;
                this.ligneActeMedicalPayeeParBeneficiaireRepository = ligneActeMedicalPayeeParBeneficiaireRepository;
                this.adherentRepository = adherentRepository;
                this.personneAChargeRepository = personneAChargeRepository;
                this.centreSanteRepository = centreSanteRepository;
                this.conventionRepository = conventionRepository;
                this.mutuelleRepository = mutuelleRepository;
                this.cotisationRepository = cotisationRepository;
                this.serviceRepository = serviceRepository;
                this.typeServiceRepository = typeServiceRepository;
                this.packRepository = packRepository;
                this.interMutualiteRepository = interMutualiteRepository;
        }

        /**
         * Récupère l'ID de la mutuelle du user authentifié
         */
        private UUID getCurrentMutuelleId() {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                User user = (User) authentication.getPrincipal();
                if (user.getMutuelleId() == null) {
                        throw new RuntimeException("Aucune mutuelle associée à ce compte");
                }
                return user.getMutuelleId();
        }

        /**
         * Crée un acte médical payé entièrement par le bénéficiaire
         * (ne sera pas remboursé par la mutuelle)
         */
        @Transactional
        public ActeMedicalResponse creerActeMedicalPayeeParBeneficiaire(ActeMedicalRequest request, UUID centreSanteId,
                        UUID mutuelleId) {
                // 1. Récupérer les entités nécessaires
                Adherent adherent = adherentRepository.findById(request.beneficiaireId()).orElse(null);
                PersonneACharge personneACharge = null;

                if (adherent == null) {
                        personneACharge = personneAChargeRepository.findById(request.beneficiaireId())
                                        .orElseThrow(() -> new ResourceNotFoundException("Bénéficiaire non trouvé"));
                }

                CentreSante centreSante = centreSanteRepository.findById(centreSanteId)
                                .orElseThrow(() -> new ResourceNotFoundException("Centre de santé non trouvé"));

                Convention convention = conventionRepository
                                .findConventionActiveByMutuelleAndCentre(mutuelleId, centreSanteId)
                                .orElseThrow(() -> new ResourceNotFoundException("Convention non trouvée"));

                Mutuelle mutuelle = mutuelleRepository.findById(mutuelleId)
                                .orElseThrow(() -> new ResourceNotFoundException("Mutuelle non trouvée"));

                // 2. Créer l'acte médical payé par le bénéficiaire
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

                // 3. Créer les lignes d'acte médical et calculer les montants
                BigDecimal montantTotal = BigDecimal.ZERO;

                for (LigneActeMedicalRequest ligneRequest : request.lignes()) {
                        LigneActeMedicalPayeeParBeneficiaire ligne = new LigneActeMedicalPayeeParBeneficiaire();
                        ligne.setActeMedicalPayeeParBeneficiaire(acteMedical);
                        ligne.setTypeSoins(ligneRequest.typeSoins());
                        ligne.setServiceSoins(ligneRequest.serviceSoins());
                        ligne.setMontant(ligneRequest.montant());

                        acteMedical.getLignes().add(ligne);
                        montantTotal = montantTotal.add(ligneRequest.montant());
                }

                // 4. Définir les montants
                acteMedical.setMontantTotal(montantTotal);
                acteMedical.setPartBeneficiaire(montantTotal); // Bénéficiaire paie tout
                acteMedical.setPartMutuelle(BigDecimal.ZERO); // Mutuelle ne paie rien

                // 5. Sauvegarder
                ActeMedicalPayeeParBeneficiaire savedActe = acteMedicalPayeeParBeneficiaireRepository.save(acteMedical);

                return ActeMedicalResponse.fromEntity(savedActe);
        }

        /**
         * Vérifie l'éligibilité d'un bénéficiaire pour les soins
         * Version mutuelle : vérifie que le bénéficiaire appartient bien à la mutuelle
         */
        public EligibiliteResponse verifierEligibilite(EligibiliteRequest request, UUID centreSanteId) {
                UUID mutuelleId = getCurrentMutuelleId();
                // Si mutuellePrestaireId fournie, l'utiliser pour la convention. Sinon utiliser
                // mutuelleId
                UUID mutuellePrestaireId = request.mutuellePrestaireId() != null ? request.mutuellePrestaireId()
                                : mutuelleId;
                return verifierEligibiliteInternal(request, centreSanteId, mutuelleId, mutuellePrestaireId);
        }

        public EligibiliteResponse verifierEligibilite(EligibiliteRequest request, UUID centreSanteId,
                        UUID mutuelleId) {
                // Si mutuellePrestaireId fournie, l'utiliser pour la convention. Sinon utiliser
                // mutuelleId
                UUID mutuellePrestaireId = request.mutuellePrestaireId() != null ? request.mutuellePrestaireId()
                                : mutuelleId;
                return verifierEligibiliteInternal(request, centreSanteId, mutuelleId, mutuellePrestaireId);
        }

        private EligibiliteResponse verifierEligibiliteInternal(EligibiliteRequest request, UUID centreSanteId,
                        UUID mutuelleId, UUID mutuellePrestaireId) {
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

                        // Vérifier que le bénéficiaire appartient bien à la mutuelle connectée
                        if (!mutuelle.getId().equals(mutuelleId)) {
                                return EligibiliteResponse.nonEligible(
                                                "Le bénéficiaire n'appartient pas à votre mutuelle");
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

                        // Vérifier que le bénéficiaire appartient bien à la mutuelle connectée
                        if (!mutuelle.getId().equals(mutuelleId)) {
                                return EligibiliteResponse.nonEligible(
                                                "Le bénéficiaire n'appartient pas à votre mutuelle");
                        }
                }

                // 2. Vérifier les conventions actives avec le centre
                CentreSante centreSante = centreSanteRepository.findById(centreSanteId)
                                .orElseThrow(() -> new ResourceNotFoundException("Centre de santé non trouvé"));

                LocalDate aujourdhui = LocalDate.now();
                Convention convention = null;

                // Cas inter-mutuelle: vérifier que le centre appartient à une mutuelle
                // prestataire
                if (request.mutuellePrestaireId() != null) {
                        // 1. Vérifier qu'il existe une convention intermutuelle active
                        if (!interMutualiteRepository.existsActiveConvention(mutuelleId,
                                        request.mutuellePrestaireId())) {
                                return EligibiliteResponse.nonEligible(
                                                "Aucune convention inter-mutuelle active entre votre mutuelle et la mutuelle prestataire");
                        }

                        // 2. Vérifier que le centre a une convention active avec la mutuelle
                        // prestataire
                        convention = conventionRepository.findConventionActiveByMutuelleAndCentre(
                                        request.mutuellePrestaireId(),
                                        centreSanteId).orElse(null);

                        if (convention == null) {
                                return EligibiliteResponse.nonEligible(
                                                "Aucune convention active entre la mutuelle partenaire et le centre de santé "
                                                                + centreSante.getNom());
                        }
                } else {
                        // Cas normal: vérifier que la mutuelle de l'user a une convention avec le
                        // centre
                        convention = conventionRepository.findConventionActiveByMutuelleAndCentre(
                                        mutuelleId,
                                        centreSanteId).orElse(null);

                        if (convention == null) {
                                return EligibiliteResponse.nonEligible(
                                                "Aucune convention active entre votre mutuelle et le centre de santé "
                                                                + centreSante.getNom());
                        }
                }

                // 3. Vérifier que la cotisation est à jour ET que la date de début de soins est
                // déjà arrivée
                boolean cotisationAJour = false;
                Cotisation cotisationValide = null;

                if (adherent != null) {
                        cotisationAJour = cotisationRepository.existsCotisationPayeeForAdherent(
                                        adherent.getId(),
                                        aujourdhui.getYear());
                        // Récupérer la cotisation pour vérifier la date de début de soins
                        if (cotisationAJour) {
                                cotisationValide = cotisationRepository.findCotisationPayeeForAdherent(
                                                adherent.getId(),
                                                aujourdhui.getYear());
                        }
                } else if (personneACharge != null) {
                        cotisationAJour = cotisationRepository.existsCotisationPayeeForPersonneACharge(
                                        personneACharge.getId(),
                                        aujourdhui.getYear());
                        // Récupérer la cotisation pour vérifier la date de début de soins
                        if (cotisationAJour) {
                                cotisationValide = cotisationRepository.findCotisationPayeeForPersonneACharge(
                                                personneACharge.getId(),
                                                aujourdhui.getYear());
                        }
                }

                if (!cotisationAJour) {
                        return EligibiliteResponse.nonEligible(
                                        "La cotisation pour l'année " + aujourdhui.getYear() + " n'est pas à jour");
                }

                // Vérifier que la date de début de soins est déjà arrivée
                if (cotisationValide != null && cotisationValide.getDateDebutSoins() != null) {
                        if (cotisationValide.getDateDebutSoins().isAfter(LocalDateTime.now())) {
                                return EligibiliteResponse.nonEligible(
                                                "La date de début de soins n'est pas encore arrivée. Début de soins le : "
                                                                + cotisationValide.getDateDebutSoins());
                        }
                }

                // 4. Récupérer les services en fonction du type de cotisation
                List<com.example.gestionmutuelles.Entity.Service> servicesDisponibles = new ArrayList<>();

                // Récupérer les services standards GLOBAUX (mutuelle_id IS NULL)
                // OU les services qui appartiennent à la mutuelle actuelle avec est_standard =
                // true
                // Filtrés par statut ACTIVE et deleted_at IS NULL
                List<com.example.gestionmutuelles.Entity.Service> servicesStandards = serviceRepository
                                .findAllStandardServicesActive()
                                .stream()
                                .filter(s -> s.getMutuelleId() == null || s.getMutuelleId().equals(mutuelleId))
                                .collect(Collectors.toList());
                servicesDisponibles.addAll(servicesStandards);

                // Si la cotisation est liée à un pack, ajouter les services du pack
                if (!cotisationValide.getEstStandard() && cotisationValide.getPackId() != null) {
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

                System.out.println("📤 Services envoyés au front: " + servicesInfo.size());
                servicesInfo.forEach(s -> System.out.println("  - " + s.libelle() + " (ID: " + s.id() + ")"));
                System.out.println("📤 Types de services envoyés: " + typesServicesInfo.size());

                // 6. Bénéficiaire éligible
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
         * Crée un acte médical (version mutuelle avec verification de la mutuelle)
         */
        @Transactional
        public ActeMedicalResponse creerActeMedical(ActeMedicalRequest request, UUID centreSanteId, UUID mutuelleId) {
                // Vérifier si c'est une demande inter-mutuelle
                if (request.mutuellePrestaireId() != null) {
                        return creerActeMedicalInterMutuelle(request, centreSanteId, mutuelleId);
                } else {
                        return creerActeMedicalNormal(request, centreSanteId, mutuelleId);
                }
        }

        /**
         * Enregistre un acte médical normal (dans la table ActeMedical)
         */
        @Transactional
        private ActeMedicalResponse creerActeMedicalNormal(ActeMedicalRequest request, UUID centreSanteId,
                        UUID mutuelleId) {
                // 1. Vérifier l'éligibilité du bénéficiaire
                EligibiliteRequest eligibiliteRequest = new EligibiliteRequest(
                                request.beneficiaireId().toString(),
                                null);
                EligibiliteResponse eligibilite = verifierEligibilite(eligibiliteRequest, centreSanteId, mutuelleId);

                if (!eligibilite.eligible()) {
                        throw new IllegalStateException("Bénéficiaire non éligible : " + eligibilite.message());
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

                return ActeMedicalResponse.fromEntity(savedActe);
        }

        /**
         * Enregistre un acte médical inter-mutuelle (dans la table
         * ActeMedicalInterMutualite)
         */
        @Transactional
        private ActeMedicalResponse creerActeMedicalInterMutuelle(ActeMedicalRequest request, UUID centreSanteId,
                        UUID mutuelleId) {
                // 1. Vérifier l'éligibilité du bénéficiaire (inter-mutuelle)
                EligibiliteRequest eligibiliteRequest = new EligibiliteRequest(
                                request.beneficiaireId().toString(),
                                request.mutuellePrestaireId());
                EligibiliteResponse eligibilite = verifierEligibilite(eligibiliteRequest, centreSanteId, mutuelleId);

                if (!eligibilite.eligible()) {
                        throw new IllegalStateException("Bénéficiaire non éligible : " + eligibilite.message());
                }

                // 2. Récupérer le bénéficiaire (adhérent ou personne à charge de la mutuelle
                // bénéficiaire)
                Adherent adherent = adherentRepository.findById(request.beneficiaireId()).orElse(null);
                PersonneACharge personneACharge = null;

                if (adherent == null) {
                        personneACharge = personneAChargeRepository.findById(request.beneficiaireId())
                                        .orElseThrow(() -> new ResourceNotFoundException("Bénéficiaire non trouvé"));
                }

                // 3. Récupérer le centre de santé et les mutuelles
                CentreSante centreSante = centreSanteRepository.findById(centreSanteId)
                                .orElseThrow(() -> new ResourceNotFoundException("Centre de santé non trouvé"));

                Mutuelle mutuelleBeneficiaire = mutuelleRepository.findById(mutuelleId)
                                .orElseThrow(() -> new ResourceNotFoundException("Mutuelle bénéficiaire non trouvée"));

                Mutuelle mutuellePrestataire = mutuelleRepository.findById(request.mutuellePrestaireId())
                                .orElseThrow(() -> new ResourceNotFoundException("Mutuelle prestataire non trouvée"));

                // 4. Récupérer la convention inter-mutuelle
                InterMutualite convention = interMutualiteRepository
                                .findByMutuellePairAndStatut(mutuelleId, request.mutuellePrestaireId(),
                                                com.example.gestionmutuelles.Enum.StatutConvention.ACTIVE)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Convention inter-mutuelle non trouvée"));

                // 5. Créer l'acte médical inter-mutuelle
                ActeMedicalInterMutualite acteMedical = new ActeMedicalInterMutualite();
                acteMedical.setDateActe(request.dateActe());
                acteMedical.setBeneficiaireId(request.beneficiaireId());
                acteMedical.setMutuelleBeneficiaire(mutuelleBeneficiaire);
                acteMedical.setMutuellePrestataire(mutuellePrestataire);
                acteMedical.setCentreSante(centreSante);
                acteMedical.setConvention(convention);
                acteMedical.setStatut(StatutActeMedical.EN_ATTENTE);

                // 6. Créer les lignes d'acte médical et calculer le montant total
                BigDecimal montantTotal = BigDecimal.ZERO;
                for (LigneActeMedicalRequest ligneRequest : request.lignes()) {
                        LigneActeMedicalInterMutualite ligne = new LigneActeMedicalInterMutualite();
                        ligne.setActeMedicalInterMutualite(acteMedical);
                        ligne.setTypeSoins(ligneRequest.typeSoins());
                        ligne.setServiceSoins(ligneRequest.serviceSoins());
                        ligne.setMontant(ligneRequest.montant());

                        acteMedical.addLigne(ligne);
                        montantTotal = montantTotal.add(ligneRequest.montant());
                }
                acteMedical.setMontant(montantTotal);

                // 7. Calculer la répartition des coûts (en utilisant le taux de couverture de
                // la convention)
                // Récupérer la convention normale entre la mutuelle prestataire et le centre
                Convention convNormale = conventionRepository.findConventionActiveByMutuelleAndCentre(
                                request.mutuellePrestaireId(), centreSanteId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Convention entre la mutuelle prestataire et le centre non trouvée"));

                BigDecimal tauxCouverture = convNormale.getTauxCouverture();
                BigDecimal partMutuelle = montantTotal
                                .multiply(tauxCouverture)
                                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                BigDecimal partBeneficiaire = montantTotal.subtract(partMutuelle);

                acteMedical.setPartMutuelle(partMutuelle);
                acteMedical.setPartBeneficiaire(partBeneficiaire);

                // 8. Sauvegarder l'acte inter-mutuelle (les lignes seront sauvegardées en
                // cascade)
                ActeMedicalInterMutualite savedActe = acteMedicalInterMutualiteRepository.save(acteMedical);
                logger.info("✅ Acte inter-mutuelle créé avec succès - ID: {}", savedActe.getId());

                // 9. Créer AUSSI un acte classique pour la facturation du centre vers la
                // mutuelle prestataire
                try {
                        ActeMedical acteNormal = new ActeMedical();
                        acteNormal.setDateActe(request.dateActe());
                        acteNormal.setAdherent(adherent);
                        acteNormal.setPersonneACharge(personneACharge);
                        acteNormal.setMutuelle(mutuellePrestataire); // IMPORTANT: Lié à la mutuelle prestataire pour la
                                                                     // facturation
                        acteNormal.setCentreSante(centreSante);
                        acteNormal.setStatut(StatutActeMedical.EN_ATTENTE);
                        acteNormal.setConvention(convNormale); // Utiliser la convention classique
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
                        logger.info("✅ Acte classique créé avec succès - ID: {} (pour facturation à mutuelle prestataire)",
                                        savedActeNormal.getId());
                } catch (Exception e) {
                        logger.error("❌ ERREUR lors de la création de l'acte classique: {}", e.getMessage(), e);
                        throw new RuntimeException("Erreur lors de la création de l'acte classique pour la facturation",
                                        e);
                }

                // 10. Retourner la réponse
                return ActeMedicalResponse.fromInterMutuelleEntity(savedActe);
        }

        /**
         * Liste les actes médicaux d'une mutuelle avec filtres optionnels
         */
        public Page<ActeMedicalResponse> getActesMedicaux(
                        UUID mutuelleId,
                        UUID centreSanteId,
                        StatutActeMedical statut,
                        LocalDate dateDebut,
                        LocalDate dateFin,
                        Pageable pageable) {
                return acteMedicalRepository.findByMutuelleIdWithFilters(
                                mutuelleId, centreSanteId, statut, dateDebut, dateFin, pageable)
                                .map(ActeMedicalResponse::fromEntity);
        }

        /**
         * Récupère la liste des centres de santé ayant une convention active avec la
         * mutuelle
         */
        public Page<CentreSanteConventionResponse> getCentresSanteAvecConventions(UUID mutuelleId, Pageable pageable) {
                Mutuelle mutuelle = mutuelleRepository.findById(mutuelleId)
                                .orElseThrow(() -> new ResourceNotFoundException("Mutuelle non trouvée"));

                return conventionRepository.findConventionsActivesByMutuelle(mutuelleId, pageable)
                                .map(centreSante -> new CentreSanteConventionResponse(
                                                centreSante.getId(),
                                                centreSante.getNom(),
                                                centreSante.getCode()));
        }

        /**
         * Récupère un acte médical par son ID (avec vérification de la mutuelle)
         */
        public ActeMedicalResponse getActeMedical(UUID acteMedicalId, UUID mutuelleId) {
                ActeMedical acteMedical = acteMedicalRepository.findById(acteMedicalId)
                                .orElseThrow(() -> new ResourceNotFoundException("Acte médical non trouvé"));

                // Vérifier que l'acte appartient bien à la mutuelle
                if (!acteMedical.getMutuelle().getId().equals(mutuelleId)) {
                        throw new ResourceNotFoundException("Acte médical non trouvé pour cette mutuelle");
                }

                return ActeMedicalResponse.fromEntity(acteMedical);
        }

        /**
         * Liste les actes médicaux inter-mutuels pour une mutuelle bénéficiaire avec
         * filtres optionnels
         */
        public Page<ActeMedicalResponse> getActesInterMedicauxBeneficiaire(
                        UUID mutuelleId,
                        UUID mutuellePrestaireId,
                        UUID centreSanteId,
                        StatutActeMedical statut,
                        LocalDate dateDebut,
                        LocalDate dateFin,
                        Pageable pageable) {
                return acteMedicalInterMutualiteRepository.findByMutuelleBeneficiaireIdWithFilters(
                                mutuelleId, mutuellePrestaireId, centreSanteId, statut, dateDebut, dateFin, pageable)
                                .map(acte -> ActeMedicalResponse.fromInterMutuelleEntity(acte, adherentRepository,
                                                personneAChargeRepository));
        }

        /**
         * Liste les actes médicaux inter-mutuels pour une mutuelle prestataire avec
         * filtres optionnels
         */
        public Page<ActeMedicalResponse> getActesInterMedicauxPrestataire(
                        UUID mutuelleId,
                        UUID mutuelleBeneficiaireId,
                        UUID centreSanteId,
                        StatutActeMedical statut,
                        LocalDate dateDebut,
                        LocalDate dateFin,
                        Pageable pageable) {
                return acteMedicalInterMutualiteRepository.findByMutuellePrestaireIdWithFilters(
                                mutuelleId, mutuelleBeneficiaireId, centreSanteId, statut, dateDebut, dateFin, pageable)
                                .map(acte -> ActeMedicalResponse.fromInterMutuelleEntity(acte, adherentRepository,
                                                personneAChargeRepository));
        }

        /**
         * Récupère un acte médical inter-mutuel par son ID avec vérification de la
         * mutuelle
         */
        public ActeMedicalResponse getActeInterMedical(UUID acteMedicalInterMutualiteId, UUID mutuelleId) {
                ActeMedicalInterMutualite acteMedical = acteMedicalInterMutualiteRepository
                                .findByIdWithDetails(acteMedicalInterMutualiteId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Acte médical inter-mutuel non trouvé"));

                // Vérifier que l'acte appartient bien à la mutuelle (bénéficiaire ou
                // prestataire)
                if (!acteMedical.getMutuelleBeneficiaire().getId().equals(mutuelleId) &&
                                !acteMedical.getMutuellePrestataire().getId().equals(mutuelleId)) {
                        throw new ResourceNotFoundException(
                                        "Acte médical inter-mutuel non accessible pour cette mutuelle");
                }

                return ActeMedicalResponse.fromInterMutuelleEntity(acteMedical, adherentRepository,
                                personneAChargeRepository);
        }

        // ==================== ACTES MÉDICAUX PAYÉS PAR BÉNÉFICIAIRES
        // ====================

        /**
         * Liste les actes médicaux payés par bénéficiaires für une mutuelle donnée
         * avec filtres optionnels et calcul du montant total perçu
         */
        public ActeMedicalPayeeParBeneficiaireResponse getActesPayeesParBeneficiaires(
                        UUID mutuelleId,
                        UUID centreSanteId,
                        LocalDate dateDebut,
                        LocalDate dateFin,
                        Pageable pageable) {
                Page<ActeMedicalPayeeParBeneficiaire> page = acteMedicalPayeeParBeneficiaireRepository
                                .findByMutuelleIdWithFilters(
                                                mutuelleId, centreSanteId, dateDebut, dateFin, pageable);

                // Calculer la somme totale de tous les actes avec les mêmes critères
                List<ActeMedicalPayeeParBeneficiaire> tousLesActes = acteMedicalPayeeParBeneficiaireRepository
                                .findByMutuelleIdWithoutPagination(
                                                mutuelleId, centreSanteId, dateDebut, dateFin);

                BigDecimal montantTotalPercu = tousLesActes.stream()
                                .map(ActeMedicalPayeeParBeneficiaire::getMontantTotal)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                Page<ActeMedicalResponse> pageResponse = page.map(ActeMedicalResponse::fromEntity);

                return new ActeMedicalPayeeParBeneficiaireResponse(montantTotalPercu, pageResponse);
        }

        /**
         * Récupère un acte médical payé par bénéficiaire par son ID
         * avec vérification de la mutuelle
         */
        public ActeMedicalResponse getActePayeeParBeneficiaire(UUID acteMedicalId, UUID mutuelleId) {
                ActeMedicalPayeeParBeneficiaire acteMedical = acteMedicalPayeeParBeneficiaireRepository
                                .findById(acteMedicalId)
                                .orElseThrow(() -> new ResourceNotFoundException("Acte médical non trouvé"));

                // Vérifier que l'acte appartient bien à la mutuelle
                if (!acteMedical.getMutuelle().getId().equals(mutuelleId)) {
                        throw new ResourceNotFoundException("Acte médical non trouvé pour cette mutuelle");
                }

                return ActeMedicalResponse.fromEntity(acteMedical);
        }

        /**
         * Marque un acte médical payé par bénéficiaire comme remboursé par la mutuelle
         * Met le booléen "estRembourseMutuelle" à true
         */
        @Transactional
        public ActeMedicalResponse marquerActeRembourseMutuelle(UUID acteMedicalId, UUID mutuelleId) {
                ActeMedicalPayeeParBeneficiaire acteMedical = acteMedicalPayeeParBeneficiaireRepository
                                .findById(acteMedicalId)
                                .orElseThrow(() -> new ResourceNotFoundException("Acte médical non trouvé"));

                // Vérifier que l'acte appartient bien à la mutuelle
                if (!acteMedical.getMutuelle().getId().equals(mutuelleId)) {
                        throw new ResourceNotFoundException("Acte médical non trouvé pour cette mutuelle");
                }

                // Mettre à jour le statut de remboursement
                acteMedical.setEstRembourceMutuelle(true);
                acteMedical.setUpdatedAt(LocalDateTime.now());

                acteMedicalPayeeParBeneficiaireRepository.save(acteMedical);

                logger.info("✅ ACTE MÉDICAL PAYÉ PAR BÉNÉFICIAIRE MARQUÉ REMBOURSÉ - ID: {}, Mutuelle: {}",
                                acteMedicalId, mutuelleId);

                return ActeMedicalResponse.fromEntity(acteMedical);
        }
}