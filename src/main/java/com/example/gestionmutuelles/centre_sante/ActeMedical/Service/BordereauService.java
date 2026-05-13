package com.example.gestionmutuelles.centre_sante.ActeMedical.Service;

import com.example.gestionmutuelles.Entity.CentreSante;
import com.example.gestionmutuelles.Entity.Mutuelle;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.Repository.CotisationRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Mutuelle.Convention.Repository.ConventionRepository;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.ActeMedical;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.Bordereau;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Entity.LigneBordereau;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutActeMedical;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Enum.StatutBordereau;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Repository.ActeMedicalRepository;
import com.example.gestionmutuelles.centre_sante.ActeMedical.Repository.BordereauRepository;
import com.example.gestionmutuelles.centre_sante.ActeMedical.dto.BordereauMultipleResponse;
import com.example.gestionmutuelles.centre_sante.ActeMedical.dto.BordereauRequest;
import com.example.gestionmutuelles.centre_sante.ActeMedical.dto.BordereauResponse;
import com.example.gestionmutuelles.centre_sante.ActeMedical.dto.MutuelleIgnoreeInfo;
import com.example.gestionmutuelles.centre_sante.CentreSanteRepository;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BordereauService {

        private final BordereauRepository bordereauRepository;
        private final ActeMedicalRepository acteMedicalRepository;
        private final CentreSanteRepository centreSanteRepository;
        private final MutuelleRepository mutuelleRepository;
        private final ConventionRepository conventionRepository;

        public BordereauService(
                        BordereauRepository bordereauRepository,
                        ActeMedicalRepository acteMedicalRepository,
                        CentreSanteRepository centreSanteRepository,
                        MutuelleRepository mutuelleRepository,
                        ConventionRepository conventionRepository) {
                this.bordereauRepository = bordereauRepository;
                this.acteMedicalRepository = acteMedicalRepository;
                this.centreSanteRepository = centreSanteRepository;
                this.mutuelleRepository = mutuelleRepository;
                this.conventionRepository = conventionRepository;
        }

        /**
         * Génère un ou plusieurs bordereaux selon la requête
         * 
         * Si mutuelleId est fourni : génère un bordereau pour cette mutuelle uniquement
         * (retourne BordereauResponse)
         * Si mutuelleId est null : génère des bordereaux pour toutes les mutuelles
         * (retourne BordereauMultipleResponse)
         * 
         * @return Object qui peut être soit BordereauResponse soit
         *         BordereauMultipleResponse
         */
        @Transactional
        public Object genererBordereaux(BordereauRequest request, UUID centreSanteId) {
                // Validation commune
                if (request.dateFin().isBefore(request.dateDebut())) {
                        throw new IllegalArgumentException("La date de fin doit être après la date de début");
                }

                CentreSante centreSante = centreSanteRepository.findById(centreSanteId)
                                .orElseThrow(() -> new ResourceNotFoundException("Centre de santé non trouvé"));

                // CAS 1 : Mutuelle spécifiée - comportement actuel
                if (request.mutuelleId() != null) {
                        return genererBordereauUnique(request, centreSante, centreSanteId);
                }

                // CAS 2 : Aucune mutuelle - génération multiple
                return genererBordereauxMultiples(request, centreSante, centreSanteId);
        }

        /**
         * CAS 1 : Génère un bordereau pour une mutuelle spécifique
         */
        @Transactional
        public BordereauResponse genererBordereauUnique(BordereauRequest request, CentreSante centreSante,
                        UUID centreSanteId) {
                Mutuelle mutuelle = mutuelleRepository.findById(request.mutuelleId())
                                .orElseThrow(() -> new ResourceNotFoundException("Mutuelle non trouvée"));

                // Vérifier qu'il n'existe pas déjà un bordereau avec chevauchement de dates
                List<Bordereau> chevauchements = bordereauRepository.findChevauchement(
                                centreSanteId, request.mutuelleId(), request.dateDebut(), request.dateFin());

                if (!chevauchements.isEmpty()) {
                        throw new IllegalArgumentException(
                                        "Un bordereau existe déjà pour cette mutuelle avec des dates qui se chevauchent : "
                                                        +
                                                        chevauchements.get(0).getReference());
                }

                // Récupérer les actes EN_ATTENTE pour cette mutuelle et cette période
                List<ActeMedical> actes = acteMedicalRepository.findActesForBordereau(
                                centreSanteId,
                                request.mutuelleId(),
                                StatutActeMedical.EN_ATTENTE,
                                request.dateDebut(),
                                request.dateFin());

                if (actes.isEmpty()) {
                        throw new IllegalArgumentException(
                                        "Aucun acte médical en attente trouvé pour cette mutuelle sur la période spécifiée");
                }

                // Créer le bordereau
                Bordereau bordereau = creerBordereau(centreSante, mutuelle, request.dateDebut(), request.dateFin(),
                                actes, centreSanteId);
                Bordereau saved = bordereauRepository.save(bordereau);

                return BordereauResponse.fromEntity(saved);
        }

        /**
         * CAS 2 : Génère des bordereaux pour toutes les mutuelles ayant des actes sur
         * la période
         */
        @Transactional
        public BordereauMultipleResponse genererBordereauxMultiples(BordereauRequest request, CentreSante centreSante,
                        UUID centreSanteId) {
                // Récupérer toutes les mutuelles distinctes avec des actes EN_ATTENTE sur la
                // période
                List<Mutuelle> mutuelles = acteMedicalRepository.findDistinctMutuellesWithActes(
                                centreSanteId,
                                StatutActeMedical.EN_ATTENTE,
                                request.dateDebut(),
                                request.dateFin());

                System.out.println("🔍 Nombre de mutuelles trouvées: " + mutuelles.size());
                for (Mutuelle m : mutuelles) {
                        System.out.println("  - Mutuelle: " + m.getNom() + " (ID: " + m.getId() + ")");
                }

                if (mutuelles.isEmpty()) {
                        throw new IllegalArgumentException(
                                        "Aucune mutuelle avec des actes en attente trouvée sur la période spécifiée");
                }

                List<BordereauResponse> bordereaux_crees = new ArrayList<>();
                List<MutuelleIgnoreeInfo> mutuelles_ignorees = new ArrayList<>();
                int actes_traites = 0;
                BigDecimal montant_total = BigDecimal.ZERO;

                // Traiter chaque mutuelle
                for (Mutuelle mutuelle : mutuelles) {
                        System.out.println("🔄 Traitement de la mutuelle: " + mutuelle.getNom());
                        try {
                                // Vérifier le chevauchement
                                List<Bordereau> chevauchements = bordereauRepository.findChevauchement(
                                                centreSanteId, mutuelle.getId(), request.dateDebut(),
                                                request.dateFin());

                                if (!chevauchements.isEmpty()) {
                                        // Mutuelle ignorée - bordereau existe déjà
                                        System.out.println("  ⚠️ Bordereau existe déjà pour " + mutuelle.getNom());
                                        Bordereau existant = chevauchements.get(0);
                                        mutuelles_ignorees.add(new MutuelleIgnoreeInfo(
                                                        mutuelle.getId(),
                                                        mutuelle.getNom(),
                                                        mutuelle.getCode(),
                                                        "Un bordereau existe déjà pour cette période",
                                                        existant.getReference(),
                                                        existant.getId(),
                                                        existant.getDateDebut(),
                                                        existant.getDateFin()));
                                        continue;
                                }

                                // Récupérer les actes pour cette mutuelle
                                List<ActeMedical> actes = acteMedicalRepository.findActesForBordereau(
                                                centreSanteId,
                                                mutuelle.getId(),
                                                StatutActeMedical.EN_ATTENTE,
                                                request.dateDebut(),
                                                request.dateFin());

                                System.out.println("  📋 Nombre d'actes trouvés: " + actes.size());

                                if (actes.isEmpty()) {
                                        // Mutuelle ignorée - aucun acte (normalement ne devrait pas arriver)
                                        System.out.println("  ⚠️ Aucun acte pour " + mutuelle.getNom());
                                        mutuelles_ignorees.add(new MutuelleIgnoreeInfo(
                                                        mutuelle.getId(),
                                                        mutuelle.getNom(),
                                                        mutuelle.getCode(),
                                                        "Aucun acte en attente trouvé pour cette période",
                                                        null,
                                                        null,
                                                        request.dateDebut(),
                                                        request.dateFin()));
                                        continue;
                                }

                                // Créer le bordereau
                                Bordereau bordereau = creerBordereau(centreSante, mutuelle, request.dateDebut(),
                                                request.dateFin(), actes, centreSanteId);
                                Bordereau saved = bordereauRepository.save(bordereau);

                                System.out.println("  ✅ Bordereau créé: " + saved.getReference() + " pour "
                                                + mutuelle.getNom());

                                bordereaux_crees.add(BordereauResponse.fromEntity(saved));
                                actes_traites += saved.getNombreActes();
                                montant_total = montant_total.add(saved.getMontantTotal());

                        } catch (Exception e) {
                                // En cas d'erreur pour une mutuelle, l'ignorer et continuer
                                System.out.println("  ❌ Erreur pour " + mutuelle.getNom() + ": " + e.getMessage());
                                e.printStackTrace();
                                mutuelles_ignorees.add(new MutuelleIgnoreeInfo(
                                                mutuelle.getId(),
                                                mutuelle.getNom(),
                                                mutuelle.getCode(),
                                                "Erreur lors de la génération : " + e.getMessage(),
                                                null,
                                                null,
                                                request.dateDebut(),
                                                request.dateFin()));
                        }
                }

                System.out.println("📊 Résumé: " + bordereaux_crees.size() + " bordereau(x) créé(s), "
                                + mutuelles_ignorees.size() + " mutuelle(s) ignorée(s)");

                // Construire la réponse
                BordereauMultipleResponse.StatistiquesGeneration stats = new BordereauMultipleResponse.StatistiquesGeneration(
                                mutuelles.size(),
                                bordereaux_crees.size(),
                                mutuelles_ignorees.size(),
                                actes_traites,
                                montant_total);

                String message = String.format("%d bordereau(x) créé(s), %d mutuelle(s) ignorée(s)",
                                bordereaux_crees.size(), mutuelles_ignorees.size());

                return new BordereauMultipleResponse(
                                true,
                                message,
                                bordereaux_crees,
                                mutuelles_ignorees,
                                stats);
        }

        /**
         * Méthode privée pour créer un bordereau à partir des données
         */
        private Bordereau creerBordereau(CentreSante centreSante, Mutuelle mutuelle,
                        LocalDate dateDebut, LocalDate dateFin,
                        List<ActeMedical> actes, UUID centreSanteId) {

                Bordereau bordereau = new Bordereau();
                bordereau.setReference(genererReference(centreSanteId));
                bordereau.setCentreSante(centreSante);
                bordereau.setMutuelle(mutuelle);
                bordereau.setDateDebut(dateDebut);
                bordereau.setDateFin(dateFin);
                bordereau.setStatut(StatutBordereau.BROUILLON);

                // Grouper les actes par bénéficiaire et créer les lignes
                Map<UUID, List<ActeMedical>> actesParBeneficiaire = new HashMap<>();

                for (ActeMedical acte : actes) {
                        UUID beneficiaireId = acte.getAdherent() != null
                                        ? acte.getAdherent().getId()
                                        : acte.getPersonneACharge().getId();
                        actesParBeneficiaire.computeIfAbsent(beneficiaireId, k -> new ArrayList<>()).add(acte);
                }

                BigDecimal montantTotalBordereau = BigDecimal.ZERO;
                int nombreActesTotal = actes.size();

                for (Map.Entry<UUID, List<ActeMedical>> entry : actesParBeneficiaire.entrySet()) {
                        List<ActeMedical> actesBeneficiaire = entry.getValue();
                        ActeMedical premierActe = actesBeneficiaire.get(0);

                        // Calculer le montant total pour ce bénéficiaire
                        BigDecimal montantBeneficiaire = actesBeneficiaire.stream()
                                        .map(ActeMedical::getPartMutuelle)
                                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                        montantTotalBordereau = montantTotalBordereau.add(montantBeneficiaire);

                        // Récupérer les infos du bénéficiaire
                        String nom, prenom, numeroCarte;
                        if (premierActe.getAdherent() != null) {
                                nom = premierActe.getAdherent().getNom();
                                prenom = premierActe.getAdherent().getPrenom();
                                numeroCarte = premierActe.getAdherent().getMatricule();
                        } else {
                                nom = premierActe.getPersonneACharge().getNom();
                                prenom = premierActe.getPersonneACharge().getPrenom();
                                numeroCarte = premierActe.getPersonneACharge().getAdherent() != null
                                                ? premierActe.getPersonneACharge().getAdherent().getMatricule() + "-" +
                                                                premierActe.getPersonneACharge().getId().toString()
                                                                                .substring(0, 8)
                                                : premierActe.getPersonneACharge().getId().toString();
                        }

                        // Créer la ligne
                        LigneBordereau ligne = new LigneBordereau();
                        ligne.setBeneficiaireId(entry.getKey());
                        ligne.setBeneficiaireNom(nom);
                        ligne.setBeneficiairePrenom(prenom);
                        ligne.setNumeroCarte(numeroCarte);
                        ligne.setNombreActes(actesBeneficiaire.size());
                        ligne.setMontantTotal(montantBeneficiaire);

                        bordereau.addLigne(ligne);
                }

                bordereau.setNombreActes(nombreActesTotal);
                bordereau.setMontantTotal(montantTotalBordereau);

                return bordereau;
        }

        /**
         * Liste les bordereaux avec filtres
         */
        public Page<BordereauResponse> getBordereaux(
                        UUID centreSanteId,
                        UUID mutuelleId,
                        StatutBordereau statut,
                        LocalDate dateDebut,
                        LocalDate dateFin,
                        Pageable pageable) {

                return bordereauRepository.findByCentreSanteIdWithFilters(
                                centreSanteId, mutuelleId, statut, dateDebut, dateFin, pageable)
                                .map(bordereau -> {
                                        // Récupérer le délai contractuel de la convention
                                        Integer delai = conventionRepository
                                                        .findConventionActiveByMutuelleAndCentre(
                                                                        bordereau.getMutuelle().getId(), centreSanteId)
                                                        .map(convention -> convention.getDelaiContractuel())
                                                        .orElse(null);
                                        return BordereauResponse.fromEntitySansLignes(bordereau, delai);
                                });
        }

        /**
         * Récupère un bordereau par son ID avec tous les détails
         */
        public BordereauResponse getBordereau(UUID bordereauId, UUID centreSanteId) {
                Bordereau bordereau = bordereauRepository.findByIdAndCentreSanteId(bordereauId, centreSanteId)
                                .orElseThrow(() -> new ResourceNotFoundException("Bordereau non trouvé"));

                // Récupérer le délai contractuel de la convention
                Integer delai = conventionRepository
                                .findConventionActiveByMutuelleAndCentre(bordereau.getMutuelle().getId(), centreSanteId)
                                .map(convention -> convention.getDelaiContractuel())
                                .orElse(null);

                return BordereauResponse.fromEntity(bordereau, delai);
        }

        /**
         * Envoie un bordereau (change le statut de BROUILLON à ENVOYE)
         */
        @Transactional
        public BordereauResponse envoyerBordereau(UUID bordereauId, UUID centreSanteId) {
                Bordereau bordereau = bordereauRepository.findByIdAndCentreSanteId(bordereauId, centreSanteId)
                                .orElseThrow(() -> new ResourceNotFoundException("Bordereau non trouvé"));

                if (bordereau.getStatut() != StatutBordereau.BROUILLON) {
                        throw new IllegalArgumentException(
                                        "Seuls les bordereaux en statut BROUILLON peuvent être envoyés. Statut actuel : "
                                                        +
                                                        bordereau.getStatut());
                }

                bordereau.setStatut(StatutBordereau.ENVOYE);
                bordereau.setDateEnvoi(LocalDateTime.now());

                Bordereau saved = bordereauRepository.save(bordereau);

                return BordereauResponse.fromEntity(saved);
        }

        /**
         * Génère une référence unique pour le bordereau
         */
        private String genererReference(UUID centreSanteId) {
                int annee = Year.now().getValue();
                Long count = bordereauRepository.countByCentreSanteIdAndAnnee(centreSanteId, annee);
                int numero = count.intValue() + 1;

                return String.format("BRD-%d-%04d", annee, numero);
        }
}
