package com.example.gestionmutuelles.Mutuelle.Adherent.Service;

import com.example.gestionmutuelles.Entity.Adherent;
import com.example.gestionmutuelles.Entity.Localite;
import com.example.gestionmutuelles.Entity.SystemeAdhesion;
import com.example.gestionmutuelles.Mutuelle.Adherent.DTO.AdherentCreateDTO;
import com.example.gestionmutuelles.Mutuelle.Adherent.DTO.AdherentDTO;
import com.example.gestionmutuelles.Mutuelle.Adherent.DTO.AdherentUpdateDTO;
import com.example.gestionmutuelles.Mutuelle.Adherent.Repository.AdherentRepository;
import com.example.gestionmutuelles.Mutuelle.Localite.Repository.LocaliteRepository;
import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Repository.SystemeAdhesionRepository;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.Repository.CotisationRepository;
import com.example.gestionmutuelles.Entity.Cotisation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageImpl;

@Service
@Transactional
public class AdherentService {

    private final AdherentRepository adherentRepository;
    private final LocaliteRepository localiteRepository;
    private final SystemeAdhesionRepository systemeAdhesionRepository;
    private final CotisationRepository cotisationRepository;

    @Value("${file.storage.adherents-dir}")
    private String uploadDir;

    public AdherentService(AdherentRepository adherentRepository,
            LocaliteRepository localiteRepository,
            SystemeAdhesionRepository systemeAdhesionRepository,
            CotisationRepository cotisationRepository) {
        this.adherentRepository = adherentRepository;
        this.localiteRepository = localiteRepository;
        this.systemeAdhesionRepository = systemeAdhesionRepository;
        this.cotisationRepository = cotisationRepository;
    }

    /**
     * Crée un nouvel adhérent avec matricule auto-généré
     */
    public AdherentDTO creerAdherent(AdherentCreateDTO dto, MultipartFile photo, UUID mutuelleId) {
        // Vérifier que la localité appartient à la mutuelle
        Localite localite = localiteRepository.findById(dto.getLocaliteId())
                .orElseThrow(() -> new ResourceNotFoundException("Localité non trouvée"));

        if (!localite.getMutuelleId().equals(mutuelleId)) {
            throw new IllegalArgumentException("La localité ne fait pas partie de cette mutuelle");
        }

        // Générer le matricule
        String matricule = genererMatricule(mutuelleId);

        // Créer l'adhérent
        Adherent adherent = new Adherent();
        adherent.setMatricule(matricule);
        adherent.setNom(dto.getNom());
        adherent.setPrenom(dto.getPrenom());
        adherent.setDateNaissance(dto.getDateNaissance());
        adherent.setSexe(dto.getSexe());
        adherent.setProfession(dto.getProfession());
        adherent.setTelephone(dto.getTelephone());
        adherent.setEmail(dto.getEmail());
        adherent.setAdresse(dto.getAdresse());
        adherent.setVille(dto.getVille());
        adherent.setLocalite(localite);
        adherent.setSystemeAdhesionId(dto.getSystemeAdhesionId());
        adherent.setDateAdhesion(dto.getDateAdhesion());
        adherent.setMontantAdhesion(dto.getMontantAdhesion());
        adherent.setMontantCotisation(dto.getMontantCotisation());
        adherent.setStatut("ACTIF");

        // Sauvegarder d'abord l'adhérent pour obtenir son ID
        adherent = adherentRepository.save(adherent);

        // Gérer l'upload de la photo (obligatoire)
        if (photo == null || photo.isEmpty()) {
            throw new IllegalArgumentException("La photo est obligatoire");
        }
        String photoUrl = sauvegarderPhoto(photo, adherent.getId());
        adherent.setPhotoUrl(photoUrl);
        adherent = adherentRepository.save(adherent);

        return new AdherentDTO(adherent);
    }

    /**
     * Liste tous les adhérents actifs (non supprimés) d'une mutuelle
     */
    @Transactional(readOnly = true)
    public Page<AdherentDTO> listerAdherentsActifs(UUID mutuelleId, Pageable pageable) {
        return adherentRepository.findAllActivesByMutuelleId(mutuelleId, pageable)
                .map(adherent -> enrichirAdherentDTO(new AdherentDTO(adherent)));
    }

    /**
     * Recherche des adhérents avec filtres optionnels (y compris localité et statut
     * cotisation)
     */
    /**
     * Recherche des adhérents avec filtres optionnels (y compris localité et statut
     * cotisation)
     */
    @Transactional(readOnly = true)
    public Page<AdherentDTO> rechercherAdherents(UUID mutuelleId, String matricule, String nom,
            String prenom, LocalDate dateAdhesion, UUID localiteId, String statutCotisante, Pageable pageable) {

        // Si le filtre par statutCotisante est fourni, récupérer TOUS les adhérents et
        // filtrer côté application
        if (statutCotisante != null && !statutCotisante.isEmpty()) {
            // Récupérer tous les adhérents sans pagination du repository
            List<Adherent> allAdherents = adherentRepository.searchAdherentsAll(mutuelleId, matricule, nom, prenom,
                    dateAdhesion, localiteId);

            // Mapper à DTO et enrichir
            List<AdherentDTO> dtos = allAdherents.stream()
                    .map(adherent -> enrichirAdherentDTO(new AdherentDTO(adherent)))
                    .collect(Collectors.toList());

            // Filtrer par statutCotisante
            dtos = dtos.stream()
                    .filter(dto -> statutCotisante.equals(dto.getStatutCotisante()))
                    .collect(Collectors.toList());

            // Appliquer la pagination manuellement sur les résultats filtrés
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), dtos.size());
            List<AdherentDTO> pageContent = dtos.subList(start, end);

            return new PageImpl<>(pageContent, pageable, dtos.size());
        } else {
            // Sans filtre par statutCotisante, utiliser la pagination du repository
            Page<Adherent> adherentsPage = adherentRepository.searchAdherents(mutuelleId, matricule, nom, prenom,
                    dateAdhesion, localiteId, pageable);

            return adherentsPage.map(adherent -> enrichirAdherentDTO(new AdherentDTO(adherent)));
        }
    }

    /**
     * Récupère un adhérent par son ID
     */
    @Transactional(readOnly = true)
    public AdherentDTO getAdherentById(UUID id, UUID mutuelleId) {
        Adherent adherent = adherentRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Adhérent non trouvé"));

        // Vérifier que l'adhérent appartient à la mutuelle
        if (!adherent.getLocalite().getMutuelleId().equals(mutuelleId)) {
            throw new IllegalArgumentException("Cet adhérent ne fait pas partie de votre mutuelle");
        }

        return enrichirAdherentDTO(new AdherentDTO(adherent));
    }

    /**
     * Met à jour un adhérent
     */
    public AdherentDTO mettreAJourAdherent(UUID id, AdherentUpdateDTO dto, MultipartFile photo, UUID mutuelleId) {
        Adherent adherent = adherentRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Adhérent non trouvé"));

        // Vérifier que l'adhérent appartient à la mutuelle
        if (!adherent.getLocalite().getMutuelleId().equals(mutuelleId)) {
            throw new IllegalArgumentException("Cet adhérent ne fait pas partie de votre mutuelle");
        }

        // Vérifier que la nouvelle localité appartient à la mutuelle
        Localite localite = localiteRepository.findById(dto.getLocaliteId())
                .orElseThrow(() -> new ResourceNotFoundException("Localité non trouvée"));

        if (!localite.getMutuelleId().equals(mutuelleId)) {
            throw new IllegalArgumentException("La localité ne fait pas partie de cette mutuelle");
        }

        // Mettre à jour les champs
        adherent.setNom(dto.getNom());
        adherent.setPrenom(dto.getPrenom());
        adherent.setDateNaissance(dto.getDateNaissance());
        adherent.setSexe(dto.getSexe());
        adherent.setProfession(dto.getProfession());
        adherent.setTelephone(dto.getTelephone());
        adherent.setEmail(dto.getEmail());
        adherent.setAdresse(dto.getAdresse());
        adherent.setVille(dto.getVille());
        adherent.setLocalite(localite);
        adherent.setSystemeAdhesionId(dto.getSystemeAdhesionId());
        adherent.setDateAdhesion(dto.getDateAdhesion());
        adherent.setMontantAdhesion(dto.getMontantAdhesion());
        adherent.setMontantCotisation(dto.getMontantCotisation());

        // Gérer l'upload de la nouvelle photo si présente
        if (photo != null && !photo.isEmpty()) {
            // Supprimer l'ancienne photo si elle existe
            if (adherent.getPhotoUrl() != null) {
                supprimerPhoto(adherent.getPhotoUrl());
            }
            String photoUrl = sauvegarderPhoto(photo, adherent.getId());
            adherent.setPhotoUrl(photoUrl);
        }

        adherent = adherentRepository.save(adherent);
        return enrichirAdherentDTO(new AdherentDTO(adherent));
    }

    /**
     * Supprime (soft delete) un adhérent
     */
    public void supprimerAdherent(UUID id, UUID mutuelleId) {
        Adherent adherent = adherentRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Adhérent non trouvé"));

        // Vérifier que l'adhérent appartient à la mutuelle
        if (!adherent.getLocalite().getMutuelleId().equals(mutuelleId)) {
            throw new IllegalArgumentException("Cet adhérent ne fait pas partie de votre mutuelle");
        }

        // Soft delete
        adherent.setDeletedAt(LocalDateTime.now());
        adherentRepository.save(adherent);
    }

    /**
     * Toggle le statut d'un adhérent (ACTIF <-> INACTIF)
     */
    public AdherentDTO toggleStatut(UUID id, UUID mutuelleId) {
        Adherent adherent = adherentRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Adhérent non trouvé"));

        // Vérifier que l'adhérent appartient à la mutuelle
        if (!adherent.getLocalite().getMutuelleId().equals(mutuelleId)) {
            throw new IllegalArgumentException("Cet adhérent ne fait pas partie de votre mutuelle");
        }

        // Toggle statut
        if ("ACTIF".equals(adherent.getStatut())) {
            adherent.setStatut("INACTIF");
        } else {
            adherent.setStatut("ACTIF");
        }

        adherent = adherentRepository.save(adherent);
        return enrichirAdherentDTO(new AdherentDTO(adherent));
    }

    /**
     * Enrichir AdherentDTO avec le nom du système d'adhésion et le statut de
     * cotisation
     */
    private AdherentDTO enrichirAdherentDTO(AdherentDTO dto) {
        if (dto.getSystemeAdhesionId() != null) {
            systemeAdhesionRepository.findById(dto.getSystemeAdhesionId())
                    .ifPresent(systeme -> {
                        dto.setSystemeAdhesionCode(systeme.getCode());
                        dto.setSystemeAdhesionNom(systeme.getLibelle());
                    });
        }

        // Ajouter le statut de cotisation
        Integer annee = java.time.Year.now().getValue();
        java.util.Optional<Cotisation> cotisation = cotisationRepository
                .findByAdherentAndAnnee(dto.getId(), annee);

        if (cotisation.isPresent()) {
            Cotisation cot = cotisation.get();
            if (cot.getDateDebutSoins() != null) {
                LocalDate dateExpiration = cot.getDateDebutSoins().toLocalDate().plusMonths(12);
                if (LocalDate.now().isBefore(dateExpiration)
                        || LocalDate.now().isEqual(dateExpiration)) {
                    dto.setStatutCotisante("à jour");
                } else {
                    dto.setStatutCotisante("non à jour");
                }
            } else {
                dto.setStatutCotisante("non à jour");
            }
        } else {
            dto.setStatutCotisante("non à jour");
        }

        return dto;
    }

    /**
     * Génère un matricule au format YYYYBFA000001, YYYYBFA000002, etc.
     * Le compteur est global (tous les adhérents de toutes les mutuelles)
     * et recommence à 1 chaque nouvelle année.
     */
    private String genererMatricule(UUID mutuelleId) {
        // Obtenir l'année courante
        int annee = java.time.Year.now().getValue();
        String yearPrefix = annee + "BFA%";

        // Chercher le dernier matricule de l'année en cours (parmi Adherent et
        // PersonneACharge)
        String dernierMatricule = adherentRepository.findLastMatriculeByYearShared(yearPrefix).orElse(null);

        int nouveauNumero = 1;
        if (dernierMatricule != null && dernierMatricule.startsWith(annee + "BFA")) {
            // Extraire le numéro (2026BFA000001 -> 1)
            String numeroStr = dernierMatricule.substring(7); // Enlève "YYYYBFA"
            nouveauNumero = Integer.parseInt(numeroStr) + 1;
        }

        // Formater: YYYYBFA + numéro sur 6 chiffres
        return String.format("%dBFA%06d", annee, nouveauNumero);
    }

    /**
     * Sauvegarde une photo d'adhérent et retourne l'URL
     */
    private String sauvegarderPhoto(MultipartFile photo, UUID adherentId) {
        try {
            // Créer le répertoire s'il n'existe pas
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Obtenir l'extension du fichier
            String originalFilename = photo.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            // Créer un nom de fichier unique
            String filename = adherentId.toString() + extension;
            Path filePath = uploadPath.resolve(filename);

            // Sauvegarder le fichier
            Files.copy(photo.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // Retourner le chemin relatif
            return uploadDir + "/" + filename;

        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la sauvegarde de la photo: " + e.getMessage(), e);
        }
    }

    /**
     * Supprime une photo d'adhérent
     */
    private void supprimerPhoto(String photoUrl) {
        try {
            if (photoUrl != null && !photoUrl.isEmpty()) {
                Path filePath = Paths.get(photoUrl);
                if (Files.exists(filePath)) {
                    Files.delete(filePath);
                }
            }
        } catch (IOException e) {
            // Logger l'erreur mais ne pas bloquer l'opération
            System.err.println("Erreur lors de la suppression de la photo: " + e.getMessage());
        }
    }
}
