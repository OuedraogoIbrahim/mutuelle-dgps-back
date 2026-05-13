package com.example.gestionmutuelles.COTEMS.Service;

import com.example.gestionmutuelles.COTEMS.DTO.ApprouverDemandeRequest;
import com.example.gestionmutuelles.COTEMS.DTO.MutuelleAgreeeResponse;
import com.example.gestionmutuelles.COTEMS.DTO.RejeterDemandeRequest;
import com.example.gestionmutuelles.Entity.*;
import com.example.gestionmutuelles.Enum.StatutDemandeAgrement;
import com.example.gestionmutuelles.Enum.TypeMutuelle;
import com.example.gestionmutuelles.Enum.DomaineActivite;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.DemandeAgrementResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Repository.*;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.configuration.repository.ConfigurationApplicationRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service.EmailService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.Year;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Service pour la validation finale des demandes d'agrément par le rôle
 * VALIDATEUR_AGREMENT
 */
@Service
@Transactional
public class ValidateurAgrementService {

    private final DemandeAgrementRepository demandeRepository;
    private final FederationDemandeAgrementRepository federationDemandeAgrementRepository;
    private final UnionDemandeAgrementRepository unionDemandeAgrementRepository;
    private final ConfigurationApplicationRepository configRepository;
    private final MutuelleRepository mutuelleRepository;
    private final EmailService emailService;

    private static final String CLE_NUMERO_ORDRE = "numero_ordre_immatriculation";

    public ValidateurAgrementService(
            DemandeAgrementRepository demandeRepository,
            FederationDemandeAgrementRepository federationDemandeAgrementRepository,
            UnionDemandeAgrementRepository unionDemandeAgrementRepository,
            ConfigurationApplicationRepository configRepository,
            MutuelleRepository mutuelleRepository,
            EmailService emailService) {
        this.demandeRepository = demandeRepository;
        this.federationDemandeAgrementRepository = federationDemandeAgrementRepository;
        this.unionDemandeAgrementRepository = unionDemandeAgrementRepository;
        this.configRepository = configRepository;
        this.mutuelleRepository = mutuelleRepository;
        this.emailService = emailService;
    }

    /**
     * Lister toutes les demandes avec le statut APPROUVEE
     */
    @Transactional(readOnly = true)
    public Page<DemandeAgrementResponse> listerDemandesApprouvees(Pageable pageable) {
        Page<DemandeAgrement> demandes = demandeRepository.findByStatut(StatutDemandeAgrement.APPROUVEE, pageable);
        return demandes.map(this::mapToResponse);
    }

    /**
     * Lister toutes les mutuelles agréées (depuis la table mutuelle)
     * et les demandes qui ont un numero_immatriculation (depuis la table
     * demande_agrement)
     * Évite les doublons en comparant code de mutuelle avec numero_immatriculation
     * de demande
     */
    @Transactional(readOnly = true)
    public Page<MutuelleAgreeeResponse> listerToutesMutuellesAgreees(Pageable pageable) {
        List<MutuelleAgreeeResponse> result = new ArrayList<>();

        // Set pour suivre les codes des mutuelles déjà ajoutées (éviter les doublons)
        Set<String> codesExistants = new HashSet<>();

        // 1. Récupérer toutes les mutuelles agréées
        List<Mutuelle> mutuelles = mutuelleRepository.findAll();
        for (Mutuelle mutuelle : mutuelles) {
            if (mutuelle.getEstAgreee() != null && mutuelle.getEstAgreee()) {
                MutuelleAgreeeResponse dto = new MutuelleAgreeeResponse();
                dto.setId(mutuelle.getId());
                dto.setNom(mutuelle.getNom());
                dto.setAbbreviation(mutuelle.getAbbreviation());
                dto.setCode(mutuelle.getCode());
                dto.setEmail(mutuelle.getMail());
                dto.setTelephone(mutuelle.getTelephone());
                dto.setAdresse(mutuelle.getAdresse());
                dto.setType(mutuelle.getType());
                dto.setNumeroImmatriculation(mutuelle.getCode()); // code = numéro d'immatriculation
                dto.setEstAgreee(true);
                dto.setStatutDemande(null);
                dto.setDateCreation(mutuelle.getCreatedAt());
                dto.setSource("MUTUELLE");

                if (mutuelle.getRegion() != null) {
                    dto.setRegionNom(mutuelle.getRegion().getNom());
                }
                if (mutuelle.getProvince() != null) {
                    dto.setProvinceNom(mutuelle.getProvince().getNom());
                }
                if (mutuelle.getCommune() != null) {
                    dto.setCommuneNom(mutuelle.getCommune().getNom());
                }

                result.add(dto);
                codesExistants.add(mutuelle.getCode()); // Marquer ce code comme existant
            }
        }

        // 2. Récupérer toutes les demandes qui ont un numero_immatriculation (statut
        // TERMINEE)
        // On compare numero_immatriculation de la demande avec code de la mutuelle
        List<DemandeAgrement> demandes = demandeRepository.findByStatut(StatutDemandeAgrement.TERMINEE);
        for (DemandeAgrement demande : demandes) {
            // Vérifier que la demande a un numero_immatriculation et qu'il n'existe pas
            // déjà dans les mutuelles
            if (demande.getNumeroImmatriculation() != null &&
                    !demande.getNumeroImmatriculation().isEmpty() &&
                    !codesExistants.contains(demande.getNumeroImmatriculation())) {

                MutuelleAgreeeResponse dto = new MutuelleAgreeeResponse();
                dto.setId(demande.getId());
                dto.setNom(demande.getNom());
                dto.setAbbreviation(demande.getAbbreviation());
                dto.setCode(demande.getNumeroImmatriculation()); // Uniformisation: code = numero_immatriculation
                dto.setEmail(demande.getEmailContact());
                dto.setTelephone(demande.getTelephone());
                dto.setAdresse(demande.getAdresse());
                dto.setType(demande.getType());
                dto.setNumeroImmatriculation(demande.getNumeroImmatriculation());
                dto.setEstAgreee(false); // Pas encore dans la table mutuelle
                dto.setStatutDemande(demande.getStatut());
                dto.setDateCreation(demande.getCreatedAt());
                dto.setSource("DEMANDE_AGREMENT");

                if (demande.getRegion() != null) {
                    dto.setRegionNom(demande.getRegion().getNom());
                }
                if (demande.getProvince() != null) {
                    dto.setProvinceNom(demande.getProvince().getNom());
                }
                if (demande.getCommune() != null) {
                    dto.setCommuneNom(demande.getCommune().getNom());
                }

                result.add(dto);
                codesExistants.add(demande.getNumeroImmatriculation()); // Marquer ce numero comme existant
            }
        }

        // 3. Paginer les résultats
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), result.size());
        List<MutuelleAgreeeResponse> pageContent = result.subList(start, end);

        return new PageImpl<>(pageContent, pageable, result.size());
    }

    /**
     * Valider une demande Mutuelle : statut TERMINEE + génération numéro
     * d'immatriculation + email
     */
    public DemandeAgrementResponse validerDemande(UUID demandeId, ApprouverDemandeRequest request) {
        DemandeAgrement demande = demandeRepository.findById(demandeId)
                .orElseThrow(() -> new IllegalStateException("Demande d'agrément introuvable"));

        // if (demande.getStatut() != StatutDemandeAgrement.APPROUVEE) {
        //     throw new IllegalStateException(
        //             "Seules les demandes APPROUVEE peuvent être validées. Statut actuel : " + demande.getStatut());
        // }

        // Mettre à jour le domaine d'activité avec la valeur reçue
        demande.setDomaineActivite(request.getDomaineActivite());

        // Générer le numéro d'immatriculation avec le domaine d'activité mis à jour
        String numeroImmatriculation = genererNumeroImmatriculation("MUTUELLE", demande.getDomaineActivite());

        // Vérifier qu'il n'existe pas déjà une mutuelle avec ce numéro
        // d'immatriculation
        if (mutuelleRepository.existsByCode(numeroImmatriculation)) {
            throw new IllegalStateException(
                    "Une mutuelle existe déjà avec le numéro d'immatriculation : " + numeroImmatriculation);
        }

        // Mettre à jour la demande
        demande.setStatut(StatutDemandeAgrement.TERMINEE);
        demande.setNumeroImmatriculation(numeroImmatriculation);
        demande.setDateTraitement(Instant.now());
        if (request.getCommentaireAdmin() != null) {
            demande.setCommentaireAdmin(request.getCommentaireAdmin());
        }

        demandeRepository.save(demande);

        // Mettre à jour la mutuelle SI elle existe déjà (demande soumise depuis le
        // portail mutuelle)
        if (demande.getMutuelleCreee() != null) {
            Mutuelle mutuelle = demande.getMutuelleCreee();
            mutuelle.setCode(numeroImmatriculation); // Numéro d'immatriculation devient le code de la mutuelle
            mutuelle.setEstAgreee(true);
            mutuelleRepository.save(mutuelle);
        }

        // Envoyer l'email de validation
        envoyerEmailValidation(demande);

        return mapToResponse(demande);
    }

    /**
     * Rejeter une demande : statut REJETEE + motif + email
     */
    public DemandeAgrementResponse rejeterDemande(UUID demandeId, RejeterDemandeRequest request) {
        DemandeAgrement demande = demandeRepository.findById(demandeId)
                .orElseThrow(() -> new IllegalStateException("Demande d'agrément introuvable"));

        // if (demande.getStatut() != StatutDemandeAgrement.APPROUVEE) {
        //     throw new IllegalStateException(
        //             "Seules les demandes APPROUVEE peuvent être rejetées. Statut actuel : " + demande.getStatut());
        // }

        // Mettre à jour la demande
        demande.setStatut(StatutDemandeAgrement.REJETEE);
        demande.setMotifRejet(request.getMotifRejet());
        demande.setDateTraitement(Instant.now());
        if (request.getCommentaireAdmin() != null) {
            demande.setCommentaireAdmin(request.getCommentaireAdmin());
        }

        demandeRepository.save(demande);

        // Envoyer l'email de rejet
        envoyerEmailRejet(demande);

        return mapToResponse(demande);
    }

    /**
     * Génère un numéro d'immatriculation au format : 1{S|U|I}YYYY{numero}BFA
     * Exemple : 1S20260002BFA
     */
    private String genererNumeroImmatriculation(String typeDemande, DomaineActivite domaineActivite) {
        // Récupérer la configuration compteur
        ConfigurationApplication config = configRepository.findByCle(CLE_NUMERO_ORDRE)
                .orElseThrow(() -> new IllegalStateException(
                        "Le paramètre '" + CLE_NUMERO_ORDRE
                                + "' n'existe pas. Veuillez le configurer dans les configurations d'application."));

        // Vérifier que la valeur n'est pas vide
        if (config.getValeur() == null || config.getValeur().trim().isEmpty()) {
            throw new IllegalStateException(
                    "Le paramètre '" + CLE_NUMERO_ORDRE
                            + "' n'a pas de valeur. Veuillez le configurer avec un numéro de départ.");
        }

        // Récupérer et incrémenter le numéro
        int numeroOrdre;
        try {
            numeroOrdre = Integer.parseInt(config.getValeur());
        } catch (NumberFormatException e) {
            throw new IllegalStateException(
                    "La valeur du paramètre '" + CLE_NUMERO_ORDRE + "' n'est pas un nombre valide : "
                            + config.getValeur());
        }

        // Déterminer le code type basé sur le domaine d'activité
        String codeType;
        switch (domaineActivite) {
            case RISQUES_COURTS:
                codeType = "S";
                break;
            case RISQUES_LONGS:
                codeType = "T";
                break;
            case COMBINAISON:
                codeType = "U";
                break;
            default:
                codeType = "X";
                break;
        }

        // Obtenir l'année courante
        int annee = Year.now().getValue();

        // Déterminer le préfixe basé sur le type de demande
        String prefixeType;
        switch (typeDemande.toUpperCase()) {
            case "MUTUELLE":
                prefixeType = "1";
                break;
            case "UNION":
                prefixeType = "2";
                break;
            case "FEDERATION":
                prefixeType = "3";
                break;
            default:
                prefixeType = "1"; // Default à Mutuelle
                break;
        }

        // Formater le numéro d'immatriculation : {1|2|3}{S|T|U|X}YYYY{000000}BFA
        String numeroImmatriculation = String.format("%s%s%d%06dBFA", prefixeType, codeType, annee, numeroOrdre);

        // Incrémenter le compteur et le rendre non modifiable
        config.setValeur(String.valueOf(numeroOrdre + 1));
        config.setEstModifiable(false);
        configRepository.save(config);

        return numeroImmatriculation;
    }

    /**
     * Envoie un email de validation à la mutuelle
     */
    private void envoyerEmailValidation(DemandeAgrement demande) {
        String destinataire = demande.getEmailContact();
        String sujet = "✅ Demande d'agrément validée - " + demande.getNom();

        String contenu = String.format(
                """
                        Bonjour,

                        Nous avons le plaisir de vous informer que votre demande d'agrément pour la mutuelle "%s" a été validée avec succès.

                        📋 Informations de la demande :
                        - Code de la demande : %s
                        - Numéro d'immatriculation : %s
                        - Type de mutuelle : %s

                        Votre mutuelle est maintenant officiellement enregistrée.

                        Cordialement,
                        La Direction Générale de la Protection Sociale (DGPS)
                        """,
                demande.getNom(),
                demande.getCode(),
                demande.getNumeroImmatriculation(),
                demande.getType());

        emailService.envoyerEmail(destinataire, sujet, contenu);
    }

    /**
     * Envoie un email de rejet à la mutuelle
     */
    private void envoyerEmailRejet(DemandeAgrement demande) {
        String destinataire = demande.getEmailContact();
        String sujet = "❌ Demande d'agrément rejetée - " + demande.getNom();

        String contenu = String.format("""
                Bonjour,

                Nous sommes au regret de vous informer que votre demande d'agrément pour la mutuelle "%s" a été rejetée.

                📋 Informations de la demande :
                - Code de la demande : %s
                - Type de mutuelle : %s

                🚫 Motif du rejet :
                %s

                Vous pouvez soumettre une nouvelle demande en tenant compte des remarques ci-dessus.

                Cordialement,
                La Direction Générale de la Protection Sociale (DGPS)
                """,
                demande.getNom(),
                demande.getCode(),
                demande.getType(),
                demande.getMotifRejet());

        emailService.envoyerEmail(destinataire, sujet, contenu);
    }

    /**
     * Mapper une entité DemandeAgrement vers un DTO Response
     */
    private DemandeAgrementResponse mapToResponse(DemandeAgrement demande) {
        DemandeAgrementResponse response = new DemandeAgrementResponse();
        response.setId(demande.getId());
        response.setCode(demande.getCode());
        response.setNom(demande.getNom());
        response.setAbbreviation(demande.getAbbreviation());
        response.setEmailContact(demande.getEmailContact());
        response.setAdresse(demande.getAdresse());
        response.setTelephone(demande.getTelephone());
        response.setType(demande.getType());
        response.setMontantCotisation(demande.getMontantCotisation());
        response.setDureeObservationMois(demande.getDureeObservationMois());
        response.setAlerteNombreContact(demande.getAlerteNombreContact());
        response.setAlerteNombreMandatParPersonne(demande.getAlerteNombreMandatParPersonne());
        response.setAlerteDureePenaliteJours(demande.getAlerteDureePenaliteJours());

        // Localisation
        if (demande.getRegion() != null) {
            response.setRegion(new DemandeAgrementResponse.LocalisationInfo(
                    demande.getRegion().getId(),
                    demande.getRegion().getNom(),
                    null));
        }
        if (demande.getProvince() != null) {
            response.setProvince(new DemandeAgrementResponse.LocalisationInfo(
                    demande.getProvince().getId(),
                    demande.getProvince().getNom(),
                    null));
        }
        if (demande.getCommune() != null) {
            response.setCommune(new DemandeAgrementResponse.LocalisationInfo(
                    demande.getCommune().getId(),
                    demande.getCommune().getNom(),
                    null));
        }

        // Union
        if (demande.getUnion() != null) {
            response.setUnion(new DemandeAgrementResponse.UnionInfo(
                    demande.getUnion().getId(),
                    demande.getUnion().getIntitule(),
                    demande.getUnion().getCode()));
        }

        // Domaine d'activité
        if (demande.getDomaineActivite() != null) {
            response.setDomaineActivite(demande.getDomaineActivite());
        }

        // Structure accompagnement
        if (demande.getStructureAccompagnement() != null) {
            response.setStructureAccompagnement(new DemandeAgrementResponse.StructureInfo(
                    demande.getStructureAccompagnement().getId(),
                    demande.getStructureAccompagnement().getRaisonSociale()));
        }

        // Statut et traitement
        response.setStatut(demande.getStatut());
        response.setDateSoumission(demande.getDateSoumission());
        response.setDateTraitement(demande.getDateTraitement());
        response.setDateApprobation(demande.getDateApprobation());
        response.setCommentaireAdmin(demande.getCommentaireAdmin());
        response.setMotifRejet(demande.getMotifRejet());

        // Mutuelle créée
        if (demande.getMutuelleCreee() != null) {
            response.setMutuelleCreeeId(demande.getMutuelleCreee().getId());
        }

        // Audit
        response.setCreatedAt(demande.getCreatedAt());
        response.setUpdatedAt(demande.getUpdatedAt());

        return response;
    }

    /**
     * Valider une demande Fédération : statut TERMINEE + génération numéro
     * d'immatriculation + email
     */
    public void validerDemandeFederation(UUID demandeId, ApprouverDemandeRequest request) {
        FederationDemandeAgrement demande = federationDemandeAgrementRepository.findById(demandeId)
                .orElseThrow(() -> new IllegalStateException("Demande de fédération introuvable"));

        // if (demande.getStatut() != StatutDemandeAgrement.APPROUVEE) {
        //     throw new IllegalStateException(
        //             "Seules les demandes APPROUVEE peuvent être validées. Statut actuel : " + demande.getStatut());
        // }

        // Mettre à jour le domaine d'activité avec la valeur reçue
        demande.setDomaineActivite(request.getDomaineActivite());

        // Générer le numéro d'immatriculation avec le domaine d'activité mis à jour
        String numeroImmatriculation = genererNumeroImmatriculation("FEDERATION", demande.getDomaineActivite());

        // Mettre à jour la demande
        demande.setStatut(StatutDemandeAgrement.TERMINEE);
        demande.setNumeroImmatriculation(numeroImmatriculation);

        federationDemandeAgrementRepository.save(demande);

        // TODO: Envoyer email de validation
        // emailService.envoyerEmailValidationAgrement(demande.getEmail(),
        // demande.getNom(), ...);
    }

    /**
     * Valider une demande Union : statut TERMINEE + génération numéro
     * d'immatriculation + email
     */
    public void validerDemandeUnion(UUID demandeId, ApprouverDemandeRequest request) {
        UnionDemandeAgrement demande = unionDemandeAgrementRepository.findById(demandeId)
                .orElseThrow(() -> new IllegalStateException("Demande d'union introuvable"));

        // if (demande.getDemandeStatut() != StatutDemandeAgrement.APPROUVEE) {
        //     throw new IllegalStateException(
        //             "Seules les demandes APPROUVEE peuvent être validées. Statut actuel : "
        //                     + demande.getDemandeStatut());
        // }

        // Mettre à jour le domaine d'activité avec la valeur reçue
        demande.setDomaineActivite(request.getDomaineActivite());

        // Générer le numéro d'immatriculation avec le domaine d'activité mis à jour
        String numeroImmatriculation = genererNumeroImmatriculation("UNION", demande.getDomaineActivite());

        // Mettre à jour la demande
        demande.setDemandeStatut(StatutDemandeAgrement.TERMINEE);
        demande.setNumeroImmatriculation(numeroImmatriculation);

        unionDemandeAgrementRepository.save(demande);

        // TODO: Envoyer email de validation
        // emailService.envoyerEmailValidationAgrement(demande.getEmail(),
        // demande.getIntitule(), ...);
    }

    /**
     * Rejeter une demande Fédération
     */
    public void rejeterDemandeFederation(UUID demandeId, RejeterDemandeRequest request) {
        FederationDemandeAgrement demande = federationDemandeAgrementRepository.findById(demandeId)
                .orElseThrow(() -> new IllegalStateException("Demande de fédération introuvable"));

        // if (demande.getStatut() != StatutDemandeAgrement.APPROUVEE) {
        //     throw new IllegalStateException(
        //             "Seules les demandes APPROUVEE peuvent être rejetées. Statut actuel : " + demande.getStatut());
        // }

        // Mettre à jour la demande
        demande.setStatut(StatutDemandeAgrement.REJETEE);
        demande.setMotifRejet(request.getMotifRejet());
        demande.setDateTraitement(Instant.now());
        if (request.getCommentaireAdmin() != null) {
            demande.setCommentaireAdmin(request.getCommentaireAdmin());
        }

        federationDemandeAgrementRepository.save(demande);

        // TODO: Envoyer email de rejet
        // emailService.envoyerEmailRejet(demande.getEmail(), demande.getNom(), ...);
    }

    /**
     * Rejeter une demande Union
     */
    public void rejeterDemandeUnion(UUID demandeId, RejeterDemandeRequest request) {
        UnionDemandeAgrement demande = unionDemandeAgrementRepository.findById(demandeId)
                .orElseThrow(() -> new IllegalStateException("Demande d'union introuvable"));

        // if (demande.getDemandeStatut() != StatutDemandeAgrement.APPROUVEE) {
        //     throw new IllegalStateException(
        //             "Seules les demandes APPROUVEE peuvent être rejetées. Statut actuel : "
        //                     + demande.getDemandeStatut());
        // }

        // Mettre à jour la demande
        demande.setDemandeStatut(StatutDemandeAgrement.REJETEE);
        demande.setMotifRejet(request.getMotifRejet());
        demande.setDateTraitement(Instant.now());
        if (request.getCommentaireAdmin() != null) {
            demande.setCommentaireAdmin(request.getCommentaireAdmin());
        }

        unionDemandeAgrementRepository.save(demande);

        // TODO: Envoyer email de rejet
        // emailService.envoyerEmailRejet(demande.getEmail(), demande.getIntitule(),
        // ...);
    }

    /**
     * Déterminer le type de demande d'agrément (polymorphe)
     */
    private String determineTypeDemande(UUID demandeId) {
        if (demandeRepository.existsById(demandeId)) {
            return "MUTUELLE";
        }
        if (federationDemandeAgrementRepository.existsById(demandeId)) {
            return "FEDERATION";
        }
        if (unionDemandeAgrementRepository.existsById(demandeId)) {
            return "UNION";
        }
        throw new IllegalStateException("Demande d'agrément introuvable : " + demandeId);
    }

    /**
     * Valider une demande de manière polymorphe (fonctionne pour tous les types)
     */
    public void validerDemandePolymorphe(UUID demandeId, ApprouverDemandeRequest request) {
        String typeDemande = determineTypeDemande(demandeId);

        switch (typeDemande) {
            case "MUTUELLE":
                validerDemande(demandeId, request);
                break;
            case "FEDERATION":
                validerDemandeFederation(demandeId, request);
                break;
            case "UNION":
                validerDemandeUnion(demandeId, request);
                break;
            default:
                throw new IllegalStateException("Type de demande inconnu: " + typeDemande);
        }
    }

    /**
     * Rejeter une demande de manière polymorphe (fonctionne pour tous les types)
     */
    public void rejeterDemandePolymorphe(UUID demandeId, RejeterDemandeRequest request) {
        String typeDemande = determineTypeDemande(demandeId);

        switch (typeDemande) {
            case "MUTUELLE":
                rejeterDemande(demandeId, request);
                break;
            case "FEDERATION":
                rejeterDemandeFederation(demandeId, request);
                break;
            case "UNION":
                rejeterDemandeUnion(demandeId, request);
                break;
            default:
                throw new IllegalStateException("Type de demande inconnu: " + typeDemande);
        }
    }
}
