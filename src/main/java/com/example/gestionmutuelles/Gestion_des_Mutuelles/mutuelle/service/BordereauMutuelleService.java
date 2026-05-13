package com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.service;

import com.example.gestionmutuelles.Entity.CentreSante;
import com.example.gestionmutuelles.Entity.Mutuelle;
import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.UserRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.ActeMedical;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.Bordereau;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.LigneBordereau;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.PaiementBordereau;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutActeMedical;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutBordereau;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Repository.ActeMedicalRepository;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Repository.BordereauRepository;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Repository.PaiementBordereauRepository;
import com.example.gestionmutuelles.centre_sante.ActeMedical.dto.BordereauMutuelleRequest;
import com.example.gestionmutuelles.centre_sante.ActeMedical.dto.BordereauResponse;
import com.example.gestionmutuelles.centre_sante.ActeMedical.dto.PaiementBordereauRequest;
import com.example.gestionmutuelles.centre_sante.ActeMedical.dto.PaiementBordereauResponse;
import com.example.gestionmutuelles.centre_sante.ActeMedical.dto.RejetBordereauRequest;
import com.example.gestionmutuelles.centre_sante.CentreSanteRepository;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BordereauMutuelleService {

    private final BordereauRepository bordereauRepository;
    private final ActeMedicalRepository acteMedicalRepository;
    private final PaiementBordereauRepository paiementBordereauRepository;
    private final MutuelleRepository mutuelleRepository;
    private final UserRepository userRepository;
    private final CentreSanteRepository centreSanteRepository;
    private final EntityManager entityManager;

    public BordereauMutuelleService(
            BordereauRepository bordereauRepository,
            ActeMedicalRepository acteMedicalRepository,
            PaiementBordereauRepository paiementBordereauRepository,
            MutuelleRepository mutuelleRepository,
            UserRepository userRepository,
            CentreSanteRepository centreSanteRepository,
            EntityManager entityManager) {
        this.bordereauRepository = bordereauRepository;
        this.acteMedicalRepository = acteMedicalRepository;
        this.paiementBordereauRepository = paiementBordereauRepository;
        this.mutuelleRepository = mutuelleRepository;
        this.userRepository = userRepository;
        this.centreSanteRepository = centreSanteRepository;
        this.entityManager = entityManager;
    }

    /**
     * Récupère l'utilisateur connecté
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            return (User) authentication.getPrincipal();
        }
        throw new EntityNotFoundException("Utilisateur non trouvé dans le contexte d'authentification");
    }

    /**
     * Récupère l'ID de la mutuelle de l'utilisateur connecté
     */
    private UUID getCurrentMutuelleId() {
        User user = getCurrentUser();
        if (user.getMutuelle() == null) {
            throw new IllegalStateException("L'utilisateur n'est pas associé à une mutuelle");
        }
        return user.getMutuelle().getId();
    }

    /**
     * Génère un ou plusieurs bordereaux à partir des actes médicaux en attente
     * Si centreSanteId est fourni : génère un bordereau pour ce centre (CAS 1)
     * Si centreSanteId est null : génère des bordereaux pour tous les centres avec
     * actes (CAS 2)
     */
    @Transactional
    public Object genererBordereaux(BordereauMutuelleRequest request) {
        if (request.centreSanteId() != null) {
            // CAS 1 : Centre de santé spécifique
            return genererBordereauUnique(request, request.centreSanteId());
        } else {
            // CAS 2 : Tous les centres de santé avec des actes
            return genererBordereauxMultiples(request);
        }
    }

    /**
     * Génère un bordereau à partir des actes médicaux en attente (CAS 1 : centre
     * spécifique)
     */
    @Transactional
    public BordereauResponse genererBordereauUnique(BordereauMutuelleRequest request, UUID centreSanteId) {
        UUID mutuelleId = getCurrentMutuelleId();

        // Vérifier que le centre de santé existe
        CentreSante centreSante = centreSanteRepository.findById(centreSanteId)
                .orElseThrow(() -> new ResourceNotFoundException("Centre de santé non trouvé"));

        // Vérifier que la mutuelle existe
        Mutuelle mutuelle = mutuelleRepository.findById(mutuelleId)
                .orElseThrow(() -> new ResourceNotFoundException("Mutuelle non trouvée"));

        // Récupérer les actes médicaux EN_ATTENTE pour la période
        List<ActeMedical> actes = acteMedicalRepository.findActesForBordereau(
                centreSanteId,
                mutuelleId,
                StatutActeMedical.EN_ATTENTE,
                request.dateDebut(),
                request.dateFin());

        if (actes.isEmpty()) {
            throw new IllegalStateException("Aucun acte médical en attente pour la période spécifiée");
        }

        // Vérifier qu'il n'existe pas déjà un bordereau non REJETE pour cette période
        List<Bordereau> bordereauxExistants = bordereauRepository.findChevauchement(
                centreSanteId,
                mutuelleId,
                request.dateDebut(),
                request.dateFin());

        if (!bordereauxExistants.isEmpty() && bordereauxExistants.get(0).getStatut() != StatutBordereau.REJETE) {
            throw new IllegalStateException(
                    "Un bordereau existe déjà pour cette période (Référence: " +
                            bordereauxExistants.get(0).getReference()
                            + "). Impossible de générer un nouveau bordereau.");
        }

        // Créer le bordereau
        Bordereau bordereau = new Bordereau();
        bordereau.setCentreSante(centreSante);
        bordereau.setMutuelle(mutuelle);
        bordereau.setDateDebut(request.dateDebut());
        bordereau.setDateFin(request.dateFin());
        bordereau.setStatut(StatutBordereau.ENVOYE);
        bordereau.setDateEnvoi(LocalDateTime.now());
        bordereau.setReference(genererReference(mutuelle, centreSante));

        // Grouper les actes par bénéficiaire
        Map<UUID, List<ActeMedical>> actesParbBeneficiaire = actes.stream()
                .collect(Collectors.groupingBy(acte -> {
                    if (acte.getAdherent() != null) {
                        return acte.getAdherent().getId();
                    } else if (acte.getPersonneACharge() != null) {
                        return acte.getPersonneACharge().getId();
                    }
                    throw new IllegalStateException("Acte sans bénéficiaire");
                }));

        // Créer les lignes du bordereau
        BigDecimal montantTotalPrisEnCharge = BigDecimal.ZERO;
        int nombreActes = 0;

        for (Map.Entry<UUID, List<ActeMedical>> entry : actesParbBeneficiaire.entrySet()) {
            List<ActeMedical> actesbeneficiaire = entry.getValue();

            // Calculer le total pour ce bénéficiaire (montant pris en charge par la
            // mutuelle)
            BigDecimal montantBeneficiaire = BigDecimal.ZERO;
            int nombreActesBeneficiaire = actesbeneficiaire.size();

            // Récupérer les infos du premier acte pour le bénéficiaire
            ActeMedical premierActe = actesbeneficiaire.get(0);
            String nom = "";
            String prenom = "";
            String numeroCarte = "";

            if (premierActe.getAdherent() != null) {
                nom = premierActe.getAdherent().getNom();
                prenom = premierActe.getAdherent().getPrenom();
                numeroCarte = premierActe.getAdherent().getMatricule();
            } else if (premierActe.getPersonneACharge() != null) {
                nom = premierActe.getPersonneACharge().getNom();
                prenom = premierActe.getPersonneACharge().getPrenom();
                numeroCarte = premierActe.getPersonneACharge().getAdherent().getMatricule();
            }

            for (ActeMedical acte : actesbeneficiaire) {
                // Utiliser le montant pris en charge par la mutuelle, pas le montant total
                montantBeneficiaire = montantBeneficiaire.add(acte.getPartMutuelle());
            }

            // Créer une ligne pour ce bénéficiaire
            LigneBordereau ligne = new LigneBordereau();
            ligne.setBordereau(bordereau);
            ligne.setBeneficiaireId(entry.getKey());
            ligne.setBeneficiaireNom(nom);
            ligne.setBeneficiairePrenom(prenom);
            ligne.setNumeroCarte(numeroCarte);
            ligne.setNombreActes(nombreActesBeneficiaire);
            ligne.setMontantTotal(montantBeneficiaire);

            bordereau.getLignes().add(ligne);

            montantTotalPrisEnCharge = montantTotalPrisEnCharge.add(montantBeneficiaire);
            nombreActes += nombreActesBeneficiaire;
        }

        bordereau.setMontantTotal(montantTotalPrisEnCharge);
        bordereau.setNombreActes(nombreActes);

        // Sauvegarder le bordereau
        bordereau = bordereauRepository.save(bordereau);

        return BordereauResponse.fromEntity(bordereau);
    }

    /**
     * Génère des bordereaux pour tous les centres de santé ayant des actes
     * EN_ATTENTE (CAS 2)
     */
    @Transactional
    public com.example.gestionmutuelles.centre_sante.ActeMedical.dto.BordereauMultipleResponseMutuelle genererBordereauxMultiples(
            BordereauMutuelleRequest request) {
        UUID mutuelleId = getCurrentMutuelleId();

        // Vérifier que la mutuelle existe
        Mutuelle mutuelle = mutuelleRepository.findById(mutuelleId)
                .orElseThrow(() -> new ResourceNotFoundException("Mutuelle non trouvée"));

        System.out.println("🔍 Recherche des centres de santé avec actes pour la mutuelle " + mutuelle.getNom());

        // Récupérer tous les centres de santé distincts ayant des actes EN_ATTENTE
        List<CentreSante> centres = acteMedicalRepository.findDistinctCentresWithActes(
                mutuelleId,
                StatutActeMedical.EN_ATTENTE,
                request.dateDebut(),
                request.dateFin());

        System.out.println("🔍 Nombre de centres trouvés: " + centres.size());
        for (CentreSante c : centres) {
            System.out.println("  - Centre: " + c.getNom() + " (ID: " + c.getId() + ")");
        }

        if (centres.isEmpty()) {
            return new com.example.gestionmutuelles.centre_sante.ActeMedical.dto.BordereauMultipleResponseMutuelle(
                    false,
                    "Aucun centre de santé n'a d'actes médicaux en attente pour la période spécifiée",
                    List.of(),
                    List.of(),
                    new com.example.gestionmutuelles.centre_sante.ActeMedical.dto.BordereauMultipleResponseMutuelle.StatistiquesGeneration(
                            0, 0, 0, 0, BigDecimal.ZERO));
        }

        List<BordereauResponse> bordereaux_crees = new ArrayList<>();
        List<com.example.gestionmutuelles.centre_sante.ActeMedical.dto.CentreSanteIgnoreInfo> centres_ignores = new ArrayList<>();
        int actes_traites_total = 0;
        BigDecimal montant_total = BigDecimal.ZERO;

        // Pour chaque centre, essayer de créer un bordereau
        for (CentreSante centre : centres) {
            System.out.println("🔄 Traitement du centre: " + centre.getNom());

            try {
                // Vérifier s'il existe déjà un bordereau non REJETE pour cette période
                List<Bordereau> bordereauxExistants = bordereauRepository.findChevauchement(
                        centre.getId(),
                        mutuelleId,
                        request.dateDebut(),
                        request.dateFin());

                if (!bordereauxExistants.isEmpty()
                        && bordereauxExistants.get(0).getStatut() != StatutBordereau.REJETE) {
                    System.out.println("  ⚠️ Bordereau existe déjà pour " + centre.getNom());
                    Bordereau existant = bordereauxExistants.get(0);
                    centres_ignores
                            .add(new com.example.gestionmutuelles.centre_sante.ActeMedical.dto.CentreSanteIgnoreInfo(
                                    centre.getId(),
                                    centre.getNom(),
                                    centre.getCode(),
                                    "Un bordereau existe déjà pour cette période",
                                    existant.getReference(),
                                    existant.getId(),
                                    existant.getDateDebut(),
                                    existant.getDateFin()));
                    continue;
                }

                // Récupérer les actes pour ce centre
                List<ActeMedical> actes = acteMedicalRepository.findActesForBordereau(
                        centre.getId(),
                        mutuelleId,
                        StatutActeMedical.EN_ATTENTE,
                        request.dateDebut(),
                        request.dateFin());

                System.out.println("  📋 Nombre d'actes trouvés: " + actes.size());

                if (actes.isEmpty()) {
                    System.out.println("  ⚠️ Aucun acte pour " + centre.getNom());
                    continue;
                }

                // Créer le bordereau pour ce centre
                Bordereau bordereau = creerBordereauPourCentre(mutuelle, centre, actes, request);
                Bordereau saved = bordereauRepository.save(bordereau);

                System.out.println("  ✅ Bordereau créé: " + saved.getReference() + " pour " + centre.getNom());

                bordereaux_crees.add(BordereauResponse.fromEntity(saved));
                actes_traites_total += actes.size();
                montant_total = montant_total.add(saved.getMontantTotal());

            } catch (Exception e) {
                System.out.println("  ❌ Erreur pour " + centre.getNom() + ": " + e.getMessage());
                e.printStackTrace();
                // Continuer avec les autres centres même en cas d'erreur
                centres_ignores.add(new com.example.gestionmutuelles.centre_sante.ActeMedical.dto.CentreSanteIgnoreInfo(
                        centre.getId(),
                        centre.getNom(),
                        centre.getCode(),
                        "Erreur lors de la génération: " + e.getMessage(),
                        null,
                        null,
                        request.dateDebut(),
                        request.dateFin()));
            }
        }

        System.out.println("📊 Résumé: " + bordereaux_crees.size() + " bordereau(x) créé(s), " + centres_ignores.size()
                + " centre(s) ignoré(s)");

        String message = String.format(
                "%d bordereau(x) généré(s) avec succès sur %d centre(s) trouvé(s)",
                bordereaux_crees.size(),
                centres.size());

        return new com.example.gestionmutuelles.centre_sante.ActeMedical.dto.BordereauMultipleResponseMutuelle(
                true,
                message,
                bordereaux_crees,
                centres_ignores,
                new com.example.gestionmutuelles.centre_sante.ActeMedical.dto.BordereauMultipleResponseMutuelle.StatistiquesGeneration(
                        centres.size(),
                        bordereaux_crees.size(),
                        centres_ignores.size(),
                        actes_traites_total,
                        montant_total));
    }

    /**
     * Crée un bordereau pour un centre de santé donné
     */
    private Bordereau creerBordereauPourCentre(Mutuelle mutuelle, CentreSante centre, List<ActeMedical> actes,
            BordereauMutuelleRequest request) {
        Bordereau bordereau = new Bordereau();
        bordereau.setCentreSante(centre);
        bordereau.setMutuelle(mutuelle);
        bordereau.setDateDebut(request.dateDebut());
        bordereau.setDateFin(request.dateFin());
        bordereau.setStatut(StatutBordereau.ENVOYE);
        bordereau.setDateEnvoi(LocalDateTime.now());
        bordereau.setReference(genererReference(mutuelle, centre));

        // Grouper les actes par bénéficiaire
        Map<UUID, List<ActeMedical>> actesParbBeneficiaire = actes.stream()
                .collect(Collectors.groupingBy(acte -> {
                    if (acte.getAdherent() != null) {
                        return acte.getAdherent().getId();
                    } else if (acte.getPersonneACharge() != null) {
                        return acte.getPersonneACharge().getId();
                    }
                    throw new IllegalStateException("Acte sans bénéficiaire");
                }));

        BigDecimal montantTotalPrisEnCharge = BigDecimal.ZERO;
        int nombreActes = 0;

        for (Map.Entry<UUID, List<ActeMedical>> entry : actesParbBeneficiaire.entrySet()) {
            List<ActeMedical> actesbeneficiaire = entry.getValue();
            BigDecimal montantBeneficiaire = BigDecimal.ZERO;
            int nombreActesBeneficiaire = actesbeneficiaire.size();

            ActeMedical premierActe = actesbeneficiaire.get(0);
            String nom = "";
            String prenom = "";
            String numeroCarte = "";

            if (premierActe.getAdherent() != null) {
                nom = premierActe.getAdherent().getNom();
                prenom = premierActe.getAdherent().getPrenom();
                numeroCarte = premierActe.getAdherent().getMatricule();
            } else if (premierActe.getPersonneACharge() != null) {
                nom = premierActe.getPersonneACharge().getNom();
                prenom = premierActe.getPersonneACharge().getPrenom();
                numeroCarte = premierActe.getPersonneACharge().getAdherent().getMatricule();
            }

            for (ActeMedical acte : actesbeneficiaire) {
                montantBeneficiaire = montantBeneficiaire.add(acte.getPartMutuelle());
            }

            LigneBordereau ligne = new LigneBordereau();
            ligne.setBordereau(bordereau);
            ligne.setBeneficiaireId(entry.getKey());
            ligne.setBeneficiaireNom(nom);
            ligne.setBeneficiairePrenom(prenom);
            ligne.setNumeroCarte(numeroCarte);
            ligne.setNombreActes(nombreActesBeneficiaire);
            ligne.setMontantTotal(montantBeneficiaire);

            bordereau.getLignes().add(ligne);

            montantTotalPrisEnCharge = montantTotalPrisEnCharge.add(montantBeneficiaire);
            nombreActes += nombreActesBeneficiaire;
        }

        bordereau.setMontantTotal(montantTotalPrisEnCharge);
        bordereau.setNombreActes(nombreActes);

        return bordereau;
    }

    /**
     * Soumet un bordereau (passe du statut BROUILLON à ENVOYE)
     */
    @Transactional
    public BordereauResponse soumettreBordereau(UUID bordereauId) {
        UUID mutuelleId = getCurrentMutuelleId();

        Bordereau bordereau = bordereauRepository.findById(bordereauId)
                .orElseThrow(() -> new ResourceNotFoundException("Bordereau non trouvé"));

        // Vérifier que le bordereau appartient à la mutuelle
        if (!bordereau.getMutuelle().getId().equals(mutuelleId)) {
            throw new IllegalStateException("Ce bordereau n'appartient pas à votre mutuelle");
        }

        // Vérifier que le bordereau est en statut BROUILLON
        if (bordereau.getStatut() != StatutBordereau.BROUILLON) {
            throw new IllegalStateException("Seul un bordereau en brouillon peut être soumis");
        }

        // Mettre à jour le statut
        bordereau.setStatut(StatutBordereau.ENVOYE);
        bordereau.setDateEnvoi(LocalDateTime.now());

        bordereau = bordereauRepository.save(bordereau);

        return BordereauResponse.fromEntity(bordereau);
    }

    /**
     * Génère une référence unique pour le bordereau
     */
    private String genererReference(Mutuelle mutuelle, CentreSante centreSante) {
        String codeMutuelle = (mutuelle.getCode() != null && !mutuelle.getCode().trim().isEmpty())
                ? mutuelle.getCode().trim()
                : "MUT";
        String codeCentre = (centreSante.getCode() != null && !centreSante.getCode().trim().isEmpty())
                ? centreSante.getCode().trim()
                : "CS";
        String annee = String.valueOf(Year.now().getValue());
        String sequence = String.format("%06d", System.currentTimeMillis() % 1000000);
        return String.format("BRD-%s-%s-%s-%s", codeMutuelle, codeCentre, annee, sequence);
    }

    /**
     * Liste les bordereaux avec filtres
     */
    public Page<BordereauResponse> getBordereaux(
            UUID centreSanteId,
            StatutBordereau statut,
            LocalDate dateDebut,
            LocalDate dateFin,
            Pageable pageable) {
        UUID mutuelleId = getCurrentMutuelleId();

        Page<Bordereau> bordereaux = bordereauRepository.findByMutuelleIdWithFilters(
                mutuelleId,
                centreSanteId,
                statut,
                dateDebut,
                dateFin,
                pageable);

        return bordereaux.map(BordereauResponse::fromEntitySansLignes);
    }

    /**
     * Récupère le détail d'un bordereau
     */
    public BordereauResponse getBordereau(UUID bordereauId) {
        UUID mutuelleId = getCurrentMutuelleId();

        Bordereau bordereau = bordereauRepository.findByIdAndMutuelleId(bordereauId, mutuelleId)
                .orElseThrow(() -> new EntityNotFoundException("Bordereau non trouvé"));

        return BordereauResponse.fromEntity(bordereau);
    }

    /**
     * Approuve un bordereau (ENVOYE -> VALIDE)
     * Change également tous les actes liés de EN_ATTENTE à VALIDE
     */
    @Transactional
    public BordereauResponse approuverBordereau(UUID bordereauId) {
        UUID mutuelleId = getCurrentMutuelleId();

        Bordereau bordereau = bordereauRepository.findByIdAndMutuelleId(bordereauId, mutuelleId)
                .orElseThrow(() -> new EntityNotFoundException("Bordereau non trouvé"));

        if (bordereau.getStatut() != StatutBordereau.ENVOYE) {
            throw new IllegalStateException("Seul un bordereau envoyé peut être approuvé");
        }

        // Mettre à jour le statut du bordereau
        bordereau.setStatut(StatutBordereau.VALIDE);
        bordereau.setDateValidation(LocalDateTime.now());

        // Mettre à jour tous les actes liés : EN_ATTENTE -> VALIDE
        List<ActeMedical> actesLies = acteMedicalRepository.findActesForBordereau(
                bordereau.getCentreSante().getId(),
                mutuelleId,
                StatutActeMedical.EN_ATTENTE,
                bordereau.getDateDebut(),
                bordereau.getDateFin());

        for (ActeMedical acte : actesLies) {
            acte.setStatut(StatutActeMedical.VALIDE);
        }

        acteMedicalRepository.saveAll(actesLies);
        bordereauRepository.save(bordereau);

        return BordereauResponse.fromEntity(bordereau);
    }

    /**
     * Rejette un bordereau (ENVOYE -> REJETE)
     * Remet tous les actes liés à EN_ATTENTE
     */
    @Transactional
    public BordereauResponse rejeterBordereau(UUID bordereauId, RejetBordereauRequest request) {
        UUID mutuelleId = getCurrentMutuelleId();

        Bordereau bordereau = bordereauRepository.findByIdAndMutuelleId(bordereauId, mutuelleId)
                .orElseThrow(() -> new EntityNotFoundException("Bordereau non trouvé"));

        if (bordereau.getStatut() != StatutBordereau.ENVOYE) {
            throw new IllegalStateException("Seul un bordereau envoyé peut être rejeté");
        }

        // Mettre à jour le statut du bordereau
        bordereau.setStatut(StatutBordereau.REJETE);
        bordereau.setDateRejet(LocalDateTime.now());
        bordereau.setMotifRejet(request.motifRejet());

        // Les actes restent EN_ATTENTE (ils l'étaient déjà)
        // Pas besoin de les modifier car ils peuvent être inclus dans un nouveau
        // bordereau

        bordereauRepository.save(bordereau);

        return BordereauResponse.fromEntity(bordereau);
    }

    /**
     * Enregistre un paiement sur un bordereau
     * Seul un bordereau VALIDE peut être payé
     */
    @Transactional
    public BordereauResponse enregistrerPaiement(UUID bordereauId, PaiementBordereauRequest request) {
        UUID mutuelleId = getCurrentMutuelleId();
        User user = getCurrentUser();

        Bordereau bordereau = bordereauRepository.findByIdAndMutuelleId(bordereauId, mutuelleId)
                .orElseThrow(() -> new EntityNotFoundException("Bordereau non trouvé"));

        // Vérifier que le bordereau est VALIDE ou PARTIELLEMENT_PAYE
        if (bordereau.getStatut() != StatutBordereau.VALIDE &&
                bordereau.getStatut() != StatutBordereau.PARTIELLEMENT_PAYE) {
            throw new IllegalStateException(
                    "Seul un bordereau validé peut être payé. Statut actuel : " + bordereau.getStatut());
        }

        // Vérifier que le paiement ne dépasse pas le montant restant
        BigDecimal montantRestant = bordereau.getMontantRestant();
        if (montantRestant.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalStateException("Ce bordereau est déjà entièrement remboursé");
        }

        if (request.montantPaye().compareTo(montantRestant) > 0) {
            throw new IllegalArgumentException(
                    "Le montant du paiement (" + request.montantPaye() +
                            ") dépasse le montant restant (" + montantRestant + ")");
        }

        // Créer le paiement
        PaiementBordereau paiement = new PaiementBordereau();
        paiement.setBordereau(bordereau);
        paiement.setMontantPaye(request.montantPaye());
        paiement.setModePaiement(request.modePaiement());
        paiement.setReferencePaiement(request.referencePaiement());
        paiement.setCommentaire(request.commentaire());
        paiement.setCreatedBy(user);

        paiementBordereauRepository.save(paiement);

        // Mettre à jour le montant payé du bordereau
        BigDecimal nouveauMontantPaye = bordereau.getMontantPaye().add(request.montantPaye());
        bordereau.setMontantPaye(nouveauMontantPaye);

        // Vérifier si le bordereau est complètement payé (ou presque, pour gérer les
        // arrondis)
        if (nouveauMontantPaye.compareTo(bordereau.getMontantTotal()) >= 0) {
            // Bordereau complètement remboursé
            bordereau.setStatut(StatutBordereau.REMBOURSE);
            bordereau.setDateRemboursement(LocalDateTime.now());

            // Mettre à jour tous les actes liés : VALIDE -> REMBOURSE
            List<ActeMedical> actesLies = acteMedicalRepository.findActesForBordereau(
                    bordereau.getCentreSante().getId(),
                    mutuelleId,
                    StatutActeMedical.VALIDE,
                    bordereau.getDateDebut(),
                    bordereau.getDateFin());

            for (ActeMedical acte : actesLies) {
                acte.setStatut(StatutActeMedical.REMBOURSE);
            }

            acteMedicalRepository.saveAll(actesLies);
        } else {
            // Paiement partiel
            bordereau.setStatut(StatutBordereau.PARTIELLEMENT_PAYE);
        }

        // Sauvegarder le bordereau avec le nouveau statut et montant
        Bordereau bordereauSaved = bordereauRepository.save(bordereau);

        // Flush pour persister immédiatement
        entityManager.flush();

        // Rafraîchir pour charger les paiements
        entityManager.refresh(bordereauSaved);

        return BordereauResponse.fromEntity(bordereauSaved);
    }

    /**
     * Récupère l'historique des paiements d'un bordereau
     */
    public List<PaiementBordereauResponse> getPaiements(UUID bordereauId) {
        UUID mutuelleId = getCurrentMutuelleId();

        // Vérifier que le bordereau appartient à la mutuelle
        bordereauRepository.findByIdAndMutuelleId(bordereauId, mutuelleId)
                .orElseThrow(() -> new EntityNotFoundException("Bordereau non trouvé"));

        List<PaiementBordereau> paiements = paiementBordereauRepository
                .findByBordereauIdOrderByDatePaiementDesc(bordereauId);

        return paiements.stream()
                .map(PaiementBordereauResponse::fromEntity)
                .collect(Collectors.toList());
    }
}
