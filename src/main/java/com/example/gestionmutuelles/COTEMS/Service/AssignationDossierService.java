package com.example.gestionmutuelles.COTEMS.Service;

import com.example.gestionmutuelles.COTEMS.DTO.*;
import com.example.gestionmutuelles.COTEMS.Repository.*;
import com.example.gestionmutuelles.Entity.*;
import com.example.gestionmutuelles.Enum.StatutAssignation;
import com.example.gestionmutuelles.Enum.StatutDemandeAgrement;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Repository.*;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Service.DemandeAgrementService;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.RoleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.UserRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service.EmailService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Enum pour identifier le type de demande d'agrément
 */
enum TypeDemande {
    MUTUELLE, FEDERATION, UNION
}

@Service
public class AssignationDossierService {

    private final AssignationDossierCotemsRepository assignationRepository;
    private final AssignationDossierMutuelleRepository assignationMutuelleRepository;
    private final AssignationDossierFederationRepository assignationFederationRepository;
    private final AssignationDossierUnionRepository assignationUnionRepository;
    private final AssignationDocumentCotemsRepository assignationDocumentRepository;
    private final DemandeAgrementRepository demandeAgrementRepository;
    private final FederationDemandeAgrementRepository federationDemandeAgrementRepository;
    private final UnionDemandeAgrementRepository unionDemandeAgrementRepository;
    private final DocumentAgrementRepository documentAgrementRepository;
    private final MembreBureauRepository membreBureauRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final DemandeAgrementService demandeAgrementService;
    private final EmailService emailService;
    private final RecipisseGenerationService recipisseService;

    @Value("${app.base-url:localhost:8080}")
    private String baseUrl;

    public AssignationDossierService(
            AssignationDossierCotemsRepository assignationRepository,
            AssignationDossierMutuelleRepository assignationMutuelleRepository,
            AssignationDossierFederationRepository assignationFederationRepository,
            AssignationDossierUnionRepository assignationUnionRepository,
            AssignationDocumentCotemsRepository assignationDocumentRepository,
            DemandeAgrementRepository demandeAgrementRepository,
            FederationDemandeAgrementRepository federationDemandeAgrementRepository,
            UnionDemandeAgrementRepository unionDemandeAgrementRepository,
            DocumentAgrementRepository documentAgrementRepository,
            MembreBureauRepository membreBureauRepository,
            UserRepository userRepository,
            RoleRepository roleRepository,
            DemandeAgrementService demandeAgrementService,
            EmailService emailService,
            RecipisseGenerationService recipisseService) {
        this.assignationRepository = assignationRepository;
        this.assignationMutuelleRepository = assignationMutuelleRepository;
        this.assignationFederationRepository = assignationFederationRepository;
        this.assignationUnionRepository = assignationUnionRepository;
        this.assignationDocumentRepository = assignationDocumentRepository;
        this.demandeAgrementRepository = demandeAgrementRepository;
        this.federationDemandeAgrementRepository = federationDemandeAgrementRepository;
        this.unionDemandeAgrementRepository = unionDemandeAgrementRepository;
        this.documentAgrementRepository = documentAgrementRepository;
        this.membreBureauRepository = membreBureauRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.demandeAgrementService = demandeAgrementService;
        this.emailService = emailService;
        this.recipisseService = recipisseService;
    }

    /**
     * Obtenir le type de demande pour une demande spécifique
     * Retourne: "MUTUELLE", "FEDERATION", ou "UNION"
     */
    public String getTypeDemande(UUID demandeId) {
        return determineTypeDemande(demandeId).toString();
    }

    /**
     * Récupérer les détails de la demande quel que soit son type
     * Retourne un objet Map avec les infos de la demande + tous les documents
     */
    public Map<String, Object> getDemandeDetailsPolymorphe(UUID demandeId) {
        TypeDemande type = determineTypeDemande(demandeId);
        Map<String, Object> response = new HashMap<>();

        switch (type) {
            case MUTUELLE:
                DemandeAgrement demande = demandeAgrementRepository.findById(demandeId)
                        .orElseThrow(() -> new IllegalArgumentException("Demande Mutuelle non trouvée"));
                response.put("id", demande.getId());
                response.put("code", demande.getCode());
                response.put("nom", demande.getNom());
                response.put("email", demande.getEmailContact());
                response.put("statut", demande.getStatut().toString());
                response.put("dateCreation", demande.getDateSoumission());
                response.put("numeroImmatriculation", demande.getNumeroImmatriculation());
                response.put("numeroArticle", demande.getNumeroArticle());
                response.put("dateSignature", demande.getDateSignature());
                response.put("numeroArrete", demande.getNumeroArrete());

                response.put("type", "MUTUELLE");
                // Ajouter les documents avec tous les détails
                List<Map<String, Object>> docsM = demande.getDocuments().stream()
                        .map(this::mapToDocumentDetail)
                        .collect(Collectors.toList());
                response.put("documents", docsM);

                // Ajouter les membres du bureau
                List<MembreBureau> membresMutuelle = membreBureauRepository
                        .findByDemandeAgrementIdOrderByCreatedAtAsc(demande.getId());
                List<Map<String, Object>> membresList = membresMutuelle.stream()
                        .map(membre -> {
                            Map<String, Object> membreMap = new HashMap<>();
                            membreMap.put("id", membre.getId());
                            membreMap.put("nom", membre.getNom());
                            membreMap.put("prenom", membre.getPrenom());
                            membreMap.put("telephone", membre.getTelephone());
                            membreMap.put("fonction", membre.getFonction());
                            membreMap.put("type", membre.getType().name());
                            membreMap.put("urlCassierJudiciaire", baseUrl + membre.getCassierJudiaireUrl());
                            membreMap.put("appartientConseilAdministration", membre.getAppartientConseilAdministration());
                            return membreMap;
                        })
                        .collect(Collectors.toList());
                response.put("membresBureau", membresList);
                break;

            case FEDERATION:
                FederationDemandeAgrement federation = federationDemandeAgrementRepository.findById(demandeId)
                        .orElseThrow(() -> new IllegalArgumentException("Demande Fédération non trouvée"));
                response.put("id", federation.getId());
                response.put("code", federation.getCode());
                response.put("nom", federation.getNom());
                response.put("email", federation.getEmail());
                response.put("statut", federation.getStatut().toString());
                response.put("dateCreation", federation.getDateSoumission());
                 response.put("numeroImmatriculation", federation.getNumeroImmatriculation());
                response.put("numeroArticle", federation.getNumeroArticle());
                response.put("dateSignature", federation.getDateSignature());
                response.put("numeroArrete", federation.getNumeroArrete());
                response.put("type", "FEDERATION");
                // Ajouter les documents avec tous les détails
                List<Map<String, Object>> docsF = federation.getDocuments().stream()
                        .map(this::mapToDocumentDetail)
                        .collect(Collectors.toList());
                response.put("documents", docsF);

                // Ajouter les membres du bureau
                List<MembreBureau> membresFederation = membreBureauRepository
                        .findByDemandeAgrementIdOrderByCreatedAtAsc(federation.getId());
                List<Map<String, Object>> membresListFed = membresFederation.stream()
                        .map(membre -> {
                            Map<String, Object> membreMap = new HashMap<>();
                            membreMap.put("id", membre.getId());
                            membreMap.put("nom", membre.getNom());
                            membreMap.put("prenom", membre.getPrenom());
                            membreMap.put("telephone", membre.getTelephone());
                            membreMap.put("fonction", membre.getFonction());
                            membreMap.put("type", membre.getType().name());
                            membreMap.put("urlCassierJudiciaire", baseUrl + membre.getCassierJudiaireUrl());
                            membreMap.put("appartientConseilAdministration", membre.getAppartientConseilAdministration());
                            return membreMap;
                        })
                        .collect(Collectors.toList());
                response.put("membresBureau", membresListFed);
                break;

            case UNION:
                UnionDemandeAgrement union = unionDemandeAgrementRepository.findById(demandeId)
                        .orElseThrow(() -> new IllegalArgumentException("Demande Union non trouvée"));
                response.put("id", union.getId());
                response.put("code", union.getCode());
                response.put("nom", union.getIntitule());
                response.put("email", union.getEmail());
                response.put("statut", union.getDemandeStatut().toString());
                response.put("dateCreation", union.getDateSoumission());
                 response.put("numeroImmatriculation", union.getNumeroImmatriculation());
                response.put("numeroArticle", union.getNumeroArticle());
                response.put("dateSignature", union.getDateSignature());
                response.put("numeroArrete", union.getNumeroArrete());
                response.put("type", "UNION");
                // Ajouter les documents avec tous les détails
                List<Map<String, Object>> docsU = union.getDocuments().stream()
                        .map(this::mapToDocumentDetail)
                        .collect(Collectors.toList());
                response.put("documents", docsU);

                // Ajouter les membres du bureau
                List<MembreBureau> membresUnion = membreBureauRepository
                        .findByDemandeAgrementIdOrderByCreatedAtAsc(union.getId());
                List<Map<String, Object>> membresListUnion = membresUnion.stream()
                        .map(membre -> {
                            Map<String, Object> membreMap = new HashMap<>();
                            membreMap.put("id", membre.getId());
                            membreMap.put("nom", membre.getNom());
                            membreMap.put("prenom", membre.getPrenom());
                            membreMap.put("telephone", membre.getTelephone());
                            membreMap.put("fonction", membre.getFonction());
                            membreMap.put("type", membre.getType().name());
                            membreMap.put("urlCassierJudiciaire", baseUrl + membre.getCassierJudiaireUrl());
                            membreMap.put("appartientConseilAdministration", membre.getAppartientConseilAdministration());
                            return membreMap;
                        })
                        .collect(Collectors.toList());
                response.put("membresBureau", membresListUnion);
                break;
        }

        return response;
    }

    /**
     * Approuver une demande d'agrément (polymorphe - fonctionne pour tous les
     * types)
     * Pour les mutuelles: crée/met à jour la mutuelle
     * Pour les fédérations et unions: met simplement à jour le statut
     */
    @Transactional
    public Map<String, Object> approuverDemandePolymorphe(
            UUID demandeId,
            UUID adminId,
            ApprouverDemandeRequest request) {

        TypeDemande typeDemande = determineTypeDemande(demandeId);
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new IllegalArgumentException("Admin non trouvé"));

        switch (typeDemande) {
            case MUTUELLE:
                // Pour les mutuelles, convertir la requête COTEMS en requête DemandeAgrement
                com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.ApprouverDemandeRequest demandeApprouverRequest = new com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.ApprouverDemandeRequest();
                demandeApprouverRequest.setCommentaireAdmin(request.getCommentaireAdmin());

                demandeAgrementService.approuverDemande(demandeId, adminId, demandeApprouverRequest);
                // Retourner les détails de la demande approuvée
                return getDemandeDetailsPolymorphe(demandeId);

            case FEDERATION:
                FederationDemandeAgrement federation = federationDemandeAgrementRepository.findById(demandeId)
                        .orElseThrow(() -> new IllegalArgumentException("Fédération non trouvée"));

                if (federation.getStatut() == StatutDemandeAgrement.APPROUVEE) {
                    throw new IllegalStateException("Cette demande d'agrément est déjà approuvée");
                }
                if (federation.getStatut() == StatutDemandeAgrement.REJETEE) {
                    throw new IllegalStateException("Cette demande d'agrément a été rejetée");
                }

                federation.setStatut(StatutDemandeAgrement.APPROUVEE);
                federation.setDateTraitement(Instant.now());
                federation.setTraitePar(admin);
                federation.setCommentaireAdmin(request.getCommentaireAdmin());

                federationDemandeAgrementRepository.save(federation);

                // TODO: Envoyer email d'approbation
                // emailService.envoyerEmailApprobationAgrement(federation.getEmail(),
                // federation.getNom(), ...);

                return getDemandeDetailsPolymorphe(demandeId);

            case UNION:
                UnionDemandeAgrement union = unionDemandeAgrementRepository.findById(demandeId)
                        .orElseThrow(() -> new IllegalArgumentException("Union non trouvée"));

                if (union.getDemandeStatut() == StatutDemandeAgrement.APPROUVEE) {
                    throw new IllegalStateException("Cette union est déjà approuvée");
                }
                if (union.getDemandeStatut() == StatutDemandeAgrement.REJETEE) {
                    throw new IllegalStateException("Cette union a été rejetée");
                }

                union.setDemandeStatut(StatutDemandeAgrement.APPROUVEE);
                union.setDateTraitement(Instant.now());
                union.setTraitePar(admin);
                union.setCommentaireAdmin(request.getCommentaireAdmin());

                unionDemandeAgrementRepository.save(union);

                // TODO: Envoyer email d'approbation
                // emailService.envoyerEmailApprobationAgrement(union.getEmail(),
                // union.getIntitule(), ...);

                return getDemandeDetailsPolymorphe(demandeId);

            default:
                throw new IllegalArgumentException("Type de demande inconnu: " + typeDemande);
        }
    }

    /**
     * Rejeter une demande d'agrément (polymorphe - fonctionne pour tous les types)
     */
    @Transactional
    public Map<String, Object> rejeterDemandePolymorphe(
            UUID demandeId,
            UUID adminId,
            RejeterDemandeRequest request) {

        TypeDemande typeDemande = determineTypeDemande(demandeId);
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new IllegalArgumentException("Admin non trouvé"));

        switch (typeDemande) {
            case MUTUELLE:
                // Pour les mutuelles, convertir la requête COTEMS en requête DemandeAgrement
                com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.RejeterDemandeRequest demandeRejeterRequest = new com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.RejeterDemandeRequest();
                demandeRejeterRequest.setMotifRejet(request.getMotifRejet());
                demandeRejeterRequest.setCommentaireAdmin(request.getCommentaireAdmin());

                demandeAgrementService.rejeterDemande(demandeId, adminId, demandeRejeterRequest);
                // Retourner les détails de la demande rejetée
                return getDemandeDetailsPolymorphe(demandeId);

            case FEDERATION:
                FederationDemandeAgrement federation = federationDemandeAgrementRepository.findById(demandeId)
                        .orElseThrow(() -> new IllegalArgumentException("Fédération non trouvée"));

                if (federation.getStatut() == StatutDemandeAgrement.APPROUVEE) {
                    throw new IllegalStateException("Cette fédération est déjà approuvée");
                }
                if (federation.getStatut() == StatutDemandeAgrement.REJETEE) {
                    throw new IllegalStateException("Cette fédération est déjà rejetée");
                }

                federation.setStatut(StatutDemandeAgrement.REJETEE);
                federation.setDateTraitement(Instant.now());
                federation.setTraitePar(admin);
                federation.setMotifRejet(request.getMotifRejet());
                federation.setCommentaireAdmin(request.getCommentaireAdmin());

                federationDemandeAgrementRepository.save(federation);

                // TODO: Envoyer email de rejet
                // emailService.envoyerEmailRejetAgrement(federation.getEmail(),
                // federation.getNom(), ...);

                return getDemandeDetailsPolymorphe(demandeId);

            case UNION:
                UnionDemandeAgrement union = unionDemandeAgrementRepository.findById(demandeId)
                        .orElseThrow(() -> new IllegalArgumentException("Union non trouvée"));

                if (union.getDemandeStatut() == StatutDemandeAgrement.APPROUVEE) {
                    throw new IllegalStateException("Cette union est déjà approuvée");
                }
                if (union.getDemandeStatut() == StatutDemandeAgrement.REJETEE) {
                    throw new IllegalStateException("Cette union est déjà rejetée");
                }

                union.setDemandeStatut(StatutDemandeAgrement.REJETEE);
                union.setDateTraitement(Instant.now());
                union.setTraitePar(admin);
                union.setMotifRejet(request.getMotifRejet());
                union.setCommentaireAdmin(request.getCommentaireAdmin());

                unionDemandeAgrementRepository.save(union);

                // TODO: Envoyer email de rejet
                // emailService.envoyerEmailRejetAgrement(union.getEmail(), union.getIntitule(),
                // ...);

                return getDemandeDetailsPolymorphe(demandeId);

            default:
                throw new IllegalArgumentException("Type de demande inconnu: " + typeDemande);
        }
    }

    /**
     * Mapper un DocumentAgrement vers une Map avec tous ses détails
     */
    private Map<String, Object> mapToDocumentDetail(DocumentAgrement doc) {
        Map<String, Object> docMap = new HashMap<>();
        docMap.put("id", doc.getId());
        docMap.put("typeDocument", doc.getTypeDocument() != null ? doc.getTypeDocument().toString() : "");
        docMap.put("nomFichier", doc.getNomFichier());
        docMap.put("cheminFichier", doc.getCheminFichier());
        docMap.put("tailleFichier", doc.getTailleFichier());
        docMap.put("dateUpload", doc.getDateUpload());

        // Ajouter l'URL de téléchargement : baseUrl + "/" + cheminFichier
        String urlTelechargement = baseUrl + "/" + doc.getCheminFichier();
        docMap.put("urlTelechargement", urlTelechargement);

        return docMap;
    }

    /**
     * Déterminer le type de demande en fonction de l'ID
     */
    private TypeDemande determineTypeDemande(UUID demandeId) {
        // Vérifier si c'est une mutation (DemandeAgrement)
        if (demandeAgrementRepository.existsById(demandeId)) {
            return TypeDemande.MUTUELLE;
        }
        // Vérifier si c'est une fédération
        if (federationDemandeAgrementRepository.existsById(demandeId)) {
            return TypeDemande.FEDERATION;
        }
        // Vérifier si c'est une union
        if (unionDemandeAgrementRepository.existsById(demandeId)) {
            return TypeDemande.UNION;
        }
        throw new IllegalArgumentException("Demande d'agrément non trouvée: " + demandeId);
    }

    /**
     * Créer une nouvelle assignation du type approprié
     */
    private AssignationDossierCotems createAssignation(TypeDemande type, UUID demandeId) {
        switch (type) {
            case MUTUELLE:
                AssignationDossierMutuelle mutuelle = new AssignationDossierMutuelle();
                DemandeAgrement demandeM = demandeAgrementRepository.findById(demandeId)
                        .orElseThrow(() -> new IllegalArgumentException("Demande Mutuelle non trouvée"));
                mutuelle.setDemandeAgrement(demandeM);
                return mutuelle;
            case FEDERATION:
                AssignationDossierFederation federation = new AssignationDossierFederation();
                FederationDemandeAgrement demandeF = federationDemandeAgrementRepository.findById(demandeId)
                        .orElseThrow(() -> new IllegalArgumentException("Demande Fédération non trouvée"));
                federation.setDemandeAgrement(demandeF);
                return federation;
            case UNION:
                AssignationDossierUnion union = new AssignationDossierUnion();
                UnionDemandeAgrement demandeU = unionDemandeAgrementRepository.findById(demandeId)
                        .orElseThrow(() -> new IllegalArgumentException("Demande Union non trouvée"));
                union.setDemandeAgrement(demandeU);
                return union;
            default:
                throw new IllegalArgumentException("Type de demande inconnu: " + type);
        }
    }

    /**
     * Sauvegarder une assignation dans le bon repository basé sur son type
     */
    private AssignationDossierCotems saveAssignation(AssignationDossierCotems assignation) {
        if (assignation instanceof AssignationDossierMutuelle) {
            return assignationMutuelleRepository.save((AssignationDossierMutuelle) assignation);
        } else if (assignation instanceof AssignationDossierFederation) {
            return assignationFederationRepository.save((AssignationDossierFederation) assignation);
        } else if (assignation instanceof AssignationDossierUnion) {
            return assignationUnionRepository.save((AssignationDossierUnion) assignation);
        } else {
            throw new IllegalArgumentException("Type d'assignation inconnu");
        }
    }

    /**
     * Récupérer les assignations existantes du bon type pour une demande
     */
    private List<AssignationDossierCotems> getExistingAssignations(UUID demandeId, TypeDemande type) {
        switch (type) {
            case MUTUELLE:
                return new ArrayList<>(assignationMutuelleRepository.findByDemandeAgrementIdAndNotDeleted(demandeId));
            case FEDERATION:
                return new ArrayList<>(assignationFederationRepository.findByDemandeAgrementIdAndNotDeleted(demandeId));
            case UNION:
                return new ArrayList<>(assignationUnionRepository.findByDemandeAgrementIdAndNotDeleted(demandeId));
            default:
                throw new IllegalArgumentException("Type de demande inconnu: " + type);
        }
    }

    /**
     * Assigner plusieurs utilisateurs COTEMS à un dossier
     */
    @Transactional
    public List<AssignationDossierResponse> assignerDossier(
            UUID demandeId,
            AssignerDossierRequest request,
            UUID secretariatUserId) {

        // Déterminer le type de demande
        TypeDemande typeDemande = determineTypeDemande(demandeId);

        // Récupérer le secrétariat COTEMS
        User secretariat = userRepository.findById(secretariatUserId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur secrétariat non trouvé"));

        // Récupérer les rôles UTILISATEUR_COTEMS et ADMIN_DGPS
        Role roleUtilisateurCotems = roleRepository.findByNom("UTILISATEUR_COTEMS")
                .orElseThrow(() -> new IllegalStateException("Le rôle UTILISATEUR_COTEMS n'existe pas"));

        Role roleAdminDGPS = roleRepository.findByNom("ADMIN_DGPS")
                .orElseThrow(() -> new IllegalStateException("Le rôle ADMIN_DGPS n'existe pas"));

        // Validations
        Object demande = getDemande(demandeId, typeDemande);
        validateAssignations(request, demande, roleUtilisateurCotems, roleAdminDGPS);

        List<AssignationDossierCotems> assignations = new ArrayList<>();

        for (AssignationUtilisateurRequest assignation : request.getAssignations()) {
            // Vérifier que l'utilisateur existe et a le bon rôle
            User utilisateur = userRepository.findByIdWithRole(assignation.getUserId())
                    .orElseThrow(
                            () -> new IllegalArgumentException("Utilisateur non trouvé: " + assignation.getUserId()));

            // Vérifier que l'utilisateur a le rôle UTILISATEUR_COTEMS ou ADMIN_DGPS
            if (!utilisateur.getRole().getId().equals(roleUtilisateurCotems.getId()) &&
                    !utilisateur.getRole().getId().equals(roleAdminDGPS.getId())) {
                throw new IllegalArgumentException(
                        "L'utilisateur " + utilisateur.getEmail()
                                + " n'a pas le rôle UTILISATEUR_COTEMS ou ADMIN_DGPS");
            }

            // Vérifier que l'utilisateur n'est pas déjà assigné
            List<AssignationDossierCotems> existantes = getExistingAssignations(demandeId, typeDemande);
            boolean alreadyAssigned = existantes.stream()
                    .anyMatch(a -> a.getUtilisateurCotems().getId().equals(assignation.getUserId()));
            if (alreadyAssigned) {
                throw new IllegalStateException(
                        "L'utilisateur " + utilisateur.getEmail() + " est déjà assigné à ce dossier");
            }

            // Créer l'assignation (type-aware)
            AssignationDossierCotems newAssignation = createAssignation(typeDemande, demandeId);
            newAssignation.setUtilisateurCotems(utilisateur);
            newAssignation.setPeutFaireSynthese(assignation.getPeutFaireSynthese());
            newAssignation.setAccesTousDocuments(assignation.getAccesTousDocuments());
            newAssignation.setAssignePar(secretariat);
            newAssignation.setDateAssignation(LocalDateTime.now());
            newAssignation.setStatut(StatutAssignation.ACTIF);

            // Sauvegarder dans le bon repository
            AssignationDossierCotems saved = saveAssignation(newAssignation);
            assignations.add(saved);

            // Si accès sélectif, créer les liens vers les documents autorisés
            if (!assignation.getAccesTousDocuments() && assignation.getDocumentsAutorises() != null) {
                for (UUID documentId : assignation.getDocumentsAutorises()) {
                    DocumentAgrement document = documentAgrementRepository.findById(documentId)
                            .orElseThrow(() -> new IllegalArgumentException("Document non trouvé: " + documentId));

                    // Vérifier que le document appartient bien à cette demande
                    if (!document.getDemandeAgrement().getId().equals(demandeId)) {
                        throw new IllegalArgumentException(
                                "Le document " + documentId + " n'appartient pas à cette demande");
                    }

                    AssignationDocumentCotems assignationDoc = new AssignationDocumentCotems(
                            saved, document);
                    assignationDocumentRepository.save(assignationDoc);
                }
            }
        }

        // Envoyer le récépissé et mettre à jour le champ recipisse_envoye
        envoyerRecepisse(demandeId, typeDemande);

        return assignations.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Envoyer le récépissé de la demande d'agrément et mettre le champ
     * recipisse_envoye à true
     */
    private void envoyerRecepisse(UUID demandeId, TypeDemande typeDemande) {
        try {
            switch (typeDemande) {
                case MUTUELLE:
                    DemandeAgrement demandeMutuelle = demandeAgrementRepository.findById(demandeId)
                            .orElseThrow(() -> new IllegalArgumentException("Demande Mutuelle non trouvée"));

                    // Vérifier que le récépissé n'a pas déjà été envoyé
                    if (demandeMutuelle.getRecipisseEnvoye() != null && demandeMutuelle.getRecipisseEnvoye()) {
                        System.out.println("⚠️  Récépissé déjà envoyé pour la demande: " + demandeId);
                        return;
                    }

                    // Générer le PDF du récépissé
                    String cheminPdfMutuelle = recipisseService.genererRecepisse(
                            demandeId,
                            demandeMutuelle.getCode(),
                            "MUTUELLE",
                            demandeMutuelle.getNom(),
                            demandeMutuelle.getAbbreviation(),
                            demandeMutuelle.getAdresse(),
                            demandeMutuelle.getTelephone());

                    // Envoyer l'email avec le lien de téléchargement
                    emailService.envoyerEmailRecepisse(
                            demandeMutuelle.getEmailContact(),
                            demandeMutuelle.getNom(),
                            cheminPdfMutuelle);

                    // Marquer le récépissé comme envoyé
                    demandeMutuelle.setRecipisseEnvoye(true);
                    demandeAgrementRepository.save(demandeMutuelle);
                    System.out.println("✅ Récépissé généré et email envoyé pour la demande Mutuelle: " + demandeId);
                    break;

                case FEDERATION:
                    FederationDemandeAgrement demandeFederation = federationDemandeAgrementRepository
                            .findById(demandeId)
                            .orElseThrow(() -> new IllegalArgumentException("Demande Fédération non trouvée"));

                    // Vérifier que le récépissé n'a pas déjà été envoyé
                    if (demandeFederation.getRecipisseEnvoye() != null && demandeFederation.getRecipisseEnvoye()) {
                        System.out.println("⚠️  Récépissé déjà envoyé pour la demande: " + demandeId);
                        return;
                    }

                    // Générer le PDF du récépissé
                    String cheminPdfFederation = recipisseService.genererRecepisse(
                            demandeId,
                            demandeFederation.getCode(),
                            "FEDERATION",
                            demandeFederation.getNom(),
                            demandeFederation.getSigle(),
                            demandeFederation.getAdresse(),
                            demandeFederation.getTelephone());

                    // Envoyer l'email avec le lien de téléchargement
                    emailService.envoyerEmailRecepisse(
                            demandeFederation.getEmail(),
                            demandeFederation.getNom(),
                            cheminPdfFederation);

                    // Marquer le récépissé comme envoyé
                    demandeFederation.setRecipisseEnvoye(true);
                    federationDemandeAgrementRepository.save(demandeFederation);
                    System.out.println("✅ Récépissé généré et email envoyé pour la demande Fédération: " + demandeId);
                    break;

                case UNION:
                    UnionDemandeAgrement demandeUnion = unionDemandeAgrementRepository.findById(demandeId)
                            .orElseThrow(() -> new IllegalArgumentException("Demande Union non trouvée"));

                    // Vérifier que le récépissé n'a pas déjà été envoyé
                    if (demandeUnion.getRecipisseEnvoye() != null && demandeUnion.getRecipisseEnvoye()) {
                        System.out.println("⚠️  Récépissé déjà envoyé pour la demande: " + demandeId);
                        return;
                    }

                    // Générer le PDF du récépissé
                    String cheminPdfUnion = recipisseService.genererRecepisse(
                            demandeId,
                            demandeUnion.getCode(),
                            "UNION",
                            demandeUnion.getIntitule(),
                            demandeUnion.getAbreviation(),
                            demandeUnion.getAdresse(),
                            demandeUnion.getTelephone());

                    // Envoyer l'email avec le lien de téléchargement
                    emailService.envoyerEmailRecepisse(
                            demandeUnion.getEmail(),
                            demandeUnion.getIntitule(),
                            cheminPdfUnion);

                    // Marquer le récépissé comme envoyé
                    demandeUnion.setRecipisseEnvoye(true);
                    unionDemandeAgrementRepository.save(demandeUnion);
                    System.out.println("✅ Récépissé généré et email envoyé pour la demande Union: " + demandeId);
                    break;
            }
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'envoi du récépissé: " + e.getMessage());
            e.printStackTrace();
            // Ne pas lever d'exception pour ne pas interrompre l'assignation
        }
    }

    /**
     * Récupérer la demande en fonction de son type
     */
    private Object getDemande(UUID demandeId, TypeDemande type) {
        switch (type) {
            case MUTUELLE:
                return demandeAgrementRepository.findById(demandeId)
                        .orElseThrow(() -> new IllegalArgumentException("Demande Mutuelle non trouvée"));
            case FEDERATION:
                return federationDemandeAgrementRepository.findById(demandeId)
                        .orElseThrow(() -> new IllegalArgumentException("Demande Fédération non trouvée"));
            case UNION:
                return unionDemandeAgrementRepository.findById(demandeId)
                        .orElseThrow(() -> new IllegalArgumentException("Demande Union non trouvée"));
            default:
                throw new IllegalArgumentException("Type de demande inconnu: " + type);
        }
    }

    /**
     * Modifier les assignations d'un dossier
     */
    @Transactional
    public List<AssignationDossierResponse> modifierAssignations(
            UUID demandeId,
            AssignerDossierRequest request,
            UUID secretariatUserId) {

        // Déterminer le type de demande
        TypeDemande typeDemande = determineTypeDemande(demandeId);

        // Supprimer toutes les anciennes assignations (soft delete)
        List<AssignationDossierCotems> anciennes = getExistingAssignations(demandeId, typeDemande);

        for (AssignationDossierCotems ancienne : anciennes) {
            ancienne.softDelete();
            saveAssignation(ancienne);
        }

        // Créer les nouvelles assignations
        return assignerDossier(demandeId, request, secretariatUserId);
    }

    /**
     * Retirer une assignation spécifique (soft delete)
     */
    @Transactional
    public void retirerAssignation(UUID assignationId) {
        // Chercher l'assignation dans tous les types
        AssignationDossierCotems assignation = null;

        // Chercher dans les mutuelles
        Optional<AssignationDossierMutuelle> mutuelle = assignationMutuelleRepository
                .findByIdAndNotDeleted(assignationId);
        if (mutuelle.isPresent()) {
            assignation = mutuelle.get();
        }

        // Si pas trouvé, chercher dans les fédérations
        if (assignation == null) {
            Optional<AssignationDossierFederation> federation = assignationFederationRepository
                    .findByIdAndNotDeleted(assignationId);
            if (federation.isPresent()) {
                assignation = federation.get();
            }
        }

        // Si pas trouvé, chercher dans les unions
        if (assignation == null) {
            Optional<AssignationDossierUnion> union = assignationUnionRepository.findByIdAndNotDeleted(assignationId);
            if (union.isPresent()) {
                assignation = union.get();
            }
        }

        if (assignation == null) {
            throw new IllegalArgumentException("Assignation non trouvée");
        }

        assignation.softDelete();
        saveAssignation(assignation);
    }

    /**
     * Lister toutes les assignations d'un dossier (tous les types)
     */
    public List<AssignationDossierResponse> listerAssignations(UUID demandeId) {
        List<AssignationDossierCotems> assignations = new ArrayList<>();

        // Récupérer les assignations mutuelles
        assignations.addAll(assignationMutuelleRepository.findByDemandeAgrementIdAndNotDeleted(demandeId));

        // Récupérer les assignations fédérations
        assignations.addAll(assignationFederationRepository.findByDemandeAgrementIdAndNotDeleted(demandeId));

        // Récupérer les assignations unions
        assignations.addAll(assignationUnionRepository.findByDemandeAgrementIdAndNotDeleted(demandeId));

        return assignations.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Lister les dossiers assignés à un utilisateur COTEMS (tous les types)
     */
    public List<MesDossiersResponse> listerMesDossiers(UUID userId) {
        List<AssignationDossierCotems> assignations = new ArrayList<>();

        // Récupérer les assignations mutuelles
        assignations.addAll(assignationMutuelleRepository.findByUtilisateurCotemsIdAndNotDeleted(userId));

        // Récupérer les assignations fédérations
        assignations.addAll(assignationFederationRepository.findByUtilisateurCotemsIdAndNotDeleted(userId));

        // Récupérer les assignations unions
        assignations.addAll(assignationUnionRepository.findByUtilisateurCotemsIdAndNotDeleted(userId));

        return assignations.stream()
                .map(this::mapToMesDossiersResponse)
                .collect(Collectors.toList());
    }

    /**
     * Lister les dossiers assignés à un utilisateur COTEMS avec pagination (tous
     * les types)
     */
    public Page<MesDossiersResponse> listerMesDossiersPaginated(UUID userId, Pageable pageable) {
        // Note: Pagination est complexe avec plusieurs sources
        // Pour simplifier, on va combiner et paginer en mémoire
        List<AssignationDossierCotems> assignations = new ArrayList<>();
        assignations.addAll(assignationMutuelleRepository.findByUtilisateurCotemsIdAndNotDeleted(userId));
        assignations.addAll(assignationFederationRepository.findByUtilisateurCotemsIdAndNotDeleted(userId));
        assignations.addAll(assignationUnionRepository.findByUtilisateurCotemsIdAndNotDeleted(userId));

        List<MesDossiersResponse> responses = assignations.stream()
                .map(this::mapToMesDossiersResponse)
                .collect(Collectors.toList());

        // Appliquer la pagination en mémoire
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), responses.size());
        List<MesDossiersResponse> pageContent = responses.subList(start, end);

        return new org.springframework.data.domain.PageImpl<>(pageContent, pageable, responses.size());
    }

    /**
     * Lister les dossiers assignés à un utilisateur COTEMS avec filtres (tous les
     * types)
     * Note: Filtres par nom et statut
     */
    public Page<MesDossiersResponse> listerMesDossiersWithFilters(
            UUID userId,
            String nom,
            com.example.gestionmutuelles.Enum.StatutDemandeAgrement statut,
            Pageable pageable) {
        List<AssignationDossierCotems> assignations = new ArrayList<>();

        // Récupérer avec filtres de chaque type
        assignations.addAll(assignationMutuelleRepository
                .findByUserIdAndFilters(userId, nom, statut, Pageable.unpaged()).getContent());
        assignations.addAll(assignationFederationRepository
                .findByUserIdAndFilters(userId, nom, statut, Pageable.unpaged()).getContent());
        assignations.addAll(assignationUnionRepository.findByUserIdAndFilters(userId, nom, statut, Pageable.unpaged())
                .getContent());

        List<MesDossiersResponse> responses = assignations.stream()
                .map(this::mapToMesDossiersResponse)
                .collect(Collectors.toList());

        // Appliquer la pagination en mémoire
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), responses.size());
        List<MesDossiersResponse> pageContent = responses.subList(start, Math.min(end, responses.size()));

        return new org.springframework.data.domain.PageImpl<>(pageContent, pageable, responses.size());
    }

    /**
     * Récupérer une assignation spécifique avec les documents autorisés
     * Cherche dans tous les types (Mutuelles, Fédérations, Unions) par l'ID de la
     * demande
     */
    public AssignationDossierCotems getAssignationAvecDocuments(UUID demandeId, UUID userId) {
        // Chercher dans les mutuelles par l'ID de la demande
        Optional<AssignationDossierMutuelle> mutuelle = assignationMutuelleRepository
                .findByDemandeAgrementIdAndNotDeleted(demandeId)
                .stream()
                .filter(a -> a.getUtilisateurCotems().getId().equals(userId))
                .findFirst();
        if (mutuelle.isPresent()) {
            return mutuelle.get();
        }

        // Chercher dans les fédérations par l'ID de la demande
        Optional<AssignationDossierFederation> federation = assignationFederationRepository
                .findByDemandeAgrementIdAndNotDeleted(demandeId)
                .stream()
                .filter(a -> a.getUtilisateurCotems().getId().equals(userId))
                .findFirst();
        if (federation.isPresent()) {
            return federation.get();
        }

        // Chercher dans les unions par l'ID de la demande
        Optional<AssignationDossierUnion> union = assignationUnionRepository
                .findByDemandeAgrementIdAndNotDeleted(demandeId)
                .stream()
                .filter(a -> a.getUtilisateurCotems().getId().equals(userId))
                .findFirst();
        if (union.isPresent()) {
            return union.get();
        }

        throw new IllegalArgumentException("Assignation non trouvée pour la demande: " + demandeId);
    }

    /**
     * Vérifier si un utilisateur a accès à un document
     */
    public boolean utilisateurAAccesAuDocument(UUID userId, UUID demandeId, UUID documentId) {
        try {
            // Récupérer l'assignation par l'ID de la demande
            AssignationDossierCotems assignation = getAssignationAvecDocuments(demandeId, userId);

            // Si accès à tous les documents
            if (assignation.getAccesTousDocuments()) {
                return true;
            }

            // Sinon, vérifier si le document est dans la liste des autorisés
            return assignation.getDocumentsAutorises().stream()
                    .anyMatch(ad -> ad.getDocumentAgrement().getId().equals(documentId));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Vérifier si un utilisateur peut faire la synthèse
     */
    public boolean utilisateurPeutFaireSynthese(UUID userId, UUID demandeId) {
        try {
            AssignationDossierCotems assignation = getAssignationAvecDocuments(demandeId, userId);
            return assignation.getPeutFaireSynthese();
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Vérifier si un utilisateur est assigné à une demande (polymorphe)
     */
    public boolean utilisateurEstAsigne(UUID userId, UUID demandeId) {
        if (assignationMutuelleRepository.existsByDemandeAgrementIdAndUtilisateurCotemsIdAndNotDeleted(demandeId,
                userId)) {
            return true;
        }
        if (assignationFederationRepository.existsByDemandeAgrementIdAndUtilisateurCotemsIdAndNotDeleted(demandeId,
                userId)) {
            return true;
        }
        if (assignationUnionRepository.existsByDemandeAgrementIdAndUtilisateurCotemsIdAndNotDeleted(demandeId,
                userId)) {
            return true;
        }
        return false;
    }

    /**
     * Validations pour les assignations
     */
    private void validateAssignations(AssignerDossierRequest request, Object demande,
            Role roleUtilisateurCotems, Role roleAdminDGPS) {
        // Vérifier qu'il y a au moins une assignation
        if (request.getAssignations().isEmpty()) {
            throw new IllegalArgumentException("Au moins une assignation est requise");
        }

        // Compter le nombre d'utilisateurs qui peuvent faire la synthèse
        long nombreSynthese = request.getAssignations().stream()
                .filter(AssignationUtilisateurRequest::getPeutFaireSynthese)
                .count();

        if (nombreSynthese == 0) {
            throw new IllegalArgumentException(
                    "Au moins un utilisateur doit pouvoir faire la synthèse");
        }

        if (nombreSynthese > 1) {
            throw new IllegalArgumentException(
                    "Un seul utilisateur peut faire la synthèse");
        }

        // Vérifier qu'il n'y a pas de doublons d'utilisateurs
        Set<UUID> userIds = request.getAssignations().stream()
                .map(AssignationUtilisateurRequest::getUserId)
                .collect(Collectors.toSet());

        if (userIds.size() != request.getAssignations().size()) {
            throw new IllegalArgumentException("Un utilisateur ne peut pas être assigné plusieurs fois");
        }

        // Validation des documents peut être skippée ou faîte seulement pour les
        // mutuelles
        // Cette validation sera faite individuellement dans assignerDossier
    }

    /**
     * Mapper AssignationDossierCotems vers AssignationDossierResponse
     * Supporte le polymorphisme pour Mutuelle, Fédération et Union
     */
    private AssignationDossierResponse mapToResponse(AssignationDossierCotems assignation) {
        AssignationDossierResponse response = new AssignationDossierResponse();
        response.setId(assignation.getId());
        response.setPeutFaireSynthese(assignation.getPeutFaireSynthese());
        response.setAccesTousDocuments(assignation.getAccesTousDocuments());
        response.setDateAssignation(assignation.getDateAssignation());
        response.setStatut(assignation.getStatut());
        response.setCreatedAt(assignation.getCreatedAt());
        response.setUpdatedAt(assignation.getUpdatedAt());

        // Mapper les données spécifiques au type de demande
        if (assignation instanceof AssignationDossierMutuelle) {
            AssignationDossierMutuelle mutuelle = (AssignationDossierMutuelle) assignation;
            DemandeAgrement demande = mutuelle.getDemandeAgrement();
            response.setDemandeAgrementId(demande.getId());
            response.setDemandeCode(demande.getCode());
            response.setDemandeNom(demande.getNom());
        } else if (assignation instanceof AssignationDossierFederation) {
            AssignationDossierFederation federation = (AssignationDossierFederation) assignation;
            FederationDemandeAgrement demande = federation.getDemandeAgrement();
            response.setDemandeAgrementId(demande.getId());
            response.setDemandeCode(demande.getCode());
            response.setDemandeNom(demande.getNom());
        } else if (assignation instanceof AssignationDossierUnion) {
            AssignationDossierUnion union = (AssignationDossierUnion) assignation;
            UnionDemandeAgrement demande = union.getDemandeAgrement();
            response.setDemandeAgrementId(demande.getId());
            response.setDemandeCode(demande.getCode() != null ? demande.getCode() : "");
            response.setDemandeNom(demande.getIntitule());
        }

        // Utilisateur COTEMS
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("id", assignation.getUtilisateurCotems().getId());
        userMap.put("email", assignation.getUtilisateurCotems().getEmail());
        userMap.put("nom", assignation.getUtilisateurCotems().getNom());
        userMap.put("prenom", assignation.getUtilisateurCotems().getPrenom());
        response.setUtilisateurCotems(userMap);

        // Assigné par
        if (assignation.getAssignePar() != null) {
            Map<String, Object> assigneParMap = new HashMap<>();
            assigneParMap.put("id", assignation.getAssignePar().getId());
            assigneParMap.put("email", assignation.getAssignePar().getEmail());
            assigneParMap.put("nom", assignation.getAssignePar().getNom());
            assigneParMap.put("prenom", assignation.getAssignePar().getPrenom());
            response.setAssignePar(assigneParMap);
        }

        // Documents autorisés (si accès sélectif)
        if (!assignation.getAccesTousDocuments() && assignation.getDocumentsAutorises() != null) {
            List<Map<String, Object>> docs = assignation.getDocumentsAutorises().stream()
                    .map(ad -> {
                        Map<String, Object> docMap = new HashMap<>();
                        docMap.put("id", ad.getDocumentAgrement().getId());
                        docMap.put("typeDocument", ad.getDocumentAgrement().getTypeDocument());
                        docMap.put("nomFichier", ad.getDocumentAgrement().getNomFichier());
                        return docMap;
                    })
                    .collect(Collectors.toList());
            response.setDocumentsAutorises(docs);
        }

        return response;
    }

    /**
     * Mapper AssignationDossierCotems vers MesDossiersResponse
     * Supporte le polymorphisme pour Mutuelle, Fédération et Union
     */
    private MesDossiersResponse mapToMesDossiersResponse(AssignationDossierCotems assignation) {
        MesDossiersResponse response = new MesDossiersResponse();
        response.setAssignationId(assignation.getId());
        response.setDateAssignation(assignation.getDateAssignation().toString());
        response.setPeutFaireSynthese(assignation.getPeutFaireSynthese());
        response.setAccesTousDocuments(assignation.getAccesTousDocuments());

        // Mapper les données spécifiques au type de demande
        if (assignation instanceof AssignationDossierMutuelle) {
            AssignationDossierMutuelle mutuelle = (AssignationDossierMutuelle) assignation;
            DemandeAgrement demande = mutuelle.getDemandeAgrement();
            response.setDemandeAgrementId(demande.getId());
            response.setCode(demande.getCode());
            response.setNom(demande.getNom());
            response.setEmailContact(demande.getEmailContact());
            response.setStatut(demande.getStatut().toString());
            response.setTypeDemande("MUTUELLE");
        } else if (assignation instanceof AssignationDossierFederation) {
            AssignationDossierFederation federation = (AssignationDossierFederation) assignation;
            FederationDemandeAgrement demande = federation.getDemandeAgrement();
            response.setDemandeAgrementId(demande.getId());
            response.setCode(demande.getCode());
            response.setNom(demande.getNom());
            response.setEmailContact(demande.getEmail() != null ? demande.getEmail() : "");
            response.setStatut(demande.getStatut().toString());
            response.setTypeDemande("FEDERATION");
        } else if (assignation instanceof AssignationDossierUnion) {
            AssignationDossierUnion union = (AssignationDossierUnion) assignation;
            UnionDemandeAgrement demande = union.getDemandeAgrement();
            response.setDemandeAgrementId(demande.getId());
            response.setCode(demande.getCode() != null ? demande.getCode() : "");
            response.setNom(demande.getIntitule());
            response.setEmailContact(demande.getEmail() != null ? demande.getEmail() : "");
            response.setStatut(demande.getDemandeStatut().toString());
            response.setTypeDemande("UNION");
        }

        // Assigné par
        if (assignation.getAssignePar() != null) {
            Map<String, Object> assigneParMap = new HashMap<>();
            assigneParMap.put("id", assignation.getAssignePar().getId());
            assigneParMap.put("nom", assignation.getAssignePar().getNom());
            assigneParMap.put("prenom", assignation.getAssignePar().getPrenom());
            response.setAssignePar(assigneParMap);
        }

        // Documents autorisés (si accès sélectif)
        if (!assignation.getAccesTousDocuments() && assignation.getDocumentsAutorises() != null) {
            List<Map<String, Object>> docs = assignation.getDocumentsAutorises().stream()
                    .map(ad -> {
                        Map<String, Object> docMap = new HashMap<>();
                        docMap.put("id", ad.getDocumentAgrement().getId());
                        docMap.put("typeDocument", ad.getDocumentAgrement().getTypeDocument());
                        docMap.put("nomFichier", ad.getDocumentAgrement().getNomFichier());
                        return docMap;
                    })
                    .collect(Collectors.toList());
            response.setDocumentsAutorises(docs);
        }

        // TODO: Ajouter nombre de commentaires et existence de synthèse
        response.setNombreCommentaires(0L);
        response.setSyntheseExiste(false);

        return response;
    }

    /**
     * Récupérer les détails de la demande de manière polymorphe
     * Retourne un Map avec les champs de la demande (quel que soit le type)
     */
    public Map<String, Object> getDemandeDetails(UUID demandeId) {
        Map<String, Object> demandeMap = new HashMap<>();

        TypeDemande type = determineTypeDemande(demandeId);
        demandeMap.put("id", demandeId);
        demandeMap.put("typeDemande", type.toString());

        switch (type) {
            case MUTUELLE:
                DemandeAgrement mutuelle = demandeAgrementRepository.findById(demandeId)
                        .orElseThrow(() -> new IllegalArgumentException("DemandeAgrement non trouvée: " + demandeId));
                demandeMap.put("code", mutuelle.getCode());
                demandeMap.put("nom", mutuelle.getNom());
                demandeMap.put("emailContact", mutuelle.getEmailContact());
                demandeMap.put("statut", mutuelle.getStatut().toString());
                demandeMap.put("type", mutuelle.getType());
                demandeMap.put("dateCreation", mutuelle.getDateSoumission());
                demandeMap.put("dateTraitement", mutuelle.getDateTraitement());
                demandeMap.put("motifRejet", mutuelle.getMotifRejet());
                break;

            case FEDERATION:
                FederationDemandeAgrement federation = federationDemandeAgrementRepository.findById(demandeId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "FederationDemandeAgrement non trouvée: " + demandeId));
                demandeMap.put("code", federation.getCode());
                demandeMap.put("nom", federation.getNom());
                demandeMap.put("emailContact", federation.getEmail());
                demandeMap.put("statut", federation.getStatut().toString());
                demandeMap.put("dateCreation", federation.getDateSoumission());
                demandeMap.put("dateTraitement", federation.getDateTraitement());
                demandeMap.put("motifRejet", federation.getMotifRejet());
                break;

            case UNION:
                UnionDemandeAgrement union = unionDemandeAgrementRepository.findById(demandeId)
                        .orElseThrow(
                                () -> new IllegalArgumentException("UnionDemandeAgrement non trouvée: " + demandeId));
                demandeMap.put("code", union.getCode());
                demandeMap.put("nom", union.getIntitule());
                demandeMap.put("emailContact", union.getEmail());
                demandeMap.put("statut", union.getDemandeStatut().toString());
                demandeMap.put("dateCreation", union.getDateSoumission());
                demandeMap.put("dateTraitement", union.getDateTraitement());
                demandeMap.put("motifRejet", union.getMotifRejet());
                break;
        }

        return demandeMap;
    }
}
