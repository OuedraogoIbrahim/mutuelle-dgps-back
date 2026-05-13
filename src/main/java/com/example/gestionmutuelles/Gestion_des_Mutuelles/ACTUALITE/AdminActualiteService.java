package com.example.gestionmutuelles.Gestion_des_Mutuelles.ACTUALITE;

import com.example.gestionmutuelles.Entity.Actualite;
import com.example.gestionmutuelles.Entity.Federation;
import com.example.gestionmutuelles.Entity.Union;
import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Enum.StatutActualite;
import com.example.gestionmutuelles.Enum.TypeSoumettant;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.Repository.FederationRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.Repository.UnionRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service.EmailService;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.UserRepository;
import com.example.gestionmutuelles.Mutuelle.Actualite.service.ActualiteFileStorageService;
import com.example.gestionmutuelles.Mutuelle.Actualite.repository.ActualiteRepository;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service pour la gestion des actualités côté admin
 */
@Service
public class AdminActualiteService {

    private final ActualiteRepository actualiteRepository;
    private final ActualiteFileStorageService fileStorageService;
    private final FederationRepository federationRepository;
    private final UnionRepository unionRepository;
    private final EmailService emailService;
    private final UserRepository userRepository;

    @Value("${app.base-url}")
    private String baseUrl;

    public AdminActualiteService(
            ActualiteRepository actualiteRepository,
            ActualiteFileStorageService fileStorageService,
            FederationRepository federationRepository,
            UnionRepository unionRepository,
            EmailService emailService,
            UserRepository userRepository) {
        this.actualiteRepository = actualiteRepository;
        this.fileStorageService = fileStorageService;
        this.federationRepository = federationRepository;
        this.unionRepository = unionRepository;
        this.emailService = emailService;
        this.userRepository = userRepository;
    }

    /**
     * Récupère les actualités avec filtres combinables (sauf BROUILLON par défaut)
     * Paramètres: typeSoumettant, statut, mutuelleId - tous optionnels
     */
    public Page<ActualiteAdminDTO> getActualites(
            TypeSoumettant typeSoumettant,
            StatutActualite statut,
            UUID mutuelleId,
            Pageable pageable) {

        // Par défaut, exclure BROUILLON
        StatutActualite excludeStatut = StatutActualite.BROUILLON;

        // Si statut est spécifié, l'utiliser au lieu d'exclure BROUILLON
        if (statut != null) {
            // Filtrer par statut spécifique
            if (typeSoumettant != null && mutuelleId != null) {
                // Combinaison: typeSoumettant + statut + mutuelleId (pas encore implémenté au
                // repository)
                return actualiteRepository.findByTypeSoumettantAndStatut(typeSoumettant, statut, pageable)
                        .map(this::mapToAdminDTO);
            } else if (typeSoumettant != null) {
                // Combinaison: typeSoumettant + statut
                return actualiteRepository.findByTypeSoumettantAndStatut(typeSoumettant, statut, pageable)
                        .map(this::mapToAdminDTO);
            } else if (mutuelleId != null) {
                // Combinaison: mutuelleId + statut
                return actualiteRepository.findByMutuelleIdAndStatut(mutuelleId, statut, pageable)
                        .map(this::mapToAdminDTO);
            } else {
                // Filtre par statut seulement
                return actualiteRepository.findByStatut(statut, pageable)
                        .map(this::mapToAdminDTO);
            }
        } else {
            // Statut non spécifié -> exclure BROUILLON par défaut
            if (typeSoumettant != null && mutuelleId != null) {
                // Combinaison: typeSoumettant + mutuelleId (sauf BROUILLON)
                // Filtre par mutuelleId et exclut BROUILLON
                return actualiteRepository.findByMutuelleIdAndStatutNot(mutuelleId, excludeStatut, pageable)
                        .map(this::mapToAdminDTO);
            } else if (typeSoumettant != null) {
                // Filtre par typeSoumettant (sauf BROUILLON)
                return actualiteRepository.findByTypeSoumettantAndStatutNot(typeSoumettant, excludeStatut, pageable)
                        .map(this::mapToAdminDTO);
            } else if (mutuelleId != null) {
                // Filtre par mutuelleId (sauf BROUILLON)
                return actualiteRepository.findByMutuelleIdAndStatutNot(mutuelleId, excludeStatut, pageable)
                        .map(this::mapToAdminDTO);
            } else {
                // Pas de filtre spécifique -> récupérer tous (sauf BROUILLON)
                return actualiteRepository.findByStatutNot(excludeStatut, pageable)
                        .map(this::mapToAdminDTO);
            }
        }
    }

    /**
     * Récupère toutes les actualités (toutes mutuelles confondues, sauf BROUILLON)
     */
    public Page<ActualiteAdminDTO> getAllActualites(Pageable pageable) {
        return actualiteRepository.findByStatutNot(StatutActualite.BROUILLON, pageable)
                .map(this::mapToAdminDTO);
    }

    /**
     * Récupère les actualités par statut
     */
    public Page<ActualiteAdminDTO> getActualitesByStatut(StatutActualite statut, Pageable pageable) {
        return actualiteRepository.findByStatut(statut, pageable)
                .map(this::mapToAdminDTO);
    }

    /**
     * Récupère les actualités d'une mutuelle spécifique (sauf BROUILLON)
     */
    public Page<ActualiteAdminDTO> getActualitesByMutuelle(UUID mutuelleId, Pageable pageable) {
        return actualiteRepository.findByMutuelleIdAndStatutNot(mutuelleId, StatutActualite.BROUILLON, pageable)
                .map(this::mapToAdminDTO);
    }

    /**
     * Récupère uniquement les actualités créées par l'admin (mutuelle_id = null)
     */
    public Page<ActualiteAdminDTO> getActualitesAdminOnly(Pageable pageable) {
        return actualiteRepository.findByMutuelleIsNull(pageable)
                .map(this::mapToAdminDTO);
    }

    /**
     * Récupère les actualités par type de soumettant (FEDERATION, UNION,
     * STRUCTURE_APPUI, etc.)
     */
    public Page<ActualiteAdminDTO> getActualitesByTypeSoumettant(TypeSoumettant typeSoumettant, Pageable pageable) {
        return actualiteRepository.findByTypeSoumettant(typeSoumettant, pageable)
                .map(this::mapToAdminDTO);
    }

    /**
     * Récupère une actualité par ID
     */
    public ActualiteAdminDTO getActualite(UUID actualiteId) {
        Actualite actualite = actualiteRepository.findById(actualiteId)
                .orElseThrow(() -> new ResourceNotFoundException("Actualité non trouvée"));
        return mapToAdminDTO(actualite);
    }

    /**
     * Valide une actualité (passe de SOUMIS à PUBLIE)
     */
    @Transactional
    public ActualiteAdminDTO validerActualite(UUID actualiteId, java.time.LocalDate dateValidite) {
        System.out.println("✅ [VALIDER] Début de la validation pour ID: " + actualiteId);

        Actualite actualite = actualiteRepository.findById(actualiteId)
                .orElseThrow(() -> new ResourceNotFoundException("Actualité non trouvée"));

        System.out.println("✅ [VALIDER] Article trouvé: " + actualite.getTitre());
        System.out.println("✅ [VALIDER] TypeSoumettant: " + actualite.getTypeSoumettant());
        System.out.println("✅ [VALIDER] SoumettantId: " + actualite.getSoumettantId());

        if (actualite.getStatut() != StatutActualite.SOUMIS) {
            throw new IllegalStateException("Seules les actualités soumises peuvent être validées");
        }

        actualite.setStatut(StatutActualite.PUBLIE);
        actualite.setMotifRejet(null); // Réinitialiser le motif si existant
        actualite.setDateValidite(dateValidite); // Définir la date de validité

        Actualite updated = actualiteRepository.save(actualite);
        System.out.println("✅ [VALIDER] Article sauvegardé avec statut PUBLIE");

        // Envoyer un email de confirmation
        System.out.println("✅ [VALIDER] Appel de envoyerEmailValidation()");
        envoyerEmailValidation(updated);

        return mapToAdminDTO(updated);
    }

    /**
     * Rejette une actualité (passe de SOUMIS à REJETE avec motif)
     */
    @Transactional
    public ActualiteAdminDTO rejeterActualite(UUID actualiteId, String motifRejet) {
        Actualite actualite = actualiteRepository.findById(actualiteId)
                .orElseThrow(() -> new ResourceNotFoundException("Actualité non trouvée"));

        if (actualite.getStatut() != StatutActualite.SOUMIS) {
            throw new IllegalStateException("Seules les actualités soumises peuvent être rejetées");
        }

        actualite.setStatut(StatutActualite.REJETE);
        actualite.setMotifRejet(motifRejet);

        Actualite updated = actualiteRepository.save(actualite);

        // Envoyer un email de rejet
        envoyerEmailRejet(updated);

        return mapToAdminDTO(updated);
    }

    /**
     * Archive une actualité (passe de PUBLIE à ARCHIVE)
     */
    @Transactional
    public ActualiteAdminDTO archiverActualite(UUID actualiteId) {
        Actualite actualite = actualiteRepository.findById(actualiteId)
                .orElseThrow(() -> new ResourceNotFoundException("Actualité non trouvée"));

        if (actualite.getStatut() != StatutActualite.PUBLIE) {
            throw new IllegalStateException("Seules les actualités publiées peuvent être archivées");
        }

        actualite.setStatut(StatutActualite.ARCHIVE);

        Actualite updated = actualiteRepository.save(actualite);
        return mapToAdminDTO(updated);
    }

    /**
     * Modifie la date de validité d'une actualité publiée
     */
    @Transactional
    public ActualiteAdminDTO updateDateValidite(UUID actualiteId, java.time.LocalDate dateValidite) {
        Actualite actualite = actualiteRepository.findById(actualiteId)
                .orElseThrow(() -> new ResourceNotFoundException("Actualité non trouvée"));

        if (actualite.getStatut() != StatutActualite.PUBLIE) {
            throw new IllegalStateException(
                    "Seules les actualités publiées peuvent avoir leur date de validité modifiée");
        }

        if (dateValidite.isBefore(java.time.LocalDate.now())) {
            throw new IllegalArgumentException(
                    "La date de validité doit être supérieure ou égale à la date d'aujourd'hui");
        }

        actualite.setDateValidite(dateValidite);

        Actualite updated = actualiteRepository.save(actualite);
        return mapToAdminDTO(updated);
    }

    /**
     * Supprime une actualité (avec son image)
     */
    @Transactional
    public void supprimerActualite(UUID actualiteId) {
        Actualite actualite = actualiteRepository.findById(actualiteId)
                .orElseThrow(() -> new ResourceNotFoundException("Actualité non trouvée"));

        // Vérifier que le statut n'est pas SOUMIS
        if (actualite.getStatut() == StatutActualite.SOUMIS) {
            throw new IllegalArgumentException(
                    "Les actualités soumises ne peuvent pas être supprimées. Veuillez rejeter l'actualité ou attendre sa validation.");
        }

        // Supprimer l'image si elle existe
        if (actualite.getImage() != null && !actualite.getImage().isEmpty()) {
            try {
                fileStorageService.deleteFile(actualite.getImage());
            } catch (Exception e) {
                // Log l'erreur mais continue la suppression
                System.err.println("Erreur lors de la suppression de l'image: " + e.getMessage());
            }
        }

        actualiteRepository.delete(actualite);
    }

    /**
     * Crée une actualité par l'admin (statut BROUILLON initialement)
     * L'actualité n'est liée à aucune mutuelle (mutuelle_id = null)
     */
    @Transactional
    public ActualiteAdminDTO creerActualiteAdmin(AdminActualiteCreateDTO createDTO,
            org.springframework.web.multipart.MultipartFile image) {
        Actualite actualite = new Actualite();
        actualite.setTitre(createDTO.getTitre());
        actualite.setDescription(createDTO.getDescription());
        actualite.setStatut(StatutActualite.SOUMIS); // Statut SOUMIS pour l'admin
        actualite.setMutuelle(null); // Pas de mutuelle (actualité admin)
        actualite.setTypeSoumettant(TypeSoumettant.ADMIN); // Source = ADMIN

        // Capturer l'utilisateur courant qui a créé l'actualité
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User currentUser = (User) authentication.getPrincipal();
            actualite.setCreatedByUserId(currentUser.getId());
        }

        // Gérer l'upload de l'image si présente
        if (image != null && !image.isEmpty()) {
            String fileName = fileStorageService.storeFile(image);
            actualite.setImage(fileName);
        }

        Actualite saved = actualiteRepository.save(actualite);
        return mapToAdminDTO(saved);
    }

    /**
     * Modifie une actualité admin (sans changer l'image)
     */
    @Transactional
    public ActualiteAdminDTO modifierActualiteAdmin(UUID actualiteId, AdminActualiteUpdateDTO updateDTO) {
        Actualite actualite = actualiteRepository.findById(actualiteId)
                .orElseThrow(() -> new ResourceNotFoundException("Actualité non trouvée"));

        // Vérifier que c'est bien une actualité admin (pas de mutuelle)
        if (actualite.getMutuelle() != null) {
            throw new IllegalStateException(
                    "Cette actualité appartient à une mutuelle et ne peut pas être modifiée par l'admin");
        }

        actualite.setTitre(updateDTO.getTitre());
        actualite.setDescription(updateDTO.getDescription());

        Actualite updated = actualiteRepository.save(actualite);
        return mapToAdminDTO(updated);
    }

    /**
     * Modifie l'image d'une actualité admin
     */
    @Transactional
    public ActualiteAdminDTO modifierImageActualiteAdmin(UUID actualiteId,
            org.springframework.web.multipart.MultipartFile image) {
        Actualite actualite = actualiteRepository.findById(actualiteId)
                .orElseThrow(() -> new ResourceNotFoundException("Actualité non trouvée"));

        // Vérifier que c'est bien une actualité admin (pas de mutuelle)
        if (actualite.getMutuelle() != null) {
            throw new IllegalStateException(
                    "Cette actualité appartient à une mutuelle et ne peut pas être modifiée par l'admin");
        }

        // Supprimer l'ancienne image si elle existe
        if (actualite.getImage() != null && !actualite.getImage().isEmpty()) {
            try {
                fileStorageService.deleteFile(actualite.getImage());
            } catch (Exception e) {
                System.err.println("Erreur lors de la suppression de l'ancienne image: " + e.getMessage());
            }
        }

        // Uploader la nouvelle image
        String fileName = fileStorageService.storeFile(image);
        actualite.setImage(fileName);

        Actualite updated = actualiteRepository.save(actualite);
        return mapToAdminDTO(updated);
    }

    /**
     * Envoie un email de validation d'actualité à tous les utilisateurs liés au
     * soumettant
     */
    private void envoyerEmailValidation(Actualite actualite) {
        try {
            System.out.println("📧 [EMAIL VALIDATION] Début de l'envoi");

            if (actualite.getTypeSoumettant() == null || actualite.getSoumettantId() == null) {
                System.out.println("❌ [EMAIL VALIDATION] TypeSoumettant ou SoumettantId null");
                return; // Pas de soumettant, ne pas envoyer d'email
            }

            System.out.println("📧 [EMAIL VALIDATION] TypeSoumettant: " + actualite.getTypeSoumettant()
                    + ", SoumettantId: " + actualite.getSoumettantId());

            List<User> users = new java.util.ArrayList<>();

            // Récupérer les utilisateurs selon le type de soumettant
            switch (actualite.getTypeSoumettant()) {
                case MUTUELLE:
                    System.out.println("📧 [EMAIL VALIDATION] Recherche utilisateurs MUTUELLE");
                    users = userRepository.findByMutuelleId(actualite.getSoumettantId());
                    break;
                case FEDERATION:
                    System.out.println("📧 [EMAIL VALIDATION] Recherche utilisateurs FEDERATION");
                    users = userRepository.findByFederationId(actualite.getSoumettantId());
                    break;
                case UNION:
                    System.out.println("📧 [EMAIL VALIDATION] Recherche utilisateurs UNION");
                    users = userRepository.findByUnionId(actualite.getSoumettantId());
                    break;
                case STRUCTURE_APPUI:
                    System.out.println("📧 [EMAIL VALIDATION] Recherche utilisateurs STRUCTURE_APPUI");
                    users = userRepository.findByStructureAppuiId(actualite.getSoumettantId());
                    break;
                default:
                    System.out.println("❌ [EMAIL VALIDATION] Type non supporté: " + actualite.getTypeSoumettant());
                    return; // Type non supporté
            }

            System.out.println("📧 [EMAIL VALIDATION] Nombre d'utilisateurs trouvés: " + users.size());

            // Envoyer l'email à chaque utilisateur
            for (User user : users) {
                if (user != null && user.getEmail() != null) {
                    System.out.println("📧 [EMAIL VALIDATION] Envoi à: " + user.getEmail());
                    String sujet = "✅ Votre actualité a été acceptée et publiée";
                    String contenu = String.format(
                            "Bonjour %s,\n\n" +
                                    "Votre actualité « %s » a été examinée et acceptée par l'administration.\n\n" +
                                    "Titre: %s\n" +
                                    "Date de validité: %s\n\n" +
                                    "L'actualité est maintenant publiée et visible.\n\n" +
                                    "Merci pour votre contribution!\n\n" +
                                    "Cordialement,\n" +
                                    "L'équipe de la Plateforme",
                            user.getPrenom(),
                            actualite.getTitre(),
                            actualite.getTitre(),
                            actualite.getDateValidite() != null ? actualite.getDateValidite().toString()
                                    : "Non définie");

                    emailService.envoyerEmail(user.getEmail(), sujet, contenu);
                    System.out.println("✅ [EMAIL VALIDATION] Email queueé pour: " + user.getEmail());
                } else {
                    System.out.println("⚠️ [EMAIL VALIDATION] User null or email null");
                }
            }
        } catch (Exception e) {
            System.err
                    .println("❌ [EMAIL VALIDATION] Erreur lors de l'envoi de l'email de validation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Envoie un email de rejet d'actualité à tous les utilisateurs liés au
     * soumettant
     */
    private void envoyerEmailRejet(Actualite actualite) {
        try {
            System.out.println("📧 [EMAIL REJET] Début de l'envoi");

            if (actualite.getTypeSoumettant() == null || actualite.getSoumettantId() == null) {
                System.out.println("❌ [EMAIL REJET] TypeSoumettant ou SoumettantId null");
                return; // Pas de soumettant, ne pas envoyer d'email
            }

            System.out.println("📧 [EMAIL REJET] TypeSoumettant: " + actualite.getTypeSoumettant() + ", SoumettantId: "
                    + actualite.getSoumettantId());

            List<User> users = new java.util.ArrayList<>();

            // Récupérer les utilisateurs selon le type de soumettant
            switch (actualite.getTypeSoumettant()) {
                case MUTUELLE:
                    System.out.println("📧 [EMAIL REJET] Recherche utilisateurs MUTUELLE");
                    users = userRepository.findByMutuelleId(actualite.getSoumettantId());
                    break;
                case FEDERATION:
                    System.out.println("📧 [EMAIL REJET] Recherche utilisateurs FEDERATION");
                    users = userRepository.findByFederationId(actualite.getSoumettantId());
                    break;
                case UNION:
                    System.out.println("📧 [EMAIL REJET] Recherche utilisateurs UNION");
                    users = userRepository.findByUnionId(actualite.getSoumettantId());
                    break;
                case STRUCTURE_APPUI:
                    System.out.println("📧 [EMAIL REJET] Recherche utilisateurs STRUCTURE_APPUI");
                    users = userRepository.findByStructureAppuiId(actualite.getSoumettantId());
                    break;
                default:
                    System.out.println("❌ [EMAIL REJET] Type non supporté: " + actualite.getTypeSoumettant());
                    return; // Type non supporté
            }

            System.out.println("📧 [EMAIL REJET] Nombre d'utilisateurs trouvés: " + users.size());

            // Envoyer l'email à chaque utilisateur
            for (User user : users) {
                if (user != null && user.getEmail() != null) {
                    System.out.println("📧 [EMAIL REJET] Envoi à: " + user.getEmail());
                    String sujet = "❌ Votre actualité a été rejetée";
                    String contenu = String.format(
                            "Bonjour %s,\n\n" +
                                    "Nous avons examiné votre actualité « %s » et nous devons vous informer qu'elle a été rejetée.\n\n"
                                    +
                                    "Titre: %s\n\n" +
                                    "Motif du rejet:\n%s\n\n" +
                                    "Vous pouvez corriger votre actualité en fonction du motif de rejet et la soumettre à nouveau.\n\n"
                                    +
                                    "Cordialement,\n" +
                                    "L'équipe de la Plateforme",
                            user.getPrenom(),
                            actualite.getTitre(),
                            actualite.getTitre(),
                            actualite.getMotifRejet() != null ? actualite.getMotifRejet() : "Non spécifié");

                    emailService.envoyerEmail(user.getEmail(), sujet, contenu);
                    System.out.println("✅ [EMAIL REJET] Email queueé pour: " + user.getEmail());
                } else {
                    System.out.println("⚠️ [EMAIL REJET] User null or email null");
                }
            }
        } catch (Exception e) {
            System.err.println("❌ [EMAIL REJET] Erreur lors de l'envoi de l'email de rejet: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Convertit une entité Actualite en ActualiteAdminDTO
     */
    private ActualiteAdminDTO mapToAdminDTO(Actualite actualite) {
        ActualiteAdminDTO dto = new ActualiteAdminDTO();
        dto.setId(actualite.getId());
        dto.setTitre(actualite.getTitre());
        dto.setDescription(actualite.getDescription());
        dto.setStatut(actualite.getStatut());
        dto.setMotifRejet(actualite.getMotifRejet());
        dto.setCreatedAt(actualite.getCreatedAt());
        dto.setUpdatedAt(actualite.getUpdatedAt());
        dto.setDateValidite(actualite.getDateValidite());

        // Construire l'URL complète de l'image
        if (actualite.getImage() != null && !actualite.getImage().isEmpty()) {
            String imageUrl = baseUrl + "/uploads/actualites/" + actualite.getImage();
            dto.setImage(imageUrl);
        }

        // Informations de la mutuelle
        if (actualite.getMutuelle() != null) {
            dto.setMutuelleId(actualite.getMutuelle().getId());
            dto.setMutuelleNom(actualite.getMutuelle().getNom());
        }

        // Informations polymorphes : charger le nom du soumettant basé sur le type
        if (actualite.getTypeSoumettant() != null && actualite.getSoumettantId() != null) {
            switch (actualite.getTypeSoumettant()) {
                case FEDERATION:
                    federationRepository.findById(actualite.getSoumettantId())
                            .ifPresent(federation -> dto.setFederationNom(federation.getNom()));
                    break;
                case UNION:
                    unionRepository.findById(actualite.getSoumettantId())
                            .ifPresent(union -> dto.setUnionNom(union.getIntitule()));
                    break;
                case STRUCTURE_APPUI:
                    // TODO: charger le nom de la structure d'appui
                    break;
                default:
                    break;
            }
        }

        return dto;
    }
}
