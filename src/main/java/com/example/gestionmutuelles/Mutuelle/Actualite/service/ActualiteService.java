package com.example.gestionmutuelles.Mutuelle.Actualite.service;

import com.example.gestionmutuelles.Entity.Actualite;
import com.example.gestionmutuelles.Entity.Mutuelle;
import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Enum.StatutActualite;
import com.example.gestionmutuelles.Enum.TypeSoumettant;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.UserRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service.EmailService;
import com.example.gestionmutuelles.Mutuelle.Actualite.dto.ActualiteCreateDTO;
import com.example.gestionmutuelles.Mutuelle.Actualite.dto.ActualiteDTO;
import com.example.gestionmutuelles.Mutuelle.Actualite.dto.ActualiteUpdateDTO;
import com.example.gestionmutuelles.Mutuelle.Actualite.repository.ActualiteRepository;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

/**
 * Service pour gérer les actualités
 */
@Service
@Transactional(readOnly = true)
public class ActualiteService {

    private final ActualiteRepository actualiteRepository;
    private final MutuelleRepository mutuelleRepository;
    private final ActualiteFileStorageService fileStorageService;
    private final EmailService emailService;
    private final UserRepository userRepository;

    @Value("${app.base-url}")
    private String baseUrl;

    public ActualiteService(
            ActualiteRepository actualiteRepository,
            MutuelleRepository mutuelleRepository,
            ActualiteFileStorageService fileStorageService,
            EmailService emailService,
            UserRepository userRepository) {
        this.actualiteRepository = actualiteRepository;
        this.mutuelleRepository = mutuelleRepository;
        this.fileStorageService = fileStorageService;
        this.emailService = emailService;
        this.userRepository = userRepository;
    }

    /**
     * Récupère toutes les actualités d'une mutuelle
     */
    public Page<ActualiteDTO> getActualites(UUID mutuelleId, Pageable pageable) {
        return actualiteRepository.findByMutuelleId(mutuelleId, pageable)
                .map(this::mapToDTO);
    }

    /**
     * Récupère les actualités d'une mutuelle par statut
     */
    public Page<ActualiteDTO> getActualitesByStatut(UUID mutuelleId, StatutActualite statut, Pageable pageable) {
        return actualiteRepository.findByMutuelleIdAndStatut(mutuelleId, statut, pageable)
                .map(this::mapToDTO);
    }

    /**
     * Récupère une actualité par ID
     */
    public ActualiteDTO getActualite(UUID mutuelleId, UUID actualiteId) {
        Actualite actualite = actualiteRepository.findByIdAndMutuelleId(actualiteId, mutuelleId)
                .orElseThrow(() -> new ResourceNotFoundException("Actualité non trouvée"));
        return mapToDTO(actualite);
    }

    /**
     * 
     * Crée une nouvelle actualité avec image
     */
    @Transactional
    public ActualiteDTO createActualite(UUID mutuelleId, ActualiteCreateDTO createDTO, MultipartFile image) {
        Mutuelle mutuelle = mutuelleRepository.findById(mutuelleId)
                .orElseThrow(() -> new ResourceNotFoundException("Mutuelle non trouvée"));

        Actualite actualite = new Actualite();
        actualite.setTitre(createDTO.getTitre());
        actualite.setDescription(createDTO.getDescription());

        // Stocker l'image si présente
        if (image != null && !image.isEmpty()) {
            String fileName = fileStorageService.storeFile(image);
            actualite.setImage(fileName);
        }

        actualite.setMutuelle(mutuelle);
        actualite.setTypeSoumettant(TypeSoumettant.MUTUELLE); // Source = MUTUELLE
        actualite.setSoumettantId(mutuelle.getId()); // ID de la mutuelle pour le routing email
        // Le statut est automatiquement mis à BROUILLON dans le constructeur

        Actualite saved = actualiteRepository.save(actualite);
        return mapToDTO(saved);
    }

    /**
     * Met à jour une actualité (sans modifier l'image)
     */
    @Transactional
    public ActualiteDTO updateActualite(UUID mutuelleId, UUID actualiteId, ActualiteUpdateDTO updateDTO) {
        Actualite actualite = actualiteRepository.findByIdAndMutuelleId(actualiteId, mutuelleId)
                .orElseThrow(() -> new ResourceNotFoundException("Actualité non trouvée"));

        actualite.setTitre(updateDTO.getTitre());
        actualite.setDescription(updateDTO.getDescription());
        // L'image n'est pas modifiée ici, il y a un endpoint séparé pour ça

        Actualite updated = actualiteRepository.save(actualite);
        return mapToDTO(updated);
    }

    /**
     * Met à jour l'image d'une actualité
     */
    @Transactional
    public ActualiteDTO updateActualiteImage(UUID mutuelleId, UUID actualiteId, MultipartFile image) {
        Actualite actualite = actualiteRepository.findByIdAndMutuelleId(actualiteId, mutuelleId)
                .orElseThrow(() -> new ResourceNotFoundException("Actualité non trouvée"));

        // Supprimer l'ancienne image si elle existe
        if (actualite.getImage() != null && !actualite.getImage().isEmpty()) {
            try {
                fileStorageService.deleteFile(actualite.getImage());
            } catch (Exception e) {
                // Log l'erreur mais continue
                System.err.println("Erreur lors de la suppression de l'ancienne image: " + e.getMessage());
            }
        }

        // Stocker la nouvelle image
        if (image != null && !image.isEmpty()) {
            String fileName = fileStorageService.storeFile(image);
            actualite.setImage(fileName);
        }

        Actualite updated = actualiteRepository.save(actualite);
        return mapToDTO(updated);
    }

    /**
     * Supprime une actualité et son image
     */
    @Transactional
    public void deleteActualite(UUID mutuelleId, UUID actualiteId) {
        Actualite actualite = actualiteRepository.findByIdAndMutuelleId(actualiteId, mutuelleId)
                .orElseThrow(() -> new ResourceNotFoundException("Actualité non trouvée"));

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
     * Change le statut d'une actualité de BROUILLON à SOUMIS
     */
    @Transactional
    public ActualiteDTO soumettreActualite(UUID mutuelleId, UUID actualiteId) {
        Actualite actualite = actualiteRepository.findByIdAndMutuelleId(actualiteId, mutuelleId)
                .orElseThrow(() -> new ResourceNotFoundException("Actualité non trouvée"));

        if (actualite.getStatut() != StatutActualite.BROUILLON) {
            throw new IllegalStateException("Seules les actualités en brouillon peuvent être soumises");
        }

        actualite.setStatut(StatutActualite.SOUMIS);
        Actualite updated = actualiteRepository.save(actualite);

        // Notifier les administrateurs de la soumission
        notifierAdminsSubmission(updated);

        return mapToDTO(updated);
    }

    /**
     * Convertit une entité Actualite en DTO
     */
    private ActualiteDTO mapToDTO(Actualite actualite) {
        ActualiteDTO dto = new ActualiteDTO();
        dto.setId(actualite.getId());
        dto.setTitre(actualite.getTitre());
        dto.setDescription(actualite.getDescription());

        // Construire l'URL complète de l'image
        if (actualite.getImage() != null && !actualite.getImage().isEmpty()) {
            String imageUrl = baseUrl + "/uploads/actualites/" + actualite.getImage();
            dto.setImage(imageUrl);
        } else {
            dto.setImage(null);
        }

        dto.setStatut(actualite.getStatut());
        dto.setMotifRejet(actualite.getMotifRejet());
        dto.setMutuelleId(actualite.getMutuelle().getId());
        dto.setMutuelleNom(actualite.getMutuelle().getNom());
        dto.setCreatedAt(actualite.getCreatedAt());
        dto.setUpdatedAt(actualite.getUpdatedAt());
        dto.setDateValidite(actualite.getDateValidite());
        return dto;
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

            // Envoyer un email à chaque admin
            for (User admin : admins) {
                if (admin != null && admin.getEmail() != null) {
                    System.out.println("📧 [ADMIN NOTIFICATION] Envoi à: " + admin.getEmail());

                    String sujet = "Nouvelle actualité soumise";
                    String contenu = String.format(
                            "Bonjour %s,\n\n" +
                                    "Une nouvelle actualité a été soumise et attend votre modération.\n\n" +
                                    "Détails:\n" +
                                    "- Titre: %s\n" +
                                    "- Mutuelle: %s\n" +
                                    "- Description: %s\n\n" +
                                    "Veuillez vous connecter à l'application pour l'examiner et la valider ou la rejeter.\n\n"
                                    +
                                    "Cordialement,\n" +
                                    "La Plateforme de Gestion des Mutuelles",
                            admin.getPrenom(),
                            actualite.getTitre(),
                            actualite.getMutuelle().getNom(),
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
}
