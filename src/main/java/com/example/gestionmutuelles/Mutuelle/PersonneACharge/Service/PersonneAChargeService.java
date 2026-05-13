package com.example.gestionmutuelles.Mutuelle.PersonneACharge.Service;

import com.example.gestionmutuelles.Entity.Adherent;
import com.example.gestionmutuelles.Entity.Localite;
import com.example.gestionmutuelles.Entity.PersonneACharge;
import com.example.gestionmutuelles.Entity.SystemeAdhesion;
import com.example.gestionmutuelles.Mutuelle.Adherent.Repository.AdherentRepository;
import com.example.gestionmutuelles.Mutuelle.Localite.Repository.LocaliteRepository;
import com.example.gestionmutuelles.Mutuelle.PersonneACharge.DTO.PersonneAChargeCreateDTO;
import com.example.gestionmutuelles.Mutuelle.PersonneACharge.DTO.PersonneAChargeDTO;
import com.example.gestionmutuelles.Mutuelle.PersonneACharge.DTO.PersonneAChargeUpdateDTO;
import com.example.gestionmutuelles.Mutuelle.PersonneACharge.Repository.PersonneAChargeRepository;
import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Repository.SystemeAdhesionRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.Repository.CotisationRepository;
import com.example.gestionmutuelles.Entity.Cotisation;
import java.time.LocalDate;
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
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PersonneAChargeService {

    private final PersonneAChargeRepository personneAChargeRepository;
    private final AdherentRepository adherentRepository;
    private final LocaliteRepository localiteRepository;
    private final SystemeAdhesionRepository systemeAdhesionRepository;
    private final CotisationRepository cotisationRepository;

    @Value("${file.storage.personnes-a-charge-dir}")
    private String uploadDir;

    public PersonneAChargeService(PersonneAChargeRepository personneAChargeRepository,
            AdherentRepository adherentRepository,
            LocaliteRepository localiteRepository,
            SystemeAdhesionRepository systemeAdhesionRepository,
            CotisationRepository cotisationRepository) {
        this.personneAChargeRepository = personneAChargeRepository;
        this.adherentRepository = adherentRepository;
        this.localiteRepository = localiteRepository;
        this.systemeAdhesionRepository = systemeAdhesionRepository;
        this.cotisationRepository = cotisationRepository;
    }

    /**
     * Créer une personne à charge
     */
    @Transactional
    public PersonneAChargeDTO creerPersonneACharge(PersonneAChargeCreateDTO dto, MultipartFile photo, UUID mutuelleId) {
        // Vérifier que l'adhérent existe et appartient à la mutuelle
        Adherent adherent = adherentRepository.findActiveById(dto.getAdherentId())
                .orElseThrow(
                        () -> new IllegalArgumentException("Adhérent non trouvé avec l'ID : " + dto.getAdherentId()));

        if (!adherent.getLocalite().getMutuelleId().equals(mutuelleId)) {
            throw new IllegalArgumentException("Cet adhérent n'appartient pas à votre mutuelle");
        }

        // Vérifier la localité si fournie
        Localite localite = null;
        if (dto.getLocaliteId() != null) {
            localite = localiteRepository.findById(dto.getLocaliteId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Localité non trouvée avec l'ID : " + dto.getLocaliteId()));

            if (!localite.getMutuelleId().equals(mutuelleId)) {
                throw new IllegalArgumentException("La localité ne fait pas partie de cette mutuelle");
            }
        }

        // Créer la personne à charge
        PersonneACharge personne = new PersonneACharge();
        personne.setAdherent(adherent);
        personne.setMatricule(genererMatricule(mutuelleId));
        personne.setNom(dto.getNom());
        personne.setPrenom(dto.getPrenom());
        personne.setSexe(dto.getSexe());
        personne.setVillageLocalite(localite);
        personne.setSituationMatrimoniale(dto.getSituationMatrimoniale());
        personne.setLieuNaissance(dto.getLieuNaissance());
        personne.setDateNaissance(dto.getDateNaissance());
        personne.setAdresse(dto.getAdresse());
        personne.setTelephone(dto.getTelephone());
        personne.setEmail(dto.getEmail());
        personne.setFonction(dto.getFonction());
        personne.setLienParente(dto.getLienParente());
        personne.setDateAdhesion(dto.getDateAdhesion());
        personne.setStatut("ACTIF");

        // Sauvegarder d'abord pour obtenir l'ID
        personne = personneAChargeRepository.save(personne);

        // Gérer l'upload de la photo (obligatoire)
        if (photo == null || photo.isEmpty()) {
            throw new IllegalArgumentException("La photo est obligatoire");
        }
        String photoUrl = sauvegarderPhoto(photo, personne.getId());
        personne.setPhotoUrl(photoUrl);
        personne = personneAChargeRepository.save(personne);

        return toDTO(personne);
    }

    /**
     * Lister toutes les personnes à charge de la mutuelle (actives uniquement) avec
     * filtres optionnels
     */
    @Transactional(readOnly = true)
    public Page<PersonneAChargeDTO> listerPersonnesACharge(
            UUID mutuelleId,
            UUID adherentId,
            String statut,
            String nom,
            String prenom,
            Pageable pageable) {

        return personneAChargeRepository.findAllActivesByMutuelleIdWithFilters(
                mutuelleId, adherentId, statut, nom, prenom, pageable)
                .map(this::toDTO);
    }

    /**
     * Récupérer une personne à charge par ID
     */
    @Transactional(readOnly = true)
    public PersonneAChargeDTO getPersonneAChargeById(UUID id, UUID mutuelleId) {
        PersonneACharge personne = personneAChargeRepository.findActiveById(id)
                .orElseThrow(() -> new IllegalArgumentException("Personne à charge non trouvée avec l'ID : " + id));

        // Vérifier que la personne appartient à un adhérent de la mutuelle
        if (!personne.getAdherent().getLocalite().getMutuelleId().equals(mutuelleId)) {
            throw new IllegalArgumentException("Cette personne à charge n'appartient pas à votre mutuelle");
        }

        return toDTO(personne);
    }

    /**
     * Mettre à jour une personne à charge
     */
    @Transactional
    public PersonneAChargeDTO mettreAJourPersonneACharge(UUID id, PersonneAChargeUpdateDTO dto, MultipartFile photo,
            UUID mutuelleId) {
        PersonneACharge personne = personneAChargeRepository.findActiveById(id)
                .orElseThrow(() -> new IllegalArgumentException("Personne à charge non trouvée avec l'ID : " + id));

        // Vérifier que la personne appartient à un adhérent de la mutuelle
        if (!personne.getAdherent().getLocalite().getMutuelleId().equals(mutuelleId)) {
            throw new IllegalArgumentException("Cette personne à charge n'appartient pas à votre mutuelle");
        }

        // Vérifier la localité si fournie
        if (dto.getLocaliteId() != null) {
            Localite localite = localiteRepository.findById(dto.getLocaliteId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Localité non trouvée avec l'ID : " + dto.getLocaliteId()));

            if (!localite.getMutuelleId().equals(mutuelleId)) {
                throw new IllegalArgumentException("La localité ne fait pas partie de cette mutuelle");
            }
            personne.setVillageLocalite(localite);
        } else {
            personne.setVillageLocalite(null);
        }

        // Mettre à jour les champs
        personne.setNom(dto.getNom());
        personne.setPrenom(dto.getPrenom());
        personne.setSexe(dto.getSexe());
        personne.setSituationMatrimoniale(dto.getSituationMatrimoniale());
        personne.setLieuNaissance(dto.getLieuNaissance());
        personne.setDateNaissance(dto.getDateNaissance());
        personne.setAdresse(dto.getAdresse());
        personne.setTelephone(dto.getTelephone());
        personne.setEmail(dto.getEmail());
        personne.setFonction(dto.getFonction());
        personne.setLienParente(dto.getLienParente());
        personne.setDateAdhesion(dto.getDateAdhesion());

        // Gérer la mise à jour de la photo (optionnelle)
        if (photo != null && !photo.isEmpty()) {
            // Supprimer l'ancienne photo si elle existe
            if (personne.getPhotoUrl() != null) {
                supprimerPhoto(personne.getPhotoUrl());
            }
            // Sauvegarder la nouvelle photo
            String photoUrl = sauvegarderPhoto(photo, personne.getId());
            personne.setPhotoUrl(photoUrl);
        }

        personne = personneAChargeRepository.save(personne);

        return toDTO(personne);
    }

    /**
     * Supprimer une personne à charge (soft delete)
     */
    @Transactional
    public void supprimerPersonneACharge(UUID id, UUID mutuelleId) {
        PersonneACharge personne = personneAChargeRepository.findActiveById(id)
                .orElseThrow(() -> new IllegalArgumentException("Personne à charge non trouvée avec l'ID : " + id));

        // Vérifier que la personne appartient à un adhérent de la mutuelle
        if (!personne.getAdherent().getLocalite().getMutuelleId().equals(mutuelleId)) {
            throw new IllegalArgumentException("Cette personne à charge n'appartient pas à votre mutuelle");
        }

        // Soft delete
        personne.setDeletedAt(LocalDateTime.now());
        personneAChargeRepository.save(personne);
    }

    /**
     * Toggle le statut (ACTIF <-> INACTIF)
     */
    @Transactional
    public PersonneAChargeDTO toggleStatut(UUID id, UUID mutuelleId) {
        PersonneACharge personne = personneAChargeRepository.findActiveById(id)
                .orElseThrow(() -> new IllegalArgumentException("Personne à charge non trouvée avec l'ID : " + id));

        // Vérifier que la personne appartient à un adhérent de la mutuelle
        if (!personne.getAdherent().getLocalite().getMutuelleId().equals(mutuelleId)) {
            throw new IllegalArgumentException("Cette personne à charge n'appartient pas à votre mutuelle");
        }

        // Toggle statut
        if ("ACTIF".equals(personne.getStatut())) {
            personne.setStatut("INACTIF");
        } else {
            personne.setStatut("ACTIF");
        }

        personne = personneAChargeRepository.save(personne);

        return toDTO(personne);
    }

    /**
     * Convertir une entité en DTO
     */
    private PersonneAChargeDTO toDTO(PersonneACharge personne) {
        PersonneAChargeDTO dto = new PersonneAChargeDTO();
        dto.setId(personne.getId());
        dto.setMatricule(personne.getMatricule());
        dto.setAdherentId(personne.getAdherent().getId());
        dto.setAdherentNom(personne.getAdherent().getNom());
        dto.setAdherentPrenom(personne.getAdherent().getPrenom());
        dto.setAdherentMatricule(personne.getAdherent().getMatricule());
        dto.setNom(personne.getNom());
        dto.setPrenom(personne.getPrenom());
        dto.setSexe(personne.getSexe());

        if (personne.getVillageLocalite() != null) {
            dto.setLocaliteId(personne.getVillageLocalite().getId());
            dto.setLocaliteNom(personne.getVillageLocalite().getNom());
        }

        dto.setSituationMatrimoniale(personne.getSituationMatrimoniale());
        dto.setLieuNaissance(personne.getLieuNaissance());
        dto.setDateNaissance(personne.getDateNaissance());
        dto.setAdresse(personne.getAdresse());
        dto.setTelephone(personne.getTelephone());
        dto.setEmail(personne.getEmail());
        dto.setFonction(personne.getFonction());
        dto.setPhotoUrl(personne.getPhotoUrl());
        dto.setLienParente(personne.getLienParente());
        dto.setDateAdhesion(personne.getDateAdhesion());

        // Récupérer le système d'adhésion depuis l'adhérent
        if (personne.getAdherent() != null && personne.getAdherent().getSystemeAdhesionId() != null) {
            dto.setSystemeAdhesionId(personne.getAdherent().getSystemeAdhesionId());
            systemeAdhesionRepository.findById(personne.getAdherent().getSystemeAdhesionId())
                    .ifPresent(systeme -> dto.setSystemeAdhesionNom(systeme.getLibelle()));
        }

        dto.setStatut(personne.getStatut());
        dto.setCreatedAt(personne.getCreatedAt());
        dto.setUpdatedAt(personne.getUpdatedAt());

        if (personne.getParrain() != null) {
            dto.setParrainId(personne.getParrain().getId());
            dto.setParrainMatricule(personne.getParrain().getMatricule());
            dto.setParrainNom(personne.getParrain().getNom());
        }

        // Ajouter le statut de cotisation de la personne à charge
        Integer annee = java.time.Year.now().getValue();
        java.util.Optional<Cotisation> cotisation = cotisationRepository
                .findByPersonneAChargeAndAnnee(personne.getId(), annee);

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
     * Générer un matricule auto-incrémenté pour une personne à charge
     * Partage le même compteur que les adhérents
     */
    private String genererMatricule(UUID mutuelleId) {
        // Obtenir l'année courante
        int annee = java.time.Year.now().getValue();
        String yearPrefix = annee + "BFA%";

        // Chercher le dernier matricule de l'année en cours (parmi Adherent et
        // PersonneACharge)
        String dernierMatricule = personneAChargeRepository.findLastMatriculeByYearShared(yearPrefix).orElse(null);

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
     * Sauvegarder la photo d'une personne à charge
     */
    private String sauvegarderPhoto(MultipartFile photo, UUID personneId) {
        try {
            // Créer le répertoire s'il n'existe pas
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Obtenir l'extension du fichier
            String originalFilename = photo.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".")
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : "";

            // Générer le nom du fichier: id.extension
            String filename = personneId + extension;
            Path filePath = uploadPath.resolve(filename);

            // Copier le fichier
            Files.copy(photo.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            return uploadDir + "/" + filename;
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la sauvegarde de la photo: " + e.getMessage(), e);
        }
    }

    /**
     * Supprimer une photo
     */
    private void supprimerPhoto(String photoUrl) {
        try {
            Path photoPath = Paths.get(photoUrl);
            Files.deleteIfExists(photoPath);
        } catch (IOException e) {
            // Log l'erreur mais ne pas bloquer l'opération
            System.err.println("Erreur lors de la suppression de la photo: " + e.getMessage());
        }
    }
}
