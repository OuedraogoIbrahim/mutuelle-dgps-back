package com.example.gestionmutuelles.ORGANISATIONS.Actualite.service;

import com.example.gestionmutuelles.Entity.Actualite;
import com.example.gestionmutuelles.Entity.Federation;
import com.example.gestionmutuelles.Entity.Union;
import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Enum.StatutActualite;
import com.example.gestionmutuelles.Enum.TypeSoumettant;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.Repository.FederationRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.Repository.UnionRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.UserRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service.EmailService;
import com.example.gestionmutuelles.ORGANISATIONS.Actualite.dto.OrganisationsActualiteCreateDTO;
import com.example.gestionmutuelles.ORGANISATIONS.Actualite.dto.OrganisationsActualiteDTO;
import com.example.gestionmutuelles.ORGANISATIONS.Actualite.dto.OrganisationsActualiteUpdateDTO;
import com.example.gestionmutuelles.ORGANISATIONS.Actualite.repository.OrganisationsActualiteRepository;
import com.example.gestionmutuelles.Mutuelle.Actualite.service.ActualiteFileStorageService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Value;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class OrganisationsActualiteService {

    private final OrganisationsActualiteRepository organisationsActualiteRepository;
    private final ActualiteFileStorageService fileStorageService;
    private final FederationRepository federationRepository;
    private final UnionRepository unionRepository;
    private final EmailService emailService;
    private final UserRepository userRepository;

    @Value("${app.base-url}")
    private String baseUrl;

    public OrganisationsActualiteService(
            OrganisationsActualiteRepository organisationsActualiteRepository,
            ActualiteFileStorageService fileStorageService,
            FederationRepository federationRepository,
            UnionRepository unionRepository,
            EmailService emailService,
            UserRepository userRepository) {
        this.organisationsActualiteRepository = organisationsActualiteRepository;
        this.fileStorageService = fileStorageService;
        this.federationRepository = federationRepository;
        this.unionRepository = unionRepository;
        this.emailService = emailService;
        this.userRepository = userRepository;
    }

    /**
     * Crée une actualité pour une organisation (Federation, Union ou
     * StructureAppui)
     */
    public OrganisationsActualiteDTO creerActualite(
            OrganisationsActualiteCreateDTO createDTO,
            TypeSoumettant typeSoumettant,
            UUID soumettantId,
            MultipartFile image) {
        Actualite actualite = Actualite.builder()
                .titre(createDTO.getTitre())
                .description(createDTO.getDescription())
                .statut(StatutActualite.BROUILLON)
                .typeSoumettant(typeSoumettant)
                .soumettantId(soumettantId)
                .build();

        // Stocker l'image si présente
        if (image != null && !image.isEmpty()) {
            String fileName = fileStorageService.storeFile(image);
            actualite.setImage(fileName);
        }

        Actualite saved = organisationsActualiteRepository.save(actualite);
        return mapToDTO(saved, soumettantId, typeSoumettant);
    }

    /**
     * Met à jour une actualité
     */
    public OrganisationsActualiteDTO mettreAJourActualite(
            UUID actualiteId,
            OrganisationsActualiteUpdateDTO updateDTO,
            UUID soumettantId,
            MultipartFile image) {
        Actualite actualite = organisationsActualiteRepository.findById(actualiteId)
                .orElseThrow(() -> new IllegalArgumentException("Actualité non trouvée"));

        // Vérifier que l'utilisateur propriétaire peut modifier
        if (!actualite.getSoumettantId().equals(soumettantId)) {
            throw new IllegalArgumentException("Vous n'avez pas le droit de modifier cette actualité");
        }

        if (updateDTO.getTitre() != null) {
            actualite.setTitre(updateDTO.getTitre());
        }
        if (updateDTO.getDescription() != null) {
            actualite.setDescription(updateDTO.getDescription());
        }

        // Stocker la nouvelle image si présente
        if (image != null && !image.isEmpty()) {
            // Supprimer l'ancienne image si elle existe
            if (actualite.getImage() != null && !actualite.getImage().isEmpty()) {
                try {
                    fileStorageService.deleteFile(actualite.getImage());
                } catch (Exception e) {
                    // Log l'erreur mais continue
                    System.err.println("Erreur lors de la suppression de l'ancienne image: " + e.getMessage());
                }
            }
            // Stocker le nom du fichier (pas l'URL)
            String fileName = fileStorageService.storeFile(image);
            actualite.setImage(fileName);
        }

        if (updateDTO.getStatut() != null) {
            actualite.setStatut(updateDTO.getStatut());
        }

        actualite.setUpdatedAt(LocalDateTime.now());
        Actualite updated = organisationsActualiteRepository.save(actualite);
        return mapToDTO(updated);
    }

    /**
     * Récupère les actualités d'une organisation
     */
    public Page<OrganisationsActualiteDTO> getActualites(
            TypeSoumettant typeSoumettant,
            UUID soumettantId,
            Pageable pageable) {
        return organisationsActualiteRepository
                .findByTypeSoumettantAndSoumettantId(typeSoumettant, soumettantId, pageable)
                .map(this::mapToDTO);
    }

    /**
     * Récupère les actualités publiées d'une organisation
     */
    public Page<OrganisationsActualiteDTO> getActualitesPubliees(
            TypeSoumettant typeSoumettant,
            UUID soumettantId,
            Pageable pageable) {
        return organisationsActualiteRepository
                .findByTypeSoumettantAndSoumettantIdAndStatut(
                        typeSoumettant, soumettantId, StatutActualite.PUBLIE, pageable)
                .map(this::mapToDTO);
    }

    /**
     * Soumet une actualité pour validation (passe le statut à SOUMIS)
     * Vérifie que le statut actuel est BROUILLON avant de permettre la soumission
     */
    public OrganisationsActualiteDTO soumettreActualite(
            UUID actualiteId,
            UUID soumettantId) {
        Actualite actualite = organisationsActualiteRepository.findById(actualiteId)
                .orElseThrow(() -> new IllegalArgumentException("Actualité non trouvée"));

        if (!actualite.getSoumettantId().equals(soumettantId)) {
            throw new IllegalArgumentException("Vous n'avez pas le droit de soumettre cette actualité");
        }

        // Vérifier que le statut est BROUILLON
        if (!actualite.getStatut().equals(StatutActualite.BROUILLON)) {
            throw new IllegalArgumentException(
                    "Seules les actualités en brouillon peuvent être soumises. Statut actuel: "
                            + actualite.getStatut());
        }

        actualite.setStatut(StatutActualite.SOUMIS);
        actualite.setUpdatedAt(LocalDateTime.now());

        Actualite submitted = organisationsActualiteRepository.save(actualite);

        // Notifier les administrateurs de la soumission
        notifierAdminsSubmission(submitted);

        return mapToDTO(submitted);
    }

    /**
     * Supprime une actualité
     */
    public void supprimerActualite(UUID actualiteId, UUID soumettantId) {
        Actualite actualite = organisationsActualiteRepository.findById(actualiteId)
                .orElseThrow(() -> new IllegalArgumentException("Actualité non trouvée"));

        if (!actualite.getSoumettantId().equals(soumettantId)) {
            throw new IllegalArgumentException("Vous n'avez pas le droit de supprimer cette actualité");
        }

        organisationsActualiteRepository.delete(actualite);
    }

    /**
     * Mappe une Actualite vers OrganisationsActualiteDTO (surcharge simple)
     */
    private OrganisationsActualiteDTO mapToDTO(Actualite actualite) {
        return mapToDTO(actualite, actualite.getSoumettantId(), actualite.getTypeSoumettant());
    }

    /**
     * Mappe une Actualite vers OrganisationsActualiteDTO avec nom du soumettant
     */
    private OrganisationsActualiteDTO mapToDTO(Actualite actualite, UUID soumettantId, TypeSoumettant typeSoumettant) {
        String soumettantNom = null;

        // Récupérer le nom du soumettant selon son type
        if (typeSoumettant == TypeSoumettant.FEDERATION) {
            Federation fed = federationRepository.findById(soumettantId).orElse(null);
            if (fed != null)
                soumettantNom = fed.getNom();
        } else if (typeSoumettant == TypeSoumettant.UNION) {
            Union union = unionRepository.findById(soumettantId).orElse(null);
            if (union != null)
                soumettantNom = union.getIntitule();
        }
        // Note: STRUCTURE_APPUI n'a pas d'entité actuellement

        // Construire l'URL complète de l'image
        String imageUrl = null;
        if (actualite.getImage() != null && !actualite.getImage().isEmpty()) {
            imageUrl = baseUrl + "/uploads/actualites/" + actualite.getImage();
        }

        return OrganisationsActualiteDTO.builder()
                .id(actualite.getId())
                .titre(actualite.getTitre())
                .description(actualite.getDescription())
                .image(imageUrl)
                .createdAt(actualite.getCreatedAt())
                .updatedAt(actualite.getUpdatedAt())
                .dateValidite(actualite.getDateValidite())
                .statut(actualite.getStatut())
                .motifRejet(actualite.getMotifRejet())
                .typeSoumettant(actualite.getTypeSoumettant())
                .soumettantId(actualite.getSoumettantId())
                .soumettantNom(soumettantNom)
                .build();
    }

    /**
     * Envoie une notification aux administrateurs lorsqu'une actualité est soumise
     */
    private void notifierAdminsSubmission(Actualite actualite) {
        try {
            System.out.println("📧 [ADMIN NOTIFICATION] Début d'envoi de notification aux admins");

            // Récupérer tous les admins/super admins par role
            List<User> admins = userRepository.findByRoleName("SUPER_ADMIN");
            List<User> adminDgps = userRepository.findByRoleName("ADMIN_DGPS");
            admins.addAll(adminDgps);

            System.out.println("📧 [ADMIN NOTIFICATION] Nombre d'administrateurs trouvés: " + admins.size());

            // Récupérer le nom du soumettant selon le type
            String soumettantNom = getSoumettantNom(actualite);

            // Envoyer un email à chaque admin
            for (User admin : admins) {
                if (admin != null && admin.getEmail() != null) {
                    System.out.println("📧 [ADMIN NOTIFICATION] Envoi à: " + admin.getEmail());

                    String sujet = "📬 Nouvelle actualité organisationnelle soumise à modération";
                    String contenu = String.format(
                            "Bonjour %s,\n\n" +
                                    "Une nouvelle actualité a été soumise par une organisation et attend votre modération.\n\n"
                                    +
                                    "Détails:\n" +
                                    "- Titre: %s\n" +
                                    "- Type: %s\n" +
                                    "- Organisation: %s\n" +
                                    "- Description: %s\n\n" +
                                    "Veuillez vous connecter à l'application pour l'examiner et la valider ou la rejeter.\n\n"
                                    +
                                    "Cordialement,\n" +
                                    "La Plateforme de Gestion des Mutuelles",
                            admin.getPrenom(),
                            actualite.getTitre(),
                            actualite.getTypeSoumettant(),
                            soumettantNom,
                            actualite.getDescription() != null
                                    ? actualite.getDescription().substring(0,
                                            Math.min(100, actualite.getDescription().length())) + "..."
                                    : "Aucune description");

                    emailService.envoyerEmail(admin.getEmail(), sujet, contenu);
                    System.out.println("✅ [ADMIN NOTIFICATION] Email queueé pour: " + admin.getEmail());
                }
            }
        } catch (Exception e) {
            System.err.println(
                    "❌ [ADMIN NOTIFICATION] Erreur lors de l'envoi de la notification aux admins: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Récupère le nom du soumettant selon le type
     */
    private String getSoumettantNom(Actualite actualite) {
        if (actualite.getTypeSoumettant() == null || actualite.getSoumettantId() == null) {
            return "Inconnue";
        }

        try {
            switch (actualite.getTypeSoumettant()) {
                case FEDERATION:
                    return federationRepository.findById(actualite.getSoumettantId())
                            .map(Federation::getNom)
                            .orElse("Fédération inconnue");
                case UNION:
                    return unionRepository.findById(actualite.getSoumettantId())
                            .map(Union::getIntitule)
                            .orElse("Union inconnue");
                default:
                    return "Organisation inconnue";
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de la récupération du nom du soumettant: " + e.getMessage());
            return "Inconnue";
        }
    }
}
