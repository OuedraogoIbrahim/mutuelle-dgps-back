package com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.service;

import com.example.gestionmutuelles.Entity.*;
import com.example.gestionmutuelles.Entity.Repository.*;
import com.example.gestionmutuelles.Enum.StatutBordereauInterMutualite;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.UserRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutActeMedical;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Repository.ActeMedicalInterMutualiteRepository;
import com.example.gestionmutuelles.centre_sante.ActeMedical.dto.*;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BordereauInterMutuelleService {

    private final BordereauInterMutualiteRepository bordereauRepository;
    private final LigneBordereauInterMutualiteRepository ligneBordereauRepository;
    private final PaiementBordereauInterMutualiteRepository paiementBordereauRepository;
    private final ActeMedicalInterMutualiteRepository acteMedicalInterMutualiteRepository;
    private final MutuelleRepository mutuelleRepository;
    private final UserRepository userRepository;

    public BordereauInterMutuelleService(
            BordereauInterMutualiteRepository bordereauRepository,
            LigneBordereauInterMutualiteRepository ligneBordereauRepository,
            PaiementBordereauInterMutualiteRepository paiementBordereauRepository,
            ActeMedicalInterMutualiteRepository acteMedicalInterMutualiteRepository,
            MutuelleRepository mutuelleRepository,
            UserRepository userRepository) {
        this.bordereauRepository = bordereauRepository;
        this.ligneBordereauRepository = ligneBordereauRepository;
        this.paiementBordereauRepository = paiementBordereauRepository;
        this.acteMedicalInterMutualiteRepository = acteMedicalInterMutualiteRepository;
        this.mutuelleRepository = mutuelleRepository;
        this.userRepository = userRepository;
    }

    /**
     * Récupère l'utilisateur connecté
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (User) authentication.getPrincipal();
    }

    /**
     * Récupère l'ID de la mutuelle de l'utilisateur connecté
     */
    private UUID getCurrentMutuelleId() {
        User user = getCurrentUser();
        if (user.getMutuelleId() == null) {
            throw new RuntimeException("Aucune mutuelle associée à ce compte");
        }
        return user.getMutuelleId();
    }

    /**
     * Génère un bordereau inter-mutuelle pour les actes EN_ATTENTE sur la période
     * La mutuelle connectée est la mutuelle PRESTATAIRE (créancière)
     */
    @Transactional
    public BordereauInterMutuelleResponse genererBordereau(BordereauInterMutuelleRequest request) {
        UUID mutuellePrestaireId = getCurrentMutuelleId();

        Mutuelle mutuellePrestataire = mutuelleRepository.findById(mutuellePrestaireId)
                .orElseThrow(() -> new ResourceNotFoundException("Mutuelle prestataire non trouvée"));

        // Récupérer les actes inter-mutuelles EN_ATTENTE où cette mutuelle est
        // prestataire
        List<ActeMedicalInterMutualite> actes = acteMedicalInterMutualiteRepository
                .findByMutuellePrestaireIdAndStatut(
                        mutuellePrestaireId,
                        StatutActeMedical.EN_ATTENTE,
                        request.dateDebut(),
                        request.dateFin());

        if (actes.isEmpty()) {
            throw new IllegalStateException("Aucun acte inter-mutuelle en attente pour la période spécifiée");
        }

        // Grouper les actes par mutuelle bénéficiaire
        java.util.Map<UUID, List<ActeMedicalInterMutualite>> actesByMutuelleBeneficiaire = actes.stream()
                .collect(Collectors.groupingBy(ActeMedicalInterMutualite::getMutuelleBeneficiaireId));

        // Créer un bordereau pour chaque mutuelle bénéficiaire
        // Pour simplifier, on prend les actes du premier groupe (en général une seule
        // mutuelle bénéficiaire)
        UUID firstBeneficiaireId = actesByMutuelleBeneficiaire.keySet().iterator().next();
        List<ActeMedicalInterMutualite> actesForBordereau = actesByMutuelleBeneficiaire.get(firstBeneficiaireId);

        // Récupérer la mutuelle bénéficiaire
        Mutuelle mutuelleBeneficiaire = mutuelleRepository.findById(firstBeneficiaireId)
                .orElseThrow(() -> new ResourceNotFoundException("Mutuelle bénéficiaire non trouvée"));

        // ⚠️ VÉRIFIER les chevauchements de dates
        // Deux bordereaux entre les mêmes mutuelles ne peuvent pas avoir des périodes
        // qui se chevauchent
        // SAUF si l'un des bordereaux existants est REJETE
        List<BordereauInterMutualite> cheavauchementsExistants = bordereauRepository.findChevauchement(
                mutuellePrestaireId,
                firstBeneficiaireId,
                request.dateDebut(),
                request.dateFin());

        if (!cheavauchementsExistants.isEmpty()) {
            throw new IllegalStateException(
                    "Impossible de créer un bordereau pour cette période: " +
                            "un bordereau existe déjà avec une période chevauchante (entre " +
                            request.dateDebut() + " et " + request.dateFin() + "). " +
                            "Attendez que le bordereau existant soit rejeté ou complètement payé.");
        }

        // Créer le bordereau
        BordereauInterMutualite bordereau = new BordereauInterMutualite();
        bordereau.setMutuelleCreanciere(mutuellePrestataire); // Prestataire (créancière)
        bordereau.setMutuelleDébitrice(mutuelleBeneficiaire); // Bénéficiaire (débitrice)
        bordereau.setDateCreation(LocalDate.now());
        bordereau.setDateDebut(request.dateDebut());
        bordereau.setDateFin(request.dateFin());
        bordereau.setStatut(StatutBordereauInterMutualite.BROUILLON);
        bordereau.setReference(genererReference(mutuellePrestataire));
        bordereau.setNombreActes(actesForBordereau.size());

        // Créer les lignes du bordereau et calculer le montant total
        BigDecimal montantTotal = BigDecimal.ZERO;

        for (ActeMedicalInterMutualite acte : actesForBordereau) {
            LigneBordereauInterMutualite ligne = new LigneBordereauInterMutualite();
            ligne.setBordereau(bordereau);
            ligne.setActe(acte);
            ligne.setMontant(acte.getPartMutuelle() != null ? acte.getPartMutuelle() : BigDecimal.ZERO);

            bordereau.addLigne(ligne);
            montantTotal = montantTotal.add(ligne.getMontant());
        }

        bordereau.setMontantTotal(montantTotal);

        // Sauvegarder le bordereau
        BordereauInterMutualite savedBordereau = bordereauRepository.save(bordereau);

        return BordereauInterMutuelleResponse.fromEntity(savedBordereau);
    }

    /**
     * Récupère un bordereau spécifique (accessible par prestataire ou bénéficiaire)
     */
    public BordereauInterMutuelleResponse getBordereau(UUID bordereauId) {
        BordereauInterMutualite bordereau = bordereauRepository.findById(bordereauId)
                .orElseThrow(() -> new ResourceNotFoundException("Bordereau non trouvé"));

        // Vérifier que l'utilisateur peut accéder ce bordereau
        UUID mutuelleId = getCurrentMutuelleId();
        if (!bordereau.getMutuelleCreanciere().getId().equals(mutuelleId) &&
                !bordereau.getMutuelleDébitrice().getId().equals(mutuelleId)) {
            throw new RuntimeException("Accès non autorisé à ce bordereau");
        }

        return BordereauInterMutuelleResponse.fromEntity(bordereau);
    }

    /**
     * Liste les bordereaux créés par la mutuelle (role PRESTATAIRE)
     * Bordereaux où la mutuelle connectée est créancière
     */
    public Page<BordereauInterMutuelleResponse> getBordereauPrestataire(
            StatutBordereauInterMutualite statut,
            UUID mutuelleDébitrice,
            LocalDate dateDebut,
            LocalDate dateFin,
            Pageable pageable) {
        UUID mutuelleId = getCurrentMutuelleId();

        Page<BordereauInterMutualite> bordereaux = bordereauRepository.findByMutuelleCreanciere(
                mutuelleId,
                statut,
                mutuelleDébitrice,
                dateDebut,
                dateFin,
                pageable);

        return bordereaux.map(BordereauInterMutuelleResponse::fromEntity);
    }

    /**
     * Liste les bordereaux reçus par la mutuelle (role BENEFICIAIRE)
     * Bordereaux où la mutuelle connectée est débitrice
     * 
     * ⚠️ IMPORTANT: Si vous appelez avec ?statut=SOUMIS, vous ne verrez QUE les
     * bordereaux en SOUMIS.
     * Pour voir TOUS les bordereaux (SOUMIS, VALIDE, PARTIELLEMENT_PAYE, REJETE,
     * REMBOURSE),
     * appelez SANS le paramètre statut:
     * GET /bordereaux/beneficiaire (sans ?statut=...)
     * 
     * Ensuite, vous pouvez filtrer par statut pour voir des catégories spécifiques:
     * GET /bordereaux/beneficiaire?statut=VALIDE (pour payer)
     * GET /bordereaux/beneficiaire?statut=PARTIELLEMENT_PAYE (paiements
     * additionnels)
     * GET /bordereaux/beneficiaire?statut=REJETE (rejetés)
     */
    public Page<BordereauInterMutuelleResponse> getBordereauBeneficiaire(
            StatutBordereauInterMutualite statut,
            UUID mutuelleCreanciere,
            LocalDate dateDebut,
            LocalDate dateFin,
            Pageable pageable) {
        UUID mutuelleId = getCurrentMutuelleId();

        Page<BordereauInterMutualite> bordereaux = bordereauRepository.findByMutuelleDébitrice(
                mutuelleId,
                statut,
                mutuelleCreanciere,
                dateDebut,
                dateFin,
                pageable);

        return bordereaux.map(BordereauInterMutuelleResponse::fromEntity);
    }

    /**
     * Liste les bordereaux (filtrés par mutuelle et critères optionnels)
     * 
     * @deprecated Utiliser getBordereauPrestataire() ou getBordereauBeneficiaire()
     *             à la place
     */
    @Deprecated(forRemoval = false)
    public Page<BordereauInterMutuelleResponse> getBordereaux(
            StatutBordereauInterMutualite statut,
            UUID mutuelleDébitrice,
            LocalDate dateDebut,
            LocalDate dateFin,
            Pageable pageable) {
        // Garder pour compatibilité arrière
        return getBordereauPrestataire(statut, mutuelleDébitrice, dateDebut, dateFin, pageable);
    }

    /**
     * Soumet un bordereau (BROUILLON -> SOUMIS)
     */
    @Transactional
    public BordereauInterMutuelleResponse soumettreBordereau(UUID bordereauId) {
        BordereauInterMutualite bordereau = bordereauRepository.findById(bordereauId)
                .orElseThrow(() -> new ResourceNotFoundException("Bordereau non trouvé"));

        // Vérifier que c'est la mutuelle prestataire
        if (!bordereau.getMutuelleCreanciere().getId().equals(getCurrentMutuelleId())) {
            throw new RuntimeException("Seul le prestataire peut soumettre le bordereau");
        }

        if (!bordereau.getStatut().equals(StatutBordereauInterMutualite.BROUILLON)) {
            throw new IllegalStateException("Seul un bordereau en BROUILLON peut être soumis");
        }

        bordereau.setStatut(StatutBordereauInterMutualite.SOUMIS);
        BordereauInterMutualite updated = bordereauRepository.save(bordereau);

        return BordereauInterMutuelleResponse.fromEntity(updated);
    }

    /**
     * Approuve un bordereau (SOUMIS/ENVOYE -> VALIDE)
     * Seulement la mutuelle bénéficiaire peut approuver
     * Les actes associés passent aussi à VALIDE
     */
    @Transactional
    public BordereauInterMutuelleResponse approuverBordereau(UUID bordereauId) {
        BordereauInterMutualite bordereau = bordereauRepository.findById(bordereauId)
                .orElseThrow(() -> new ResourceNotFoundException("Bordereau non trouvé"));

        // Vérifier que c'est la mutuelle bénéficiaire
        if (!bordereau.getMutuelleDébitrice().getId().equals(getCurrentMutuelleId())) {
            throw new RuntimeException("Seule la mutuelle bénéficiaire peut approuver le bordereau");
        }

        if (!bordereau.getStatut().equals(StatutBordereauInterMutualite.SOUMIS) &&
                !bordereau.getStatut().equals(StatutBordereauInterMutualite.ENVOYE)) {
            throw new IllegalStateException("Le bordereau ne peut pas être approuvé dans cet état");
        }

        bordereau.setStatut(StatutBordereauInterMutualite.VALIDE);
        BordereauInterMutualite updated = bordereauRepository.save(bordereau);

        // Mettre à jour le statut des actes à VALIDE
        mettreAJourStatutActes(bordereau, StatutActeMedical.VALIDE);

        return BordereauInterMutuelleResponse.fromEntity(updated);
    }

    /**
     * Rejette un bordereau (SOUMIS/ENVOYE -> REJETE)
     * Seulement la mutuelle bénéficiaire peut rejeter
     * Les actes associés passent aussi à REJETE
     */
    @Transactional
    public BordereauInterMutuelleResponse rejeterBordereau(UUID bordereauId,
            RejetBordereauInterMutuelleRequest request) {
        BordereauInterMutualite bordereau = bordereauRepository.findById(bordereauId)
                .orElseThrow(() -> new ResourceNotFoundException("Bordereau non trouvé"));

        // Vérifier que c'est la mutuelle bénéficiaire
        if (!bordereau.getMutuelleDébitrice().getId().equals(getCurrentMutuelleId())) {
            throw new RuntimeException("Seule la mutuelle bénéficiaire peut rejeter le bordereau");
        }

        if (!bordereau.getStatut().equals(StatutBordereauInterMutualite.SOUMIS) &&
                !bordereau.getStatut().equals(StatutBordereauInterMutualite.ENVOYE)) {
            throw new IllegalStateException("Le bordereau ne peut pas être rejeté dans cet état");
        }

        bordereau.setStatut(StatutBordereauInterMutualite.REJETE);
        bordereau.setMotifRejet(request.motifRejet());
        BordereauInterMutualite updated = bordereauRepository.save(bordereau);

        // Mettre à jour le statut des actes à REJETE
        mettreAJourStatutActes(bordereau, StatutActeMedical.REJETE);

        return BordereauInterMutuelleResponse.fromEntity(updated);
    }

    /**
     * Enregistre un paiement sur un bordereau (VALIDE ->
     * PARTIELLEMENT_PAYE/REMBOURSE)
     */
    @Transactional
    public BordereauInterMutuelleResponse enregistrerPaiement(UUID bordereauId,
            PaiementBordereauInterMutuelleRequest request) {
        BordereauInterMutualite bordereau = bordereauRepository.findById(bordereauId)
                .orElseThrow(() -> new ResourceNotFoundException("Bordereau non trouvé"));

        // Vérifier que c'est la mutuelle bénéficiaire
        if (!bordereau.getMutuelleDébitrice().getId().equals(getCurrentMutuelleId())) {
            throw new RuntimeException("Seule la mutuelle bénéficiaire peut enregistrer un paiement");
        }

        if (!bordereau.getStatut().equals(StatutBordereauInterMutualite.VALIDE) &&
                !bordereau.getStatut().equals(StatutBordereauInterMutualite.PARTIELLEMENT_PAYE)) {
            throw new IllegalStateException("Seul un bordereau VALIDE ou PARTIELLEMENT_PAYE peut être payé");
        }

        // Créer le paiement
        PaiementBordereauInterMutualite paiement = new PaiementBordereauInterMutualite();
        paiement.setBordereau(bordereau);
        paiement.setMontant(request.montant());
        paiement.setReferencePaiement(request.referencePaiement());
        paiement.setModePaiement(request.modePaiement());
        paiement.setObservations(request.observations());

        paiementBordereauRepository.save(paiement);

        // Mettre à jour le montant payé et le statut
        BigDecimal montantPayeActuel = bordereau.getMontantPaye() != null ? bordereau.getMontantPaye()
                : BigDecimal.ZERO;
        BigDecimal nouveauMontantPaye = montantPayeActuel.add(request.montant());
        bordereau.setMontantPaye(nouveauMontantPaye);

        // Déterminer le nouveau statut
        if (nouveauMontantPaye.compareTo(bordereau.getMontantTotal()) >= 0) {
            bordereau.setStatut(StatutBordereauInterMutualite.REMBOURSE);
            // Mettre à jour le statut des actes à REMBOURSE
            mettreAJourStatutActes(bordereau, StatutActeMedical.REMBOURSE);
        } else {
            bordereau.setStatut(StatutBordereauInterMutualite.PARTIELLEMENT_PAYE);
        }

        BordereauInterMutualite updated = bordereauRepository.save(bordereau);

        return BordereauInterMutuelleResponse.fromEntity(updated);
    }

    /**
     * Mets à jour le statut de tous les actes associés au bordereau
     * Appelée lors du changement de statut du bordereau
     */
    private void mettreAJourStatutActes(BordereauInterMutualite bordereau, StatutActeMedical nouveauStatut) {
        // Récupérer tous les actes associés au bordereau
        List<LigneBordereauInterMutualite> lignes = bordereau.getLignes();

        for (LigneBordereauInterMutualite ligne : lignes) {
            ActeMedicalInterMutualite acte = ligne.getActe();
            acte.setStatut(nouveauStatut);
            acteMedicalInterMutualiteRepository.save(acte);
        }
    }

    /**
     * Récupère l'historique des paiements d'un bordereau
     */
    public List<PaiementBordereauInterMutuelleResponse> getPaiements(UUID bordereauId) {
        // Vérifier l'accès
        BordereauInterMutualite bordereau = bordereauRepository.findById(bordereauId)
                .orElseThrow(() -> new ResourceNotFoundException("Bordereau non trouvé"));

        UUID mutuelleId = getCurrentMutuelleId();
        if (!bordereau.getMutuelleCreanciere().getId().equals(mutuelleId) &&
                !bordereau.getMutuelleDébitrice().getId().equals(mutuelleId)) {
            throw new RuntimeException("Accès non autorisé");
        }

        return paiementBordereauRepository.findByBordereauId(bordereauId).stream()
                .map(PaiementBordereauInterMutuelleResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Génère une référence unique pour le bordereau
     */
    private String genererReference(Mutuelle mutuelle) {
        long count = bordereauRepository.countByMutuelleCreanciere(mutuelle.getId());
        return String.format("BIM-%s-%d-%d",
                mutuelle.getCode(),
                Year.now().getValue(),
                count + 1);
    }
}
