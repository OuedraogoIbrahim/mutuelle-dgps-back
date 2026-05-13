package com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Service;

import com.example.gestionmutuelles.Entity.*;
import com.example.gestionmutuelles.Enum.StatutDemandeAgrement;
import com.example.gestionmutuelles.Enum.StatutMutuelle;
import com.example.gestionmutuelles.Enum.StatutUser;
import com.example.gestionmutuelles.Enum.TypeDocumentAgrement;
import com.example.gestionmutuelles.Enum.TypeMutuelle;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.*;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Repository.DemandeAgrementRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Repository.DocumentAgrementRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Repository.FederationDemandeAgrementRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Repository.MembreBureauRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Repository.UnionDemandeAgrementRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.repository.RegionRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.Repository.FederationRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.Service.FederationServiceImpl;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.Repository.UnionRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.Service.UnionServiceImpl;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.service.MutuelleServiceImpl;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.RoleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.UserRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service.EmailService;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.Normalizer;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class DemandeAgrementService {

    private final DemandeAgrementRepository demandeAgrementRepository;
    private final FederationDemandeAgrementRepository federationDemandeAgrementRepository;
    private final UnionDemandeAgrementRepository unionDemandeAgrementRepository;
    private final DocumentAgrementRepository documentAgrementRepository;
    private final MembreBureauRepository membreBureauRepository;
    private final MutuelleRepository mutuelleRepository;
    private final RegionRepository regionRepository;
    private final FederationRepository federationRepository;
    private final UnionRepository unionRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final UserService userService;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final MutuelleServiceImpl mutuelleService;
    private final UnionServiceImpl unionService;
    private final FederationServiceImpl federationService;

    @PersistenceContext
    private EntityManager entityManager;

    @Value("${app.upload.dir:uploads/agrement}")
    private String uploadDir;

    @Value("${app.base-url:localhost:8080}")
    private String baseUrl;

    public DemandeAgrementService(
            DemandeAgrementRepository demandeAgrementRepository,
            FederationDemandeAgrementRepository federationDemandeAgrementRepository,
            UnionDemandeAgrementRepository unionDemandeAgrementRepository,
            DocumentAgrementRepository documentAgrementRepository,
            MembreBureauRepository membreBureauRepository,
            MutuelleRepository mutuelleRepository,
            RegionRepository regionRepository,
            FederationRepository federationRepository,
            UnionRepository unionRepository,
            UserRepository userRepository,
            EmailService emailService,
            UserService userService,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            MutuelleServiceImpl mutuelleService,
            UnionServiceImpl unionService,
            FederationServiceImpl federationService) {
        this.demandeAgrementRepository = demandeAgrementRepository;
        this.federationDemandeAgrementRepository = federationDemandeAgrementRepository;
        this.unionDemandeAgrementRepository = unionDemandeAgrementRepository;
        this.documentAgrementRepository = documentAgrementRepository;
        this.membreBureauRepository = membreBureauRepository;
        this.mutuelleRepository = mutuelleRepository;
        this.regionRepository = regionRepository;
        this.federationRepository = federationRepository;
        this.unionRepository = unionRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.userService = userService;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.mutuelleService = mutuelleService;
        this.unionService = unionService;
        this.federationService = federationService;
    }

    /**
     * Génère un code unique pour la demande d'agrément
     * Format: DA-YYYYMMDD-XXX (ex: DA-20260128-001)
     */
    private String genererCodeUnique() {
        String datePrefix = java.time.LocalDate.now().format(
                java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));

        int compteur = 1;
        String code;

        do {
            code = String.format("DA-%s-%03d", datePrefix, compteur);
            compteur++;
        } while (demandeAgrementRepository.existsByCode(code));

        return code;
    }

    /**
     * Crée une nouvelle demande d'agrément depuis le portail public
     */
    @Transactional
    public DemandeAgrementResponse creerDemande(DemandeAgrementCreateRequest request) {
        // Générer un code unique automatiquement
        String codeGenere = genererCodeUnique();

        // Créer la demande
        DemandeAgrement demande = new DemandeAgrement();
        demande.setCode(codeGenere);
        demande.setNom(request.getNom());
        demande.setAbbreviation(request.getAbbreviation());
        demande.setEmailContact(request.getEmailContact());
        demande.setAdresse(request.getAdresse());
        demande.setTelephone(request.getTelephone());
        demande.setType(request.getType());
        demande.setMontantCotisation(request.getMontantCotisation());
        demande.setDureeObservationMois(request.getDureeObservationMois());
        demande.setAlerteNombreContact(request.getAlerteNombreContact());
        demande.setAlerteNombreMandatParPersonne(request.getAlerteNombreMandatParPersonne());
        demande.setAlerteDureePenaliteJours(request.getAlerteDureePenaliteJours());
        demande.setNumeroArticle(request.getNumeroArticle());
        demande.setDateSignature(request.getDateSignature());
        demande.setNumeroArrete(request.getNumeroArrete());
        demande.setStatut(StatutDemandeAgrement.EN_ATTENTE);

        // Récupérer les entités liées par leurs IDs
        if (request.getRegionId() != null) {
            Region region = entityManager.getReference(Region.class, request.getRegionId());
            demande.setRegion(region);
        }
        if (request.getProvinceId() != null) {
            Province province = entityManager.getReference(Province.class, request.getProvinceId());
            demande.setProvince(province);
        }
        if (request.getCommuneId() != null) {
            Commune commune = entityManager.getReference(Commune.class, request.getCommuneId());
            demande.setCommune(commune);
        }
        if (request.getUnionId() != null) {
            Union union = entityManager.getReference(Union.class, request.getUnionId());
            demande.setUnion(union);
        }
        if (request.getStructureAccompagnementId() != null) {
            StructureAccompagnement structure = entityManager.getReference(
                    StructureAccompagnement.class, request.getStructureAccompagnementId());
            demande.setStructureAccompagnement(structure);
        }

        demande = demandeAgrementRepository.save(demande);

        // ÉTAPE 1 : Créer la Mutuelle dans une transaction séparée (après que la
        // demande soit sauvegardée)
        if (request.getUnionId() == null) {
            creerMutuelleTransactionSeparee(request);
        }

        // Envoyer email de confirmation
        emailService.envoyerEmailConfirmationDemande(
                request.getEmailContact(),
                request.getNom(),
                demande.getCode());

        return mapToResponse(demande);
    }

    /**
     * Crée une demande d'agrément complète avec tous les documents en une seule
     * fois
     */
    @Transactional
    public DemandeAgrementResponse creerDemandeComplete(
            DemandeAgrementCreateRequest request,
            MultipartFile demandeAgrementDoc,
            MultipartFile procesVerbalAG,
            MultipartFile casierJudiciaire,
            MultipartFile rapportFaisabilite,
            MultipartFile statutsMutuelle,
            MultipartFile reglementInterieur) {

        // Créer d'abord la demande
        DemandeAgrementResponse response = creerDemande(request);
        UUID demandeId = response.getId();

        try {
            // Uploader tous les documents
            uploadDocument(demandeId, TypeDocumentAgrement.DEMANDE_AGREMENT, demandeAgrementDoc);
            uploadDocument(demandeId, TypeDocumentAgrement.PROCES_VERBAL_AG, procesVerbalAG);
            uploadDocument(demandeId, TypeDocumentAgrement.CASIER_JUDICIAIRE, casierJudiciaire);
            uploadDocument(demandeId, TypeDocumentAgrement.RAPPORT_FAISABILITE, rapportFaisabilite);
            uploadDocument(demandeId, TypeDocumentAgrement.STATUTS_MUTUELLE, statutsMutuelle);
            uploadDocument(demandeId, TypeDocumentAgrement.REGLEMENT_INTERIEUR, reglementInterieur);

            // Récupérer la demande avec les documents
            return getDemandeById(demandeId);

        } catch (IOException e) {
            // En cas d'erreur d'upload, supprimer la demande créée
            demandeAgrementRepository.deleteById(demandeId);
            throw new RuntimeException("Erreur lors de l'upload des documents: " + e.getMessage(), e);
        }
    }

    /**
     * Upload un document pour une demande
     */
    @Transactional
    public void uploadDocument(UUID demandeId, TypeDocumentAgrement typeDocument, MultipartFile file)
            throws IOException {
        DemandeAgrement demande = demandeAgrementRepository.findById(demandeId)
                .orElseThrow(() -> new IllegalArgumentException("Demande non trouvée"));

        // Vérifier que la demande est en attente ou documents incomplets
        if (demande.getStatut() != StatutDemandeAgrement.EN_ATTENTE &&
                demande.getStatut() != StatutDemandeAgrement.DOCUMENTS_INCOMPLETS) {
            throw new IllegalStateException("Impossible d'ajouter des documents à cette demande");
        }

        // Créer le répertoire si nécessaire
        Path uploadPath = Paths.get(uploadDir, demandeId.toString());
        Files.createDirectories(uploadPath);

        // Générer un nom de fichier unique
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf("."))
                : "";
        String filename = typeDocument.name() + "_" + System.currentTimeMillis() + extension;
        Path filePath = uploadPath.resolve(filename);

        // Copier le fichier
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Vérifier si un document de ce type existe déjà
        documentAgrementRepository.findByDemandeAgrementIdAndTypeDocument(demandeId, typeDocument)
                .ifPresent(doc -> {
                    // Supprimer l'ancien fichier
                    try {
                        Files.deleteIfExists(Paths.get(doc.getCheminFichier()));
                    } catch (IOException e) {
                        // Log l'erreur mais continue
                    }
                    documentAgrementRepository.delete(doc);
                });

        // Créer le document
        DocumentAgrement document = new DocumentAgrement();
        document.setDemandeAgrement(demande);
        document.setTypeDocument(typeDocument);
        document.setNomFichier(originalFilename);
        document.setCheminFichier(filePath.toString());
        document.setTypeMime(file.getContentType());
        document.setTailleFichier(file.getSize());
        document.setEstValide(false);

        documentAgrementRepository.save(document);
    }

    /**
     * Liste toutes les demandes avec filtres optionnels (nom et statut)
     */
    @Transactional(readOnly = true)
    public Page<DemandeAgrementResponse> listerDemandes(
            String nom,
            StatutDemandeAgrement statut,
            Pageable pageable) {
        return demandeAgrementRepository.findByFilters(nom, statut, pageable)
                .map(this::mapToResponse);
    }

    /**
     * Récupère une demande par son ID
     */
    @Transactional(readOnly = true)
    public DemandeAgrementResponse getDemandeById(UUID id) {
        DemandeAgrement demande = demandeAgrementRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Demande non trouvée"));
        return mapToResponse(demande);
    }

    /**
     * Récupère une demande par son code
     */
    @Transactional(readOnly = true)
    public DemandeAgrementResponse getDemandeByCode(String code) {
        DemandeAgrement demande = demandeAgrementRepository.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Demande non trouvée"));
        return mapToResponse(demande);
    }

    /**
     * Liste toutes les demandes d'agrément des FÉDÉRATIONS avec filtres optionnels
     */
    @Transactional(readOnly = true)
    public Page<DemandeAgrementResponse> listerDemandesFederations(
            String nom,
            StatutDemandeAgrement statut,
            Pageable pageable) {
        return federationDemandeAgrementRepository.findByFilters(nom, statut, pageable)
                .map(this::mapToResponse);
    }

    /**
     * Récupère une demande d'agrément d'une FÉDÉRATION par ID
     */
    @Transactional(readOnly = true)
    public DemandeAgrementResponse getDemandeFederationById(UUID id) {
        var federation = federationDemandeAgrementRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Demande de fédération non trouvée"));
        return mapToResponse(federation);
    }

    /**
     * Liste toutes les demandes d'agrément des UNIONS avec filtres optionnels
     */
    @Transactional(readOnly = true)
    public Page<DemandeAgrementResponse> listerDemandesUnions(
            String nom,
            StatutDemandeAgrement statut,
            Pageable pageable) {
        return unionDemandeAgrementRepository.findByFilters(nom, statut, pageable)
                .map(this::mapToResponse);
    }

    /**
     * Récupère une demande d'agrément d'une UNION par ID
     */
    @Transactional(readOnly = true)
    public DemandeAgrementResponse getDemandeUnionById(UUID id) {
        var union = unionDemandeAgrementRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Demande d'union non trouvée"));
        return mapToResponse(union);
    }

    /**
     * Approuve une demande et crée la mutuelle
     */
    @Transactional
    public DemandeAgrementResponse approuverDemande(UUID demandeId, UUID adminId, ApprouverDemandeRequest request) {
        DemandeAgrement demande = demandeAgrementRepository.findById(demandeId)
                .orElseThrow(() -> new IllegalArgumentException("Demande non trouvée"));

        if (demande.getStatut() == StatutDemandeAgrement.APPROUVEE) {
            throw new IllegalStateException("Cette demande est déjà approuvée");
        }

        if (demande.getStatut() == StatutDemandeAgrement.REJETEE) {
            throw new IllegalStateException("Cette demande a été rejetée");
        }

        // Vérifier que tous les documents requis sont présents
        // long nbDocuments = documentAgrementRepository.countDocumentsTypes(demandeId);
        // if (nbDocuments < TypeDocumentAgrement.values().length) {
        // throw new IllegalStateException("Tous les documents requis ne sont pas
        // présents");
        // }

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new IllegalArgumentException("Admin non trouvé"));

        Mutuelle mutuelle;

        // Vérifier si la demande a déjà une mutuelle (cas d'une mutuelle existante qui
        // demande l'agrément)
        if (demande.getMutuelleCreee() != null) {
            // Cas 1 : La mutuelle existe déjà (demande depuis le portail mutuelle)
            System.out.println(
                    ">>> APPROBATION: La demande a déjà une mutuelle ID: " + demande.getMutuelleCreee().getId());
            mutuelle = demande.getMutuelleCreee();

            // Mettre à jour les informations de la mutuelle existante
            mutuelle.setCode(demande.getCode());
            mutuelle.setNom(demande.getNom());
            mutuelle.setAbbreviation(demande.getAbbreviation());
            mutuelle.setMail(demande.getEmailContact());
            mutuelle.setAdresse(demande.getAdresse());
            mutuelle.setTelephone(demande.getTelephone());
            mutuelle.setType(demande.getType());
            mutuelle.setRegion(demande.getRegion());
            mutuelle.setProvince(demande.getProvince());
            mutuelle.setCommune(demande.getCommune());
            mutuelle.setUnion(demande.getUnion());
            mutuelle.setMontantCotisation(demande.getMontantCotisation());
            mutuelle.setStructureAccompagnement(demande.getStructureAccompagnement());
            mutuelle.setDureeObservationMois(demande.getDureeObservationMois());
            mutuelle.setAlerteNombreContact(demande.getAlerteNombreContact());
            mutuelle.setAlerteNombreMandatParPersonne(demande.getAlerteNombreMandatParPersonne());
            mutuelle.setAlerteDureePenaliteJours(demande.getAlerteDureePenaliteJours());
            mutuelle.setStatut(StatutMutuelle.ACTIVE);
            mutuelle.setEstAgreee(true);

            mutuelle = mutuelleRepository.save(mutuelle);
            System.out.println(">>> APPROBATION: Mutuelle existante mise à jour, ID reste: " + mutuelle.getId());

        } else {
            // Cas 2 : Créer une nouvelle mutuelle (demande publique ou admin COTEMS)
            System.out.println(">>> APPROBATION: Aucune mutuelle existante, création d'une nouvelle");
            mutuelle = new Mutuelle();
            mutuelle.setCode(demande.getCode());
            mutuelle.setNom(demande.getNom());
            mutuelle.setAbbreviation(demande.getAbbreviation());
            mutuelle.setMail(demande.getEmailContact());
            mutuelle.setAdresse(demande.getAdresse());
            mutuelle.setTelephone(demande.getTelephone());
            mutuelle.setType(demande.getType());
            mutuelle.setRegion(demande.getRegion());
            mutuelle.setProvince(demande.getProvince());
            mutuelle.setCommune(demande.getCommune());
            mutuelle.setUnion(demande.getUnion());
            mutuelle.setMontantCotisation(demande.getMontantCotisation());
            mutuelle.setStructureAccompagnement(demande.getStructureAccompagnement());
            mutuelle.setDureeObservationMois(demande.getDureeObservationMois());
            mutuelle.setAlerteNombreContact(demande.getAlerteNombreContact());
            mutuelle.setAlerteNombreMandatParPersonne(demande.getAlerteNombreMandatParPersonne());
            mutuelle.setAlerteDureePenaliteJours(demande.getAlerteDureePenaliteJours());
            mutuelle.setStatut(StatutMutuelle.ACTIVE);
            mutuelle.setEstAgreee(true);

            mutuelle = mutuelleRepository.save(mutuelle);
            System.out.println(">>> APPROBATION: Nouvelle mutuelle créée, ID: " + mutuelle.getId());

            // Lier la nouvelle mutuelle à la demande
            demande.setMutuelleCreee(mutuelle);
        }

        // Mettre à jour la demande (sans toucher à mutuelleCreee si elle existait déjà)
        // Mettre à jour la demande (sans toucher à mutuelleCreee si elle existait déjà)
        demande.setStatut(StatutDemandeAgrement.APPROUVEE);
        demande.setDateTraitement(Instant.now());
        demande.setDateApprobation(Instant.now());
        demande.setTraitePar(admin);
        demande.setCommentaireAdmin(request.getCommentaireAdmin());
        // Ne pas faire setMutuelleCreee ici si elle existe déjà - déjà fait dans le
        // if/else ci-dessus

        demande = demandeAgrementRepository.save(demande);

        // Envoyer email d'approbation
        emailService.envoyerEmailApprobationAgrement(
                demande.getEmailContact(),
                demande.getNom(),
                demande.getCode(),
                mutuelle.getId().toString());

        return mapToResponse(demande);
    }

    /**
     * Rejette une demande
     */
    @Transactional
    public DemandeAgrementResponse rejeterDemande(UUID demandeId, UUID adminId, RejeterDemandeRequest request) {
        DemandeAgrement demande = demandeAgrementRepository.findById(demandeId)
                .orElseThrow(() -> new IllegalArgumentException("Demande non trouvée"));

        if (demande.getStatut() == StatutDemandeAgrement.APPROUVEE) {
            throw new IllegalStateException("Cette demande est déjà approuvée");
        }

        if (demande.getStatut() == StatutDemandeAgrement.REJETEE) {
            throw new IllegalStateException("Cette demande est déjà rejetée");
        }

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new IllegalArgumentException("Admin non trouvé"));

        demande.setStatut(StatutDemandeAgrement.REJETEE);
        demande.setDateTraitement(Instant.now());
        demande.setTraitePar(admin);
        demande.setMotifRejet(request.getMotifRejet());
        demande.setCommentaireAdmin(request.getCommentaireAdmin());

        demande = demandeAgrementRepository.save(demande);

        // Envoyer email de rejet
        emailService.envoyerEmailRejetAgrement(
                demande.getEmailContact(),
                demande.getNom(),
                demande.getCode(),
                request.getMotifRejet());

        return mapToResponse(demande);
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
        response.setDomaineActivite(demande.getDomaineActivite());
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
                    null)); // Region n'a pas de code
        }
        if (demande.getProvince() != null) {
            response.setProvince(new DemandeAgrementResponse.LocalisationInfo(
                    demande.getProvince().getId(),
                    demande.getProvince().getNom(),
                    null)); // Province n'a pas de code
        }
        if (demande.getCommune() != null) {
            response.setCommune(new DemandeAgrementResponse.LocalisationInfo(
                    demande.getCommune().getId(),
                    demande.getCommune().getNom(),
                    null)); // Commune n'a pas de code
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

        // Documents
        List<DemandeAgrementResponse.DocumentInfo> documents = demande.getDocuments().stream()
                .map(doc -> {
                    DemandeAgrementResponse.DocumentInfo docInfo = new DemandeAgrementResponse.DocumentInfo();
                    docInfo.setId(doc.getId());
                    docInfo.setTypeDocument(doc.getTypeDocument().name());
                    docInfo.setTypeDocumentDescription(doc.getTypeDocument().getDescription());
                    docInfo.setNomFichier(doc.getNomFichier());
                    docInfo.setCheminFichier(doc.getCheminFichier());
                    docInfo.setTypeMime(doc.getTypeMime());
                    docInfo.setTailleFichier(doc.getTailleFichier());
                    docInfo.setEstValide(doc.getEstValide());
                    docInfo.setCommentaireAdmin(doc.getCommentaireAdmin());
                    docInfo.setDateUpload(doc.getDateUpload());
                    docInfo.setDateValidation(doc.getDateValidation());

                    // Utiliser l'URL complète : baseUrl + "/" + chemin du fichier
                    String urlCompleteDocument = baseUrl + "/" + doc.getCheminFichier();
                    docInfo.setUrlTelechargement(urlCompleteDocument);

                    return docInfo;
                })
                .collect(Collectors.toList());
        response.setDocuments(documents);

        // Membres du Bureau
        List<MembreBureau> membresBureau = membreBureauRepository
                .findByDemandeAgrementIdOrderByCreatedAtAsc(demande.getId());
        List<DemandeAgrementResponse.MembreBureauInfo> membresBureauInfos = new ArrayList<>();

        for (MembreBureau membre : membresBureau) {
            DemandeAgrementResponse.MembreBureauInfo membreInfo = new DemandeAgrementResponse.MembreBureauInfo();
            membreInfo.setId(membre.getId());
            membreInfo.setNom(membre.getNom());
            membreInfo.setPrenom(membre.getPrenom());
            membreInfo.setTelephone(membre.getTelephone());
            membreInfo.setFonction(membre.getFonction());
            membreInfo.setType(membre.getType().name());
            membreInfo.setAppartientConseilAdministration(membre.getAppartientConseilAdministration());

            // Utiliser l'URL complète : baseUrl + "/" + chemin du cassier judiciaire
            String urlCompleteCassier = baseUrl + "/" + membre.getCassierJudiaireUrl();
            membreInfo.setUrlCassierJudiciaire(urlCompleteCassier);

            membresBureauInfos.add(membreInfo);
        }

        response.setMembresBureau(membresBureauInfos);

        // Statut et traitement
        response.setStatut(demande.getStatut());
        response.setDateSoumission(demande.getDateSoumission());
        response.setDateTraitement(demande.getDateTraitement());
        response.setDateApprobation(demande.getDateApprobation());
        response.setCommentaireAdmin(demande.getCommentaireAdmin());
        response.setMotifRejet(demande.getMotifRejet());
        response.setNumeroImmatriculation(demande.getNumeroImmatriculation());
        response.setNumeroArticle(demande.getNumeroArticle());
        response.setDateSignature(demande.getDateSignature());
        response.setNumeroArrete(demande.getNumeroArrete());

        if (demande.getTraitePar() != null) {
            response.setTraitePar(new DemandeAgrementResponse.UserInfo(
                    demande.getTraitePar().getId(),
                    demande.getTraitePar().getUsername(),
                    demande.getTraitePar().getNom(),
                    demande.getTraitePar().getPrenom()));
        }

        if (demande.getMutuelleCreee() != null) {
            response.setMutuelleCreeeId(demande.getMutuelleCreee().getId());
        }

        response.setCreatedAt(demande.getCreatedAt());
        response.setUpdatedAt(demande.getUpdatedAt());

        return response;
    }

    /**
     * Mapper une entité FederationDemandeAgrement vers un DTO Response
     */
    private DemandeAgrementResponse mapToResponse(FederationDemandeAgrement federation) {
        DemandeAgrementResponse response = new DemandeAgrementResponse();
        response.setId(federation.getId());
        response.setCode(federation.getCode());
        response.setNom(federation.getNom());
        response.setAbbreviation(federation.getSigle());
        response.setEmailContact(federation.getEmail());
        response.setAdresse(federation.getAdresse());
        response.setTelephone(federation.getTelephone());
        response.setDomaineActivite(federation.getDomaineActivite());

        // Informations spécifiques aux fédérations
        response.setSiege(federation.getSiege());
        response.setNomPresident(federation.getNomPresident());
        response.setPrenomPresident(federation.getPrenomPresident());
        response.setTelephonePresident(federation.getTelephonePresident());
        response.setNumeroImmatriculation(federation.getNumeroImmatriculation());
        response.setNumeroArrete(federation.getNumeroArrete());
        response.setNumeroArticle(federation.getNumeroArticle());
        response.setDateSignature(federation.getDateSignature());
        response.setDescription(federation.getDescription());

        // Documents
        List<DemandeAgrementResponse.DocumentInfo> documents = federation.getDocuments().stream()
                .map(doc -> {
                    DemandeAgrementResponse.DocumentInfo docInfo = new DemandeAgrementResponse.DocumentInfo();
                    docInfo.setId(doc.getId());
                    docInfo.setTypeDocument(doc.getTypeDocument().name());
                    docInfo.setTypeDocumentDescription(doc.getTypeDocument().getDescription());
                    docInfo.setNomFichier(doc.getNomFichier());
                    docInfo.setCheminFichier(doc.getCheminFichier());
                    docInfo.setTypeMime(doc.getTypeMime());
                    docInfo.setTailleFichier(doc.getTailleFichier());
                    docInfo.setEstValide(doc.getEstValide());
                    docInfo.setCommentaireAdmin(doc.getCommentaireAdmin());
                    docInfo.setDateUpload(doc.getDateUpload());
                    docInfo.setDateValidation(doc.getDateValidation());

                    // Utiliser l'URL complète : baseUrl + "/" + chemin du fichier
                    String urlCompleteDocument = baseUrl + doc.getCheminFichier();
                    docInfo.setUrlTelechargement(urlCompleteDocument);

                    return docInfo;
                })
                .collect(Collectors.toList());
        response.setDocuments(documents);

        // Membres du Bureau
        List<MembreBureau> membresBureau = membreBureauRepository
                .findByDemandeAgrementIdOrderByCreatedAtAsc(federation.getId());
        List<DemandeAgrementResponse.MembreBureauInfo> membresBureauInfos = new ArrayList<>();

        for (MembreBureau membre : membresBureau) {
            DemandeAgrementResponse.MembreBureauInfo membreInfo = new DemandeAgrementResponse.MembreBureauInfo();
            membreInfo.setId(membre.getId());
            membreInfo.setNom(membre.getNom());
            membreInfo.setPrenom(membre.getPrenom());
            membreInfo.setTelephone(membre.getTelephone());
            membreInfo.setFonction(membre.getFonction());
            membreInfo.setType(membre.getType().name());
            membreInfo.setAppartientConseilAdministration(membre.getAppartientConseilAdministration());

            // Utiliser l'URL complète : baseUrl + "/" + chemin du cassier judiciaire
            String urlCompleteCassier = baseUrl + "/" + membre.getCassierJudiaireUrl();
            membreInfo.setUrlCassierJudiciaire(urlCompleteCassier);

            membresBureauInfos.add(membreInfo);
        }

        response.setMembresBureau(membresBureauInfos);

        // Statut et traitement
        response.setStatut(federation.getStatut());
        response.setDateSoumission(federation.getDateSoumission());
        response.setDateTraitement(federation.getDateTraitement());
        response.setDateApprobation(federation.getDateApprobation());
        response.setCommentaireAdmin(federation.getCommentaireAdmin());
        response.setMotifRejet(federation.getMotifRejet());

        if (federation.getTraitePar() != null) {
            response.setTraitePar(new DemandeAgrementResponse.UserInfo(
                    federation.getTraitePar().getId(),
                    federation.getTraitePar().getUsername(),
                    federation.getTraitePar().getNom(),
                    federation.getTraitePar().getPrenom()));
        }

        response.setCreatedAt(federation.getCreatedAt());
        response.setUpdatedAt(federation.getUpdatedAt());

        return response;
    }

    /**
     * Mapper une entité UnionDemandeAgrement vers un DTO Response
     */
    private DemandeAgrementResponse mapToResponse(UnionDemandeAgrement union) {
        DemandeAgrementResponse response = new DemandeAgrementResponse();
        response.setId(union.getId());
        response.setCode(union.getCode());
        response.setNom(union.getIntitule());
        response.setAbbreviation(union.getAbreviation());
        response.setEmailContact(union.getEmail());
        response.setAdresse(union.getAdresse());
        response.setTelephone(union.getTelephone());
        response.setDomaineActivite(union.getDomaineActivite());

        // Informations spécifiques aux unions
        if (union.getRegionId() != null) {
            Region region = regionRepository.findById(union.getRegionId()).orElse(null);
            if (region != null) {
                response.setRegionNom(region.getNom());
            }
        }
        if (union.getFederationId() != null) {
            Federation federation = federationRepository.findById(union.getFederationId()).orElse(null);
            if (federation != null) {
                response.setFederationNom(federation.getNom());
            }
        }
        response.setNumeroImmatriculation(union.getNumeroImmatriculation());
        response.setNumeroArrete(union.getNumeroArrete());
        response.setNumeroArticle(union.getNumeroArticle());
        response.setDateSignature(union.getDateSignature());
        response.setDescription(union.getDescription());

        // Documents
        List<DemandeAgrementResponse.DocumentInfo> documents = union.getDocuments().stream()
                .map(doc -> {
                    DemandeAgrementResponse.DocumentInfo docInfo = new DemandeAgrementResponse.DocumentInfo();
                    docInfo.setId(doc.getId());
                    docInfo.setTypeDocument(doc.getTypeDocument().name());
                    docInfo.setTypeDocumentDescription(doc.getTypeDocument().getDescription());
                    docInfo.setNomFichier(doc.getNomFichier());
                    docInfo.setCheminFichier(doc.getCheminFichier());
                    docInfo.setTypeMime(doc.getTypeMime());
                    docInfo.setTailleFichier(doc.getTailleFichier());
                    docInfo.setEstValide(doc.getEstValide());
                    docInfo.setCommentaireAdmin(doc.getCommentaireAdmin());
                    docInfo.setDateUpload(doc.getDateUpload());
                    docInfo.setDateValidation(doc.getDateValidation());

                    // Utiliser l'URL complète : baseUrl + "/" + chemin du fichier
                    String urlCompleteDocument = baseUrl + "/" + doc.getCheminFichier();
                    docInfo.setUrlTelechargement(urlCompleteDocument);

                    return docInfo;
                })
                .collect(Collectors.toList());
        response.setDocuments(documents);

        // Membres du Bureau
        List<MembreBureau> membresBureau = membreBureauRepository
                .findByDemandeAgrementIdOrderByCreatedAtAsc(union.getId());
        List<DemandeAgrementResponse.MembreBureauInfo> membresBureauInfos = new ArrayList<>();

        for (MembreBureau membre : membresBureau) {
            DemandeAgrementResponse.MembreBureauInfo membreInfo = new DemandeAgrementResponse.MembreBureauInfo();
            membreInfo.setId(membre.getId());
            membreInfo.setNom(membre.getNom());
            membreInfo.setPrenom(membre.getPrenom());
            membreInfo.setTelephone(membre.getTelephone());
            membreInfo.setFonction(membre.getFonction());
            membreInfo.setType(membre.getType().name());
            membreInfo.setAppartientConseilAdministration(membre.getAppartientConseilAdministration());
            // Utiliser l'URL complète : baseUrl + "/" + chemin du cassier judiciaire
            String urlCompleteCassier = baseUrl + "/" + membre.getCassierJudiaireUrl();
            membreInfo.setUrlCassierJudiciaire(urlCompleteCassier);

            membresBureauInfos.add(membreInfo);
        }

        response.setMembresBureau(membresBureauInfos);

        // Statut et traitement
        response.setStatut(union.getDemandeStatut());
        response.setDateSoumission(union.getDateSoumission());
        response.setDateTraitement(union.getDateTraitement());
        response.setDateApprobation(union.getDateApprobation());
        response.setCommentaireAdmin(union.getCommentaireAdmin());
        response.setMotifRejet(union.getMotifRejet());

        if (union.getTraitePar() != null) {
            response.setTraitePar(new DemandeAgrementResponse.UserInfo(
                    union.getTraitePar().getId(),
                    union.getTraitePar().getUsername(),
                    union.getTraitePar().getNom(),
                    union.getTraitePar().getPrenom()));
        }

        response.setCreatedAt(union.getCreatedAt());
        response.setUpdatedAt(union.getUpdatedAt());

        return response;
    }

    /**
     * Récupère le chemin d'un document pour l'affichage/téléchargement
     */
    public String getDocumentPath(UUID demandeId, UUID documentId) {
        DocumentAgrement document = documentAgrementRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document non trouvé"));

        // Vérifier que le document appartient bien à la demande
        if (!document.getDemandeAgrement().getId().equals(demandeId)) {
            throw new IllegalArgumentException("Ce document n'appartient pas à cette demande");
        }

        return document.getCheminFichier();
    }

    /**
     * Récupère le chemin d'un document par son ID uniquement (pour les admins)
     * Les admins peuvent accéder à n'importe quel document sans connaître le
     * demandeId
     */
    public String getDocumentPathById(UUID documentId) {
        DocumentAgrement document = documentAgrementRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document non trouvé"));

        return document.getCheminFichier();
    }

    /**
     * Récupère un document par son ID (pour obtenir le nom du fichier)
     */
    public DocumentAgrement getDocumentById(UUID documentId) {
        return documentAgrementRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document non trouvé"));
    }

    /**
     * Génère un username à partir du nom de l'organisation
     * Exemple: "Fédération Côte d'Ivoire" -> "federation-cote-divoire"
     * Stratégie: slugify en minuscules, remplacer accents, espaces par tirets
     * 
     * À UTILISER : Quand on crée un user pour une organisation
     */
    public String genererUsername(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            return "user-" + UUID.randomUUID().toString().substring(0, 8);
        }

        // Normaliser les accents
        String normalized = Normalizer.normalize(nom, Normalizer.Form.NFD);
        Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
        normalized = pattern.matcher(normalized).replaceAll("");

        // Convertir en minuscules et remplacer caractères spéciaux par tirets
        String slug = normalized.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");

        if (slug.isEmpty()) {
            slug = "user-" + UUID.randomUUID().toString().substring(0, 8);
        }

        return slug;
    }

    /**
     * Crée une nouvelle Mutuelle pour une demande d'agrément
     */
    private Mutuelle creerMutuellePourDemande(DemandeAgrementCreateRequest request) {
        Mutuelle mutuelle = new Mutuelle();

        // Code laissé vide (null) pour la Mutuelle
        mutuelle.setCode(null);

        mutuelle.setNom(request.getNom());
        mutuelle.setAbbreviation(request.getAbbreviation());
        mutuelle.setMail(request.getEmailContact());
        mutuelle.setAdresse(request.getAdresse());
        mutuelle.setTelephone(request.getTelephone());
        mutuelle.setType(request.getType());
        mutuelle.setMontantCotisation(request.getMontantCotisation());
        mutuelle.setDureeObservationMois(request.getDureeObservationMois());
        mutuelle.setAlerteNombreContact(request.getAlerteNombreContact());
        mutuelle.setAlerteNombreMandatParPersonne(request.getAlerteNombreMandatParPersonne());
        mutuelle.setAlerteDureePenaliteJours(request.getAlerteDureePenaliteJours());
        mutuelle.setStatut(StatutMutuelle.ACTIVE);
        mutuelle.setEstAgreee(false); // ✅ Jamais agréée initialement

        // Lier les entités de localisation
        if (request.getRegionId() != null) {
            Region region = entityManager.getReference(Region.class, request.getRegionId());
            mutuelle.setRegion(region);
        }
        if (request.getProvinceId() != null) {
            Province province = entityManager.getReference(Province.class, request.getProvinceId());
            mutuelle.setProvince(province);
        }
        if (request.getCommuneId() != null) {
            Commune commune = entityManager.getReference(Commune.class, request.getCommuneId());
            mutuelle.setCommune(commune);
        }
        if (request.getUnionId() != null) {
            Union union = entityManager.getReference(Union.class, request.getUnionId());
            mutuelle.setUnion(union);
        }
        if (request.getStructureAccompagnementId() != null) {
            StructureAccompagnement structure = entityManager.getReference(
                    StructureAccompagnement.class, request.getStructureAccompagnementId());
            mutuelle.setStructureAccompagnement(structure);
        }

        return mutuelleRepository.save(mutuelle);
    }

    /**
     * Crée une Mutuelle DANS UNE TRANSACTION SÉPARÉE
     * Cela garantit que si la création échoue, la demande reste sauvegardée
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void creerMutuelleTransactionSeparee(DemandeAgrementCreateRequest request) {
        try {
            Mutuelle mutuelle = creerMutuellePourDemande(request);
            System.out.println("✅ Mutuelle créée : " + mutuelle.getNom());

            // Créer le User immédiatement après la Mutuelle (ÉTAPE 1)
            creerUserPourMutuelleSeparee(request, mutuelle);
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la création de la Mutuelle : " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Crée un User lié à la Mutuelle immédiatement après sa création (ÉTAPE 1)
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    private void creerUserPourMutuelleSeparee(DemandeAgrementCreateRequest request, Mutuelle mutuelle) {
        try {
            // Générer un username depuis le nom de la Mutuelle
            String username = genererUsername(mutuelle.getNom());

            // Générer un mot de passe temporaire
            String motDePasse = genererMotDePasseTemporaire();

            // Récupérer le rôle GESTIONNAIRE_MUTUELLE
            Role roleMutuuelleAdmin = roleRepository.findByNom("GESTIONNAIRE_MUTUELLE")
                    .orElseThrow(() -> new RuntimeException("Rôle GESTIONNAIRE_MUTUELLE non trouvé"));

            // Créer le User
            User user = new User();
            user.setId(UUID.randomUUID());
            user.setUsername(username);
            user.setEmail(request.getEmailContact());
            user.setPasswordHash(passwordEncoder.encode(motDePasse));
            user.setNom(mutuelle.getNom());
            user.setPrenom("Admin");
            user.setRole(roleMutuuelleAdmin);
            user.setStatut(StatutUser.ACTIF);
            user.setEmailVerifie(false);

            // Lier le User à la Mutuelle
            user.setMutuelle(mutuelle);

            // Sauvegarder le User
            User userCreated = userRepository.save(user);
            System.out.println("✅ User créé et lié à Mutuelle : " + username);

            // Envoyer l'email de bienvenue avec les identifiants
            emailService.envoyerEmailBienvenue(
                    request.getEmailContact(),
                    mutuelle.getNom(),
                    "Admin",
                    username,
                    motDePasse,
                    "GESTIONNAIRE_MUTUELLE");

            System.out.println("✅ Email de bienvenue envoyé : " + request.getEmailContact());
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la création du User : " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Génère un mot de passe temporaire aléatoire
     */
    private String genererMotDePasseTemporaire() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%";
        StringBuilder password = new StringBuilder();
        for (int i = 0; i < 12; i++) {
            password.append(chars.charAt((int) (Math.random() * chars.length())));
        }
        return password.toString();
    }

    /**
     * Génère un code unique pour la Mutuelle
     * Format: MUT-YYYYMMDD-XXX
     */
    private String genererCodeMutuelle() {
        String datePrefix = java.time.LocalDate.now().format(
                java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));

        int compteur = 1;
        String code;

        do {
            code = String.format("MUT-%s-%03d", datePrefix, compteur);
            compteur++;
        } while (mutuelleRepository.existsByCode(code));

        return code;
    }

    /**
     * Crée une Fédération pour une demande d'agrément
     * Code laissé vide
     */
    private Federation creerFederationPourDemande(DemandeAgrementCreateRequest request) {
        Federation federation = new Federation();

        // Code laissé vide (null) pour la Fédération
        federation.setCode(null);

        federation.setNom(request.getNom());
        federation.setSigle(request.getAbbreviation());
        federation.setEmail(request.getEmailContact());
        federation.setAdresse(request.getAdresse());
        federation.setTelephone(request.getTelephone());
        federation.setDateCreation(request.getDateSignature());

        return federationRepository.save(federation);
    }

    /**
     * Crée une Union pour une demande d'agrément
     * Code laissé vide
     */
    private Union creerUnionPourDemande(DemandeAgrementCreateRequest request) {
        Union union = new Union();

        // Code laissé vide (null) pour l'Union
        union.setCode(null);

        union.setIntitule(request.getNom());
        union.setAbreviation(request.getAbbreviation());
        union.setEmail(request.getEmailContact());
        union.setAdresse(request.getAdresse());
        union.setTelephone(request.getTelephone());
        union.setRegionId(request.getRegionId());
        union.setStatut(true); // Actif par défaut

        return unionRepository.save(union);
    }

    /**
     * Crée un User pour une demande d'agrément (ÉTAPE 1)
     */
    /**
     * Détermine le rôle à assigner selon le type de demande
     */
    private String determinerRolePourDemandeAgrement(DemandeAgrement demande) {
        if (demande.getUnion() != null) {
            return "UTILISATEUR_UNION";
        } else if (demande.getFederation() != null) {
            return "UTILISATEUR_FEDERATION";
        } else {
            return "GESTIONNAIRE_MUTUELLE";
        }
    }
}
