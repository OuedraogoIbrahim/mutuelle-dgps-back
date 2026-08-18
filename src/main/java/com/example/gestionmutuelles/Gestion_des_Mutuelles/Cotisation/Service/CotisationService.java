package com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.Service;

import com.example.gestionmutuelles.Entity.*;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.Repository.CotisationRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.dto.CotisationBatchRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.dto.CotisationBatchResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.dto.CotisationCreateDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.dto.CotisationDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.dto.CotisationErreurInfo;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.dto.CotisationParrainCreateDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.dto.CotisationParrainBatchRequest;
import com.example.gestionmutuelles.Mutuelle.Adherent.Repository.AdherentRepository;
import com.example.gestionmutuelles.Mutuelle.PersonneACharge.Repository.PersonneAChargeRepository;
import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Repository.SystemeAdhesionRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Mutuelle.Pack.repository.PackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class CotisationService {

    @Autowired
    private CotisationRepository cotisationRepository;

    @Autowired
    private AdherentRepository adherentRepository;

    @Autowired
    private PersonneAChargeRepository personneAChargeRepository;

    @Autowired
    private SystemeAdhesionRepository systemeAdhesionRepository;

    @Autowired
    private MutuelleRepository mutuelleRepository;

    @Autowired
    private PackRepository packRepository;

    private static class TarificationCotisationResult {
        private final BigDecimal montantPaye;
        private final BigDecimal fraisSupplementaires;
        private final Boolean fraisSupplementairesAppliques;
        private final Integer nombreMaxMembres;
        private final Long nombreMembresPrisEnCompte;

        private TarificationCotisationResult(BigDecimal montantPaye, BigDecimal fraisSupplementaires,
                Boolean fraisSupplementairesAppliques, Integer nombreMaxMembres, Long nombreMembresPrisEnCompte) {
            this.montantPaye = montantPaye;
            this.fraisSupplementaires = fraisSupplementaires;
            this.fraisSupplementairesAppliques = fraisSupplementairesAppliques;
            this.nombreMaxMembres = nombreMaxMembres;
            this.nombreMembresPrisEnCompte = nombreMembresPrisEnCompte;
        }
    }

    @Transactional
    public CotisationDTO creerCotisation(UUID mutuelleId, CotisationCreateDTO dto) {
        // Validation : exactement un des deux (adherent ou personne à charge) doit être
        // fourni
        if ((dto.getAdherentId() == null && dto.getPersonneAChargeId() == null) ||
                (dto.getAdherentId() != null && dto.getPersonneAChargeId() != null)) {
            throw new IllegalArgumentException(
                    "Vous devez fournir soit un adherentId, soit un personneAChargeId (mais pas les deux)");
        }

        // Récupérer le montant de cotisation selon que c'est un pack ou pas
        BigDecimal montantCotisation;
        Boolean estStandard = true;
        UUID packId = null;

        if (dto.getPackId() != null) {
            // Cas avec pack personnalisé
            Pack pack = packRepository.findActiveById(dto.getPackId())
                    .orElseThrow(() -> new RuntimeException("Pack non trouvé"));

            // Vérifier que le pack appartient à cette mutuelle
            if (!pack.getMutuelleId().equals(mutuelleId)) {
                throw new RuntimeException("Ce pack n'appartient pas à votre mutuelle");
            }

            montantCotisation = BigDecimal.valueOf(pack.getPrix());
            estStandard = false;
            packId = dto.getPackId();
        } else {
            // Cas standard - utiliser le montant de la mutuelle
            Mutuelle mutuelle = mutuelleRepository.findById(mutuelleId)
                    .orElseThrow(() -> new RuntimeException("Mutuelle non trouvée"));
            montantCotisation = mutuelle.getMontantCotisation();
            estStandard = true;
        }

        // Extraire l'année depuis dateCotisation
        Integer annee = dto.getDateCotisation().getYear();

        // Vérifier si une cotisation existe déjà pour cette année
        Cotisation cotisationExistante = null;
        if (dto.getAdherentId() != null) {
            cotisationExistante = cotisationRepository.findByAdherentAndAnnee(dto.getAdherentId(), annee)
                    .orElse(null);
        } else {
            cotisationExistante = cotisationRepository
                    .findByPersonneAChargeAndAnnee(dto.getPersonneAChargeId(), annee)
                    .orElse(null);
        }

        // Si cotisation existe déjà pour cette année, lancer une erreur
        if (cotisationExistante != null) {
            throw new IllegalArgumentException(
                    "Une cotisation existe déjà pour l'année " + annee + ". Impossible de créer un doublon.");
        }

        // Créer nouvelle cotisation
        Cotisation cotisation = new Cotisation();
        UUID systemeAdhesionId;
        String systemeAdhesionNom;
        UUID adherentPrincipalId;

        // Sous-cas 1 : Cotisation pour un adhérent
        if (dto.getAdherentId() != null) {
            Adherent adherent = adherentRepository.findActiveById(dto.getAdherentId())
                    .orElseThrow(() -> new RuntimeException("Adhérent non trouvé"));

            // Vérifier que l'adhérent appartient à cette mutuelle
            if (!adherent.getLocalite().getMutuelleId().equals(mutuelleId)) {
                throw new RuntimeException("Cet adhérent n'appartient pas à votre mutuelle");
            }

            cotisation.setAdherent(adherent);
            adherentPrincipalId = adherent.getId();
            systemeAdhesionId = adherent.getSystemeAdhesionId();

            // Récupérer le nom du système d'adhésion
            SystemeAdhesion systeme = systemeAdhesionRepository.findById(systemeAdhesionId)
                    .orElseThrow(() -> new RuntimeException("Système d'adhésion non trouvé"));
            systemeAdhesionNom = systeme.getLibelle();
        }
        // Sous-cas 2 : Cotisation pour une personne à charge
        else {
            PersonneACharge personneACharge = personneAChargeRepository.findActiveById(dto.getPersonneAChargeId())
                    .orElseThrow(() -> new RuntimeException("Personne à charge non trouvée"));

            // Vérifier que la personne à charge appartient à cette mutuelle
            if (!personneACharge.getAdherent().getLocalite().getMutuelleId().equals(mutuelleId)) {
                throw new RuntimeException("Cette personne à charge n'appartient pas à votre mutuelle");
            }

            cotisation.setPersonneACharge(personneACharge);

            // Pour une personne à charge, on prend le système d'adhésion de l'adhérent
            // parent
            Adherent adherentParent = personneACharge.getAdherent();
            adherentPrincipalId = adherentParent.getId();
            systemeAdhesionId = adherentParent.getSystemeAdhesionId();

            // Récupérer le nom du système d'adhésion
            SystemeAdhesion systeme = systemeAdhesionRepository.findById(systemeAdhesionId)
                    .orElseThrow(() -> new RuntimeException("Système d'adhésion non trouvé"));
            systemeAdhesionNom = systeme.getLibelle();
        }

        TarificationCotisationResult tarification = calculerTarificationCotisation(
                mutuelleId,
                systemeAdhesionId,
                adherentPrincipalId,
                annee,
                montantCotisation);

        // Remplir les informations communes
        cotisation.setSystemeAdhesionId(systemeAdhesionId);
        cotisation.setSystemeAdhesionNom(systemeAdhesionNom);
        cotisation.setAnnee(annee); // Année extraite de dateCotisation
        cotisation.setMontantCotisation(montantCotisation); // Depuis la mutuelle ou le pack
        cotisation.setMontantPaye(tarification.montantPaye); // Montant payé avec supplément éventuel
        cotisation.setEstStandard(estStandard); // true si pas de pack, false si pack
        cotisation.setPackId(packId); // null si pas de pack, UUID du pack sinon

        // dateCotisation (YYYY-MM-DD) → datePaiement (LocalDateTime)
        LocalDateTime datePaiement = dto.getDateCotisation().atStartOfDay();
        cotisation.setDatePaiement(datePaiement);

        // Calculer dateDebutSoins = dateCotisation + periodeObservation (jours)
        LocalDate dateDebutSoinsCalculee = dto.getDateCotisation().plusDays(dto.getPeriodeObservation());
        cotisation.setDateDebutSoins(dateDebutSoinsCalculee.atStartOfDay());

        // Statut = PAYEE (paiement complet)
        cotisation.setStatut("PAYEE");

        // Méthode de paiement non spécifiée dans le nouveau payload
        cotisation.setMethodePaiement(null);
        cotisation.setReferencePaiement(null);

        // Parrain ID (nullable) - si rempli, cela signifie que c'est le parrain qui a
        // payé
        cotisation.setParrainId(dto.getParrainId());

        Cotisation saved = cotisationRepository.saveAndFlush(cotisation);
        return toDTO(cotisationRepository.findActiveById(saved.getId()).orElseThrow(), tarification);
    }

    public CotisationDTO getCotisationById(UUID mutuelleId, UUID id) {
        Cotisation cotisation = cotisationRepository.findActiveById(id)
                .orElseThrow(() -> new RuntimeException("Cotisation non trouvée"));

        // Vérifier que la cotisation appartient à cette mutuelle
        if (cotisation.getAdherent() != null) {
            if (!cotisation.getAdherent().getLocalite().getMutuelleId().equals(mutuelleId)) {
                throw new RuntimeException("Cette cotisation n'appartient pas à votre mutuelle");
            }
        } else if (cotisation.getPersonneACharge() != null) {
            if (!cotisation.getPersonneACharge().getAdherent().getLocalite().getMutuelleId().equals(mutuelleId)) {
                throw new RuntimeException("Cette cotisation n'appartient pas à votre mutuelle");
            }
        }

        return toDTO(cotisation);
    }

    @Transactional
    public void supprimerCotisation(UUID mutuelleId, UUID id) {
        Cotisation cotisation = cotisationRepository.findActiveById(id)
                .orElseThrow(() -> new RuntimeException("Cotisation non trouvée"));

        // Vérifier que la cotisation appartient à cette mutuelle
        if (cotisation.getAdherent() != null) {
            if (!cotisation.getAdherent().getLocalite().getMutuelleId().equals(mutuelleId)) {
                throw new RuntimeException("Cette cotisation n'appartient pas à votre mutuelle");
            }
        } else if (cotisation.getPersonneACharge() != null) {
            if (!cotisation.getPersonneACharge().getAdherent().getLocalite().getMutuelleId().equals(mutuelleId)) {
                throw new RuntimeException("Cette cotisation n'appartient pas à votre mutuelle");
            }
        }

        cotisation.setDeletedAt(LocalDateTime.now());
        cotisationRepository.save(cotisation);
    }

    public Page<CotisationDTO> listerCotisations(UUID mutuelleId, Integer annee, UUID adherentId,
            UUID personneAChargeId, String statut, Boolean avecParrain, UUID parrainId, Pageable pageable) {
        Page<Cotisation> cotisations = cotisationRepository.findAllActivesByMutuelleIdWithFilters(
                mutuelleId, annee, adherentId, personneAChargeId, statut, avecParrain, parrainId, pageable);
        return cotisations.map(this::toDTO);
    }

    private TarificationCotisationResult calculerTarificationCotisation(UUID mutuelleId, UUID systemeAdhesionId,
            UUID adherentId, Integer annee, BigDecimal montantBase) {
        if (systemeAdhesionId == null) {
            throw new IllegalStateException("L'adhérent n'a pas de système d'adhésion configuré");
        }

        SystemeAdhesion systeme = systemeAdhesionRepository.findById(systemeAdhesionId)
                .orElseThrow(() -> new RuntimeException("Système d'adhésion non trouvé"));

        int nombreMaxMembres = systeme.getNombreMaxMembres() != null && systeme.getNombreMaxMembres() > 0
                ? systeme.getNombreMaxMembres()
                : 1;

        long nombreCotisationsPayees = cotisationRepository.countCotisationsPayeesByAdherentAndAnnee(adherentId,
                annee);

        BigDecimal fraisSupplementaires = BigDecimal.ZERO;
        boolean fraisSupplementairesAppliques = false;
        BigDecimal montantPaye = montantBase;

        if (nombreCotisationsPayees >= nombreMaxMembres) {
            BigDecimal montantCotisationMutuelle = mutuelleRepository.findById(mutuelleId)
                    .orElseThrow(() -> new RuntimeException("Mutuelle non trouvée"))
                    .getMontantCotisation();

            if (montantCotisationMutuelle == null) {
                montantCotisationMutuelle = BigDecimal.ZERO;
            }

            fraisSupplementaires = montantCotisationMutuelle;
            fraisSupplementairesAppliques = true;
            montantPaye = montantBase.add(montantCotisationMutuelle);
        }

        return new TarificationCotisationResult(
                montantPaye,
                fraisSupplementaires,
                fraisSupplementairesAppliques,
                nombreMaxMembres,
                nombreCotisationsPayees);
    }

    private CotisationDTO toDTO(Cotisation cotisation) {
        return toDTO(cotisation, null);
    }

    private CotisationDTO toDTO(Cotisation cotisation, TarificationCotisationResult tarification) {
        CotisationDTO dto = new CotisationDTO();
        dto.setId(cotisation.getId());
        dto.setSystemeAdhesionId(cotisation.getSystemeAdhesionId());
        dto.setSystemeAdhesionNom(cotisation.getSystemeAdhesionNom());
        dto.setAnnee(cotisation.getAnnee());
        dto.setMontantCotisation(cotisation.getMontantCotisation());
        dto.setMontantPaye(cotisation.getMontantPaye());
        if (tarification != null) {
            dto.setFraisSupplementaires(tarification.fraisSupplementaires);
            dto.setFraisSupplementairesAppliques(tarification.fraisSupplementairesAppliques);
            dto.setNombreMaxMembres(tarification.nombreMaxMembres);
            dto.setNombreMembresPrisEnCompte(tarification.nombreMembresPrisEnCompte);
        } else {
            BigDecimal fraisSupplementaires = cotisation.getMontantPaye() != null
                    && cotisation.getMontantCotisation() != null
                            ? cotisation.getMontantPaye().subtract(cotisation.getMontantCotisation())
                            : null;
            if (fraisSupplementaires != null && fraisSupplementaires.signum() < 0) {
                fraisSupplementaires = BigDecimal.ZERO;
            }
            dto.setFraisSupplementaires(fraisSupplementaires);
            dto.setFraisSupplementairesAppliques(fraisSupplementaires != null && fraisSupplementaires.signum() > 0);
        }
        dto.setDatePaiement(cotisation.getDatePaiement());
        dto.setDateDebutSoins(cotisation.getDateDebutSoins());
        dto.setStatut(cotisation.getStatut());
        dto.setMethodePaiement(cotisation.getMethodePaiement());
        dto.setReferencePaiement(cotisation.getReferencePaiement());
        dto.setParrainId(cotisation.getParrainId());

        // Récupérer le nom du parrain si parrainId existe
        if (cotisation.getParrainId() != null) {
            adherentRepository.findActiveById(cotisation.getParrainId()).ifPresent(parrain -> {
                dto.setParrainNom(parrain.getNom() + " " + parrain.getPrenom());
            });
        }

        dto.setCreatedAt(cotisation.getCreatedAt());
        dto.setUpdatedAt(cotisation.getUpdatedAt());
        dto.setEstStandard(cotisation.getEstStandard());
        dto.setPackId(cotisation.getPackId());

        // Récupérer le nom du pack si packId existe
        if (cotisation.getPackId() != null) {
            packRepository.findActiveById(cotisation.getPackId()).ifPresent(pack -> {
                dto.setPackNom(pack.getLibelle());
            });
        }

        // Remplir les informations de l'adhérent ou de la personne à charge
        if (cotisation.getAdherent() != null) {
            dto.setAdherentId(cotisation.getAdherent().getId());
            dto.setAdherentMatricule(cotisation.getAdherent().getMatricule());
            dto.setAdherentNom(cotisation.getAdherent().getNom());
            dto.setAdherentPrenom(cotisation.getAdherent().getPrenom());
        } else if (cotisation.getPersonneACharge() != null) {
            dto.setPersonneAChargeId(cotisation.getPersonneACharge().getId());
            dto.setPersonneAChargeNom(cotisation.getPersonneACharge().getNom());
            dto.setPersonneAChargePrenom(cotisation.getPersonneACharge().getPrenom());

            // Ajouter aussi les infos de l'adhérent parent
            if (cotisation.getPersonneACharge().getAdherent() != null) {
                dto.setAdherentId(cotisation.getPersonneACharge().getAdherent().getId());
                dto.setAdherentMatricule(cotisation.getPersonneACharge().getAdherent().getMatricule());
                dto.setAdherentNom(cotisation.getPersonneACharge().getAdherent().getNom());
                dto.setAdherentPrenom(cotisation.getPersonneACharge().getAdherent().getPrenom());
            }
        }

        return dto;
    }

    /**
     * Créer plusieurs cotisations en batch
     * Traite chaque cotisation individuellement et capture les erreurs
     */
    @Transactional
    public CotisationBatchResponse creerCotisationsBatch(UUID mutuelleId, CotisationBatchRequest request) {
        List<CotisationDTO> cotisationsCreees = new ArrayList<>();
        List<CotisationErreurInfo> erreurs = new ArrayList<>();

        System.out.println("🔍 Nombre de cotisations à traiter: " + request.getCotisations().size());

        // Traiter chaque cotisation individuellement
        for (int i = 0; i < request.getCotisations().size(); i++) {
            CotisationCreateDTO dto = request.getCotisations().get(i);
            System.out.println("🔄 Traitement de la cotisation #" + (i + 1));

            try {
                // Tenter de créer la cotisation
                CotisationDTO created = creerCotisation(mutuelleId, dto);
                cotisationsCreees.add(created);
                System.out.println("  ✅ Cotisation créée avec succès");
            } catch (Exception e) {
                // Capturer l'erreur et continuer avec les autres
                System.out.println("  ❌ Erreur: " + e.getMessage());
                erreurs.add(new CotisationErreurInfo(
                        i,
                        dto.getAdherentId(),
                        dto.getPersonneAChargeId(),
                        e.getMessage()));
            }
        }

        // Construire la réponse
        int totalSoumis = request.getCotisations().size();
        int totalCreees = cotisationsCreees.size();
        int totalEchouees = erreurs.size();

        String message = String.format("%d cotisation(s) traitée(s) : %d créée(s), %d échouée(s)",
                totalSoumis, totalCreees, totalEchouees);

        System.out.println("📊 " + message);

        return new CotisationBatchResponse(
                totalEchouees == 0,
                message,
                cotisationsCreees,
                erreurs,
                new CotisationBatchResponse.StatistiquesBatch(totalSoumis, totalCreees, totalEchouees));
    }

    /**
     * Créer une cotisation payée par un parrain
     * Similaire à creerCotisation mais avec montantPaye fourni par le frontend
     */
    @Transactional
    public CotisationDTO creerCotisationParrain(UUID mutuelleId, CotisationParrainCreateDTO dto) {
        // Validation : exactement un des deux (adherent ou personne à charge) doit être
        // fourni
        if ((dto.getAdherentId() == null && dto.getPersonneAChargeId() == null) ||
                (dto.getAdherentId() != null && dto.getPersonneAChargeId() != null)) {
            throw new IllegalArgumentException(
                    "Vous devez fournir soit un adherentId, soit un personneAChargeId (mais pas les deux)");
        }

        // Récupérer le montant de cotisation selon que c'est un pack ou pas
        BigDecimal montantCotisation;
        Boolean estStandard = true;
        UUID packId = null;

        System.out.println("🔍 PackId reçu: " + dto.getPackId());

        if (dto.getPackId() != null) {
            // Cas avec pack personnalisé
            System.out.println("🎁 Cotisation parrain avec pack: " + dto.getPackId());
            Pack pack = packRepository.findActiveById(dto.getPackId())
                    .orElseThrow(() -> new RuntimeException("Pack non trouvé"));

            // Vérifier que le pack appartient à cette mutuelle
            if (!pack.getMutuelleId().equals(mutuelleId)) {
                throw new RuntimeException("Ce pack n'appartient pas à votre mutuelle");
            }

            montantCotisation = BigDecimal.valueOf(pack.getPrix());
            estStandard = false;
            packId = dto.getPackId();
            System.out.println("✅ Montant du pack utilisé: " + montantCotisation);
        } else {
            // Cas standard - utiliser le montant de la mutuelle
            System.out.println("💰 Cotisation parrain standard (pas de pack)");
            Mutuelle mutuelle = mutuelleRepository.findById(mutuelleId)
                    .orElseThrow(() -> new RuntimeException("Mutuelle non trouvée"));
            montantCotisation = mutuelle.getMontantCotisation();
            estStandard = true;
            System.out.println("✅ Montant standard utilisé: " + montantCotisation);
        }

        // Extraire l'année depuis dateCotisation
        Integer annee = dto.getDateCotisation().getYear();

        // Vérifier si une cotisation existe déjà pour cette année
        Cotisation cotisationExistante = null;
        if (dto.getAdherentId() != null) {
            cotisationExistante = cotisationRepository.findByAdherentAndAnnee(dto.getAdherentId(), annee)
                    .orElse(null);
        } else {
            cotisationExistante = cotisationRepository
                    .findByPersonneAChargeAndAnnee(dto.getPersonneAChargeId(), annee)
                    .orElse(null);
        }

        if (cotisationExistante != null) {
            throw new IllegalArgumentException(
                    "Une cotisation existe déjà pour l'année " + annee + ". Impossible de créer un doublon.");
        }

        // Créer nouvelle cotisation
        Cotisation cotisation = new Cotisation();
        UUID systemeAdhesionId;
        String systemeAdhesionNom;
        UUID adherentPrincipalId;

        // Sous-cas 1 : Cotisation pour un adhérent
        if (dto.getAdherentId() != null) {
            Adherent adherent = adherentRepository.findActiveById(dto.getAdherentId())
                    .orElseThrow(() -> new RuntimeException("Adhérent non trouvé"));

            if (!adherent.getLocalite().getMutuelleId().equals(mutuelleId)) {
                throw new RuntimeException("Cet adhérent n'appartient pas à votre mutuelle");
            }

            cotisation.setAdherent(adherent);
            adherentPrincipalId = adherent.getId();
            systemeAdhesionId = adherent.getSystemeAdhesionId();

            SystemeAdhesion systeme = systemeAdhesionRepository.findById(systemeAdhesionId)
                    .orElseThrow(() -> new RuntimeException("Système d'adhésion non trouvé"));
            systemeAdhesionNom = systeme.getLibelle();
        }
        // Sous-cas 2 : Cotisation pour une personne à charge
        else {
            PersonneACharge personneACharge = personneAChargeRepository.findActiveById(dto.getPersonneAChargeId())
                    .orElseThrow(() -> new RuntimeException("Personne à charge non trouvée"));

            if (!personneACharge.getAdherent().getLocalite().getMutuelleId().equals(mutuelleId)) {
                throw new RuntimeException("Cette personne à charge n'appartient pas à votre mutuelle");
            }

            cotisation.setPersonneACharge(personneACharge);
            Adherent adherentParent = personneACharge.getAdherent();
            adherentPrincipalId = adherentParent.getId();
            systemeAdhesionId = adherentParent.getSystemeAdhesionId();

            SystemeAdhesion systeme = systemeAdhesionRepository.findById(systemeAdhesionId)
                    .orElseThrow(() -> new RuntimeException("Système d'adhésion non trouvé"));
            systemeAdhesionNom = systeme.getLibelle();
        }

        TarificationCotisationResult tarification = calculerTarificationCotisation(
                mutuelleId,
                systemeAdhesionId,
                adherentPrincipalId,
                annee,
                dto.getMontantPaye());

        // Remplir les informations communes
        cotisation.setSystemeAdhesionId(systemeAdhesionId);
        cotisation.setSystemeAdhesionNom(systemeAdhesionNom);
        cotisation.setAnnee(annee);
        cotisation.setMontantCotisation(montantCotisation); // Montant du pack ou de la mutuelle
        cotisation.setMontantPaye(tarification.montantPaye); // Montant réel payé avec supplément éventuel
        cotisation.setEstStandard(estStandard); // true si pas de pack, false si pack
        cotisation.setPackId(packId); // null si pas de pack, UUID du pack sinon

        LocalDateTime datePaiement = dto.getDateCotisation().atStartOfDay();
        cotisation.setDatePaiement(datePaiement);

        // Calculer dateDebutSoins = dateCotisation + periodeObservation (jours)
        LocalDate dateDebutSoinsCalculee = dto.getDateCotisation().plusDays(dto.getPeriodeObservation());
        cotisation.setDateDebutSoins(dateDebutSoinsCalculee.atStartOfDay());

        // Statut = PAYEE
        cotisation.setStatut("PAYEE");
        cotisation.setMethodePaiement(null);
        cotisation.setReferencePaiement(null);

        // Parrain ID (OBLIGATOIRE pour ce type de paiement)
        cotisation.setParrainId(dto.getParrainId());

        Cotisation saved = cotisationRepository.saveAndFlush(cotisation);
        return toDTO(cotisationRepository.findActiveById(saved.getId()).orElseThrow(), tarification);
    }

    /**
     * Créer plusieurs cotisations payées par des parrains en batch
     */
    @Transactional
    public CotisationBatchResponse creerCotisationsParrainBatch(UUID mutuelleId,
            CotisationParrainBatchRequest request) {
        List<CotisationDTO> cotisationsCreees = new ArrayList<>();
        List<CotisationErreurInfo> erreurs = new ArrayList<>();

        System.out.println("🔍 Nombre de cotisations parrain à traiter: " + request.getCotisations().size());

        // Traiter chaque cotisation parrain individuellement
        for (int i = 0; i < request.getCotisations().size(); i++) {
            CotisationParrainCreateDTO dto = request.getCotisations().get(i);
            System.out.println("🔄 Traitement de la cotisation parrain #" + (i + 1));

            try {
                // Tenter de créer la cotisation parrain
                CotisationDTO created = creerCotisationParrain(mutuelleId, dto);
                cotisationsCreees.add(created);
                System.out.println("  ✅ Cotisation parrain créée avec succès");
            } catch (Exception e) {
                // Capturer l'erreur et continuer avec les autres
                System.out.println("  ❌ Erreur: " + e.getMessage());
                erreurs.add(new CotisationErreurInfo(
                        i,
                        dto.getAdherentId(),
                        dto.getPersonneAChargeId(),
                        e.getMessage()));
            }
        }

        // Construire la réponse
        int totalSoumis = request.getCotisations().size();
        int totalCreees = cotisationsCreees.size();
        int totalEchouees = erreurs.size();

        String message = String.format("%d cotisation(s) parrain traitée(s) : %d créée(s), %d échouée(s)",
                totalSoumis, totalCreees, totalEchouees);

        System.out.println("📊 " + message);

        return new CotisationBatchResponse(
                totalEchouees == 0,
                message,
                cotisationsCreees,
                erreurs,
                new CotisationBatchResponse.StatistiquesBatch(totalSoumis, totalCreees, totalEchouees));
    }
}
