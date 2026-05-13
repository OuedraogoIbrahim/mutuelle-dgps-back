package com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Service;

import com.example.gestionmutuelles.Entity.DocumentAgrement;
import com.example.gestionmutuelles.Entity.Federation;
import com.example.gestionmutuelles.Entity.FederationDemandeAgrement;
import com.example.gestionmutuelles.Entity.Role;
import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Enum.StatutDemandeAgrement;
import com.example.gestionmutuelles.Enum.StatutUser;
import com.example.gestionmutuelles.Enum.TypeDocumentAgrement;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.DocumentAgrementResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.FederationDemandeAgrementCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.FederationDemandeAgrementResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Repository.DocumentAgrementRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Repository.FederationDemandeAgrementRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.Repository.FederationRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.RoleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.UserRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service.EmailService;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class FederationDemandeAgrementService {

    private final FederationDemandeAgrementRepository federationDemandeAgrementRepository;
    private final DocumentAgrementRepository documentAgrementRepository;
    private final EmailService emailService;
    private final UserService userService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final FederationRepository federationRepository;

    @Value("${app.upload.dir:uploads/agrement}")
    private String uploadDir;

    public FederationDemandeAgrementService(
            FederationDemandeAgrementRepository federationDemandeAgrementRepository,
            DocumentAgrementRepository documentAgrementRepository,
            EmailService emailService,
            UserService userService,
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            FederationRepository federationRepository) {
        this.federationDemandeAgrementRepository = federationDemandeAgrementRepository;
        this.documentAgrementRepository = documentAgrementRepository;
        this.emailService = emailService;
        this.userService = userService;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.federationRepository = federationRepository;
    }

    /**
     * Génère un code unique pour la demande d'agrément (Federation)
     * Format: FED-YYYYMMDD-XXX (ex: FED-20260128-001)
     */
    private String genererCodeUnique() {
        String datePrefix = LocalDate.now().format(
                java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));

        int compteur = 1;
        String code;

        do {
            code = String.format("FED-%s-%03d", datePrefix, compteur);
            compteur++;
        } while (federationDemandeAgrementRepository.existsByCode(code));

        return code;
    }

    /**
     * Crée une nouvelle demande d'agrément pour une fédération
     */
    @Transactional
    public FederationDemandeAgrementResponse creerDemande(FederationDemandeAgrementCreateRequest request) {
        // Générer un code unique automatiquement
        String codeGenere = genererCodeUnique();

        // Créer la demande
        FederationDemandeAgrement demande = new FederationDemandeAgrement();
        demande.setCode(codeGenere);
        demande.setNom(request.getNom());
        demande.setSigle(request.getSigle());
        demande.setEmail(request.getEmail());
        demande.setAdresse(request.getAdresse());
        demande.setSiege(request.getSiege());
        demande.setTelephone(request.getTelephone());
        demande.setNomPresident(request.getNomPresident());
        demande.setPrenomPresident(request.getPrenomPresident());
        demande.setTelephonePresident(request.getTelephonePresident());
        demande.setNumeroArrete(request.getNumeroArrete());
        demande.setNumeroArticle(request.getNumeroArticle());
        demande.setDateSignature(request.getDateSignature());
        demande.setDateSoumission(Instant.now());
        demande.setDescription(request.getDescription());
        demande.setStatut(StatutDemandeAgrement.EN_ATTENTE);
        demande = federationDemandeAgrementRepository.save(demande);

        // ÉTAPE 1 : Créer la Fédération dans une transaction séparée
        creerFederationTransactionSeparee(request);

        // Envoyer email de confirmation de soumission
        emailService.envoyerEmailConfirmationDemande(
                request.getEmail(),
                request.getNom(),
                demande.getCode());

        return mapToResponse(demande);
    }

    /**
     * Upload un document pour une demande d'agrément
     */
    @Transactional
    public void uploadDocument(UUID demandeId, TypeDocumentAgrement typeDocument, MultipartFile file)
            throws IOException {
        FederationDemandeAgrement demande = federationDemandeAgrementRepository.findById(demandeId)
                .orElseThrow(() -> new IllegalArgumentException("Demande d'agrément non trouvée"));

        // Créer le répertoire s'il n'existe pas
        Path uploadPath = Paths.get(uploadDir);
        Files.createDirectories(uploadPath);

        // Générer un nom de fichier unique
        String nomFichier = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(nomFichier);

        // Copier le fichier
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Créer l'enregistrement DocumentAgrement
        DocumentAgrement document = new DocumentAgrement();
        document.setFederationDemandeAgrement(demande);
        document.setTypeDocument(typeDocument);
        document.setNomFichier(file.getOriginalFilename());
        document.setCheminFichier(filePath.toString());
        document.setTypeMime(file.getContentType());
        document.setTailleFichier(file.getSize());
        document.setEstValide(false);

        documentAgrementRepository.save(document);
    }

    /**
     * Récupère une demande par son ID
     */
    public FederationDemandeAgrementResponse getDemandeById(UUID demandeId) {
        FederationDemandeAgrement demande = federationDemandeAgrementRepository.findById(demandeId)
                .orElseThrow(() -> new IllegalArgumentException("Demande d'agrément non trouvée"));
        return mapToResponse(demande);
    }

    /**
     * Récupère une demande par son code
     */
    public FederationDemandeAgrementResponse getDemandeByCode(String code) {
        FederationDemandeAgrement demande = federationDemandeAgrementRepository.findByCode(code)
                .orElseThrow(
                        () -> new IllegalArgumentException("Demande d'agrément non trouvée avec le code: " + code));
        return mapToResponse(demande);
    }

    /**
     * Récupère la dernière demande d'agrément pour une fédération donnée
     */
    public FederationDemandeAgrementResponse getDemandeByFederation(UUID federationId) {
        FederationDemandeAgrement demande = federationDemandeAgrementRepository
                .findMostRecentByFederationId(federationId)
                .orElseThrow(
                        () -> new IllegalArgumentException("Aucune demande d'agrément trouvée pour cette fédération"));
        return mapToResponse(demande);
    }

    /**
     * Crée une Fédération DANS UNE TRANSACTION SÉPARÉE
     * Cela garantit que si la création échoue, la demande reste sauvegardée
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void creerFederationTransactionSeparee(FederationDemandeAgrementCreateRequest request) {
        try {
            Federation federation = creerFederationPourDemande(request);
            System.out.println("✅ Fédération créée : " + federation.getSigle());

            // Créer le User immédiatement après la Fédération (ÉTAPE 1)
            creerUserPourFederationSeparee(request, federation);
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la création de la Fédération : " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Crée un User lié à la Fédération immédiatement après sa création (ÉTAPE 1)
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    private void creerUserPourFederationSeparee(FederationDemandeAgrementCreateRequest request, Federation federation) {
        try {
            System.out.println("🔄 Création User pour Fédération : " + federation.getNom());

            // Générer un username depuis le nom de la Fédération
            String username = genererUsername(federation.getNom());
            System.out.println("📝 Username généré : " + username);

            // Générer un mot de passe temporaire
            String motDePasse = genererMotDePasseTemporaire();
            System.out.println("🔐 Mot de passe généré");

            // Récupérer le rôle UTILISATEUR_FEDERATION
            Role roleFederationAdmin = roleRepository.findByNom("UTILISATEUR_FEDERATION")
                    .orElseThrow(() -> new RuntimeException("Rôle UTILISATEUR_FEDERATION non trouvé"));
            System.out.println("✅ Rôle trouvé : UTILISATEUR_FEDERATION");

            // Créer le User
            User user = new User();
            user.setId(UUID.randomUUID());
            user.setUsername(username);
            user.setEmail(request.getEmail());
            user.setPasswordHash(passwordEncoder.encode(motDePasse));
            user.setNom(federation.getNom());
            user.setPrenom("Admin");
            user.setRole(roleFederationAdmin);
            user.setStatut(StatutUser.ACTIF);
            user.setEmailVerifie(false);

            // Lier le User à la Fédération
            user.setFederation(federation);

            // Sauvegarder le User
            User userCreated = userRepository.save(user);
            System.out.println("✅ User créé et lié à Fédération : " + username);

            // Envoyer l'email de bienvenue avec les identifiants
            System.out.println(
                    "📧 ENVOI EMAIL - Destinataire: " + request.getEmail() + " - Rôle: UTILISATEUR_FEDERATION");
            emailService.envoyerEmailBienvenue(
                    request.getEmail(),
                    federation.getNom(),
                    "Admin",
                    username,
                    motDePasse,
                    "UTILISATEUR_FEDERATION");

            System.out.println("✅ Email de bienvenue envoyé : " + request.getEmail());
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la création du User : " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Génère un username normalisé depuis un nom
     */
    public String genererUsername(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            return "user-" + UUID.randomUUID().toString().substring(0, 8);
        }

        // Normaliser les accents
        String normalized = java.text.Normalizer.normalize(nom, java.text.Normalizer.Form.NFD);
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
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
     * Convertit une entité en DTO Response
     */
    private FederationDemandeAgrementResponse mapToResponse(FederationDemandeAgrement demande) {
        FederationDemandeAgrementResponse response = new FederationDemandeAgrementResponse();
        response.setId(demande.getId());
        response.setCode(demande.getCode());
        response.setNom(demande.getNom());
        response.setSigle(demande.getSigle());
        response.setEmail(demande.getEmail());
        response.setAdresse(demande.getAdresse());
        response.setSiege(demande.getSiege());
        response.setTelephone(demande.getTelephone());
        response.setNomPresident(demande.getNomPresident());
        response.setPrenomPresident(demande.getPrenomPresident());
        response.setTelephonePresident(demande.getTelephonePresident());
        response.setNumeroImmatriculation(demande.getNumeroImmatriculation());
        response.setNumeroArrete(demande.getNumeroArrete());
        response.setDescription(demande.getDescription());
        response.setDomaineActivite(demande.getDomaineActivite());
        response.setStatut(demande.getStatut());
        response.setDateSoumission(demande.getDateSoumission());
        response.setDateTraitement(demande.getDateTraitement());
        response.setDateApprobation(demande.getDateApprobation());
        response.setCommentaireAdmin(demande.getCommentaireAdmin());
        response.setMotifRejet(demande.getMotifRejet());
        response.setCreatedAt(demande.getCreatedAt());
        response.setUpdatedAt(demande.getUpdatedAt());

        // Mapper les documents
        List<DocumentAgrementResponse> docs = demande.getDocuments().stream()
                .map(this::mapDocumentToResponse)
                .collect(Collectors.toList());
        response.setDocuments(docs);

        return response;
    }

    /**
     * Convertit un DocumentAgrement en DTO Response
     */
    private DocumentAgrementResponse mapDocumentToResponse(DocumentAgrement document) {
        DocumentAgrementResponse response = new DocumentAgrementResponse();
        response.setId(document.getId());
        response.setTypeDocument(document.getTypeDocument());
        response.setNomFichier(document.getNomFichier());
        response.setTypeMime(document.getTypeMime());
        response.setTailleFichier(document.getTailleFichier());
        response.setEstValide(document.getEstValide());
        response.setCommentaireAdmin(document.getCommentaireAdmin());
        response.setDateUpload(document.getDateUpload());
        response.setDateValidation(document.getDateValidation());
        return response;
    }

    /**
     * Crée une nouvelle Federation à ÉTAPE 1 (lors de la soumission de demande)
     * Federation avec code aléatoire généré
     */
    private Federation creerFederationPourDemande(FederationDemandeAgrementCreateRequest request) {
        Federation federation = new Federation();
        federation.setCode(genererCodeAleatoire("FED")); // Code aléatoire
        federation.setSigle(request.getSigle());
        federation.setNom(request.getNom());
        federation.setEmail(request.getEmail());
        federation.setAdresse(request.getAdresse());
        federation.setTelephone(request.getTelephone());
        federation.setDateCreation(request.getDateSignature());

        return federationRepository.save(federation);
    }

    /**
     * Génère un code aléatoire avec le préfixe donné
     * Format: {PREFIX}-{UUID_4_caracteres}
     */
    private String genererCodeAleatoire(String prefix) {
        String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 8).toUpperCase();
        return prefix + "-" + uuid;
    }
}
