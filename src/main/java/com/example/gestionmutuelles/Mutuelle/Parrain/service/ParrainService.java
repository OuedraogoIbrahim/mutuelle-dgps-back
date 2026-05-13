package com.example.gestionmutuelles.Mutuelle.Parrain.service;

import com.example.gestionmutuelles.Entity.Adherent;
import com.example.gestionmutuelles.Entity.Mutuelle;
import com.example.gestionmutuelles.Entity.Parrain;
import com.example.gestionmutuelles.Entity.PersonneACharge;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Mutuelle.Adherent.Repository.AdherentRepository;
import com.example.gestionmutuelles.Mutuelle.Parrain.dto.AjouterFilleulDTO;
import com.example.gestionmutuelles.Mutuelle.Parrain.dto.FilleulDTO;
import com.example.gestionmutuelles.Mutuelle.Parrain.dto.ParrainCreateDTO;
import com.example.gestionmutuelles.Mutuelle.Parrain.dto.ParrainDTO;
import com.example.gestionmutuelles.Mutuelle.Parrain.dto.ParrainUpdateDTO;
import com.example.gestionmutuelles.Mutuelle.Parrain.dto.RetirerFilleulsDTO;
import com.example.gestionmutuelles.Mutuelle.Parrain.repository.ParrainRepository;
import com.example.gestionmutuelles.Mutuelle.PersonneACharge.Repository.PersonneAChargeRepository;
import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Repository.SystemeAdhesionRepository;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Service pour gérer les parrains
 */
@Service
@Transactional(readOnly = true)
public class ParrainService {

    private static final Logger logger = LoggerFactory.getLogger(ParrainService.class);

    private final ParrainRepository parrainRepository;
    private final MutuelleRepository mutuelleRepository;
    private final AdherentRepository adherentRepository;
    private final PersonneAChargeRepository personneAChargeRepository;
    private final SystemeAdhesionRepository systemeAdhesionRepository;

    public ParrainService(ParrainRepository parrainRepository,
            MutuelleRepository mutuelleRepository,
            AdherentRepository adherentRepository,
            PersonneAChargeRepository personneAChargeRepository,
            SystemeAdhesionRepository systemeAdhesionRepository) {
        this.parrainRepository = parrainRepository;
        this.mutuelleRepository = mutuelleRepository;
        this.adherentRepository = adherentRepository;
        this.personneAChargeRepository = personneAChargeRepository;
        this.systemeAdhesionRepository = systemeAdhesionRepository;
    }

    /**
     * Récupère tous les parrains d'une mutuelle (non supprimés)
     */
    public Page<ParrainDTO> getParrains(UUID mutuelleId, Pageable pageable) {
        return parrainRepository.findByMutuelleIdAndDeletedAtIsNull(mutuelleId, pageable)
                .map(this::mapToDTO);
    }

    /**
     * Récupère un parrain par ID
     */
    public ParrainDTO getParrain(UUID mutuelleId, UUID parrainId) {
        Parrain parrain = parrainRepository.findByIdAndMutuelleIdAndDeletedAtIsNull(parrainId, mutuelleId)
                .orElseThrow(() -> new ResourceNotFoundException("Parrain non trouvé"));
        return mapToDTO(parrain);
    }

    /**
     * Crée un nouveau parrain
     */
    @Transactional
    public ParrainDTO createParrain(UUID mutuelleId, ParrainCreateDTO createDTO) {
        Mutuelle mutuelle = mutuelleRepository.findById(mutuelleId)
                .orElseThrow(() -> new ResourceNotFoundException("Mutuelle non trouvée"));

        Parrain parrain = new Parrain();
        parrain.setMatricule(generateMatricule(mutuelleId));
        parrain.setNom(createDTO.getNom());
        parrain.setTelephone(createDTO.getTelephone());
        parrain.setEmail(createDTO.getEmail());
        parrain.setAdresse(createDTO.getAdresse());
        parrain.setMutuelle(mutuelle);

        Parrain saved = parrainRepository.save(parrain);
        return mapToDTO(saved);
    }

    /**
     * Met à jour un parrain
     */
    @Transactional
    public ParrainDTO updateParrain(UUID mutuelleId, UUID parrainId, ParrainUpdateDTO updateDTO) {
        Parrain parrain = parrainRepository.findByIdAndMutuelleIdAndDeletedAtIsNull(parrainId, mutuelleId)
                .orElseThrow(() -> new ResourceNotFoundException("Parrain non trouvé"));

        parrain.setNom(updateDTO.getNom());
        parrain.setTelephone(updateDTO.getTelephone());
        parrain.setEmail(updateDTO.getEmail());
        parrain.setAdresse(updateDTO.getAdresse());

        Parrain updated = parrainRepository.save(parrain);
        return mapToDTO(updated);
    }

    /**
     * Supprime un parrain (soft delete)
     */
    @Transactional
    public void deleteParrain(UUID mutuelleId, UUID parrainId) {
        Parrain parrain = parrainRepository.findByIdAndMutuelleIdAndDeletedAtIsNull(parrainId, mutuelleId)
                .orElseThrow(() -> new ResourceNotFoundException("Parrain non trouvé"));

        parrain.setDeletedAt(LocalDateTime.now());
        parrainRepository.save(parrain);
    }

    /**
     * Ajoute un filleul (adhérent ou personne à charge) à un parrain
     */
    @Transactional
    public void ajouterFilleul(UUID mutuelleId, UUID parrainId, AjouterFilleulDTO dto) {
        logger.info(">>> [ParrainService] ajouterFilleul - MutuelleId: {}, ParrainId: {}, Type: {}, FilleulId: {}",
                mutuelleId, parrainId, dto.getType(), dto.getFilleulId());

        // Vérifier que le parrain existe et appartient à la mutuelle
        Parrain parrain = parrainRepository.findByIdAndMutuelleIdAndDeletedAtIsNull(parrainId, mutuelleId)
                .orElseThrow(() -> {
                    logger.error(">>> [ParrainService] Parrain non trouvé - ParrainId: {}, MutuelleId: {}", parrainId,
                            mutuelleId);
                    return new ResourceNotFoundException("Parrain non trouvé");
                });

        logger.info(">>> [ParrainService] Parrain trouvé: {} (Matricule: {})", parrain.getNom(),
                parrain.getMatricule());

        if (dto.getType() == AjouterFilleulDTO.TypeFilleul.ADHERENT) {
            logger.info(">>> [ParrainService] Type ADHERENT - Recherche de l'adhérent ID: {}", dto.getFilleulId());

            // Ajouter un adhérent comme filleul
            Adherent adherent = adherentRepository.findById(dto.getFilleulId())
                    .orElseThrow(() -> {
                        logger.error(">>> [ParrainService] Adhérent non trouvé - ID: {}", dto.getFilleulId());
                        return new ResourceNotFoundException("Adhérent non trouvé");
                    });

            logger.info(">>> [ParrainService] Adhérent trouvé: {} {} (Matricule: {})",
                    adherent.getNom(), adherent.getPrenom(), adherent.getMatricule());
            logger.info(">>> [ParrainService] Localité de l'adhérent - MutuelleId: {}",
                    adherent.getLocalite().getMutuelleId());

            // Vérifier que l'adhérent appartient à la même mutuelle
            if (!adherent.getLocalite().getMutuelleId().equals(mutuelleId)) {
                logger.error(
                        ">>> [ParrainService] Adhérent n'appartient pas à la mutuelle - Adhérent MutuelleId: {}, Attendu: {}",
                        adherent.getLocalite().getMutuelleId(), mutuelleId);
                throw new IllegalArgumentException("L'adhérent n'appartient pas à cette mutuelle");
            }

            // Vérifier que l'adhérent n'a pas déjà un parrain
            if (adherent.getParrain() != null) {
                logger.error(">>> [ParrainService] Adhérent a déjà un parrain - Parrain actuel: {}",
                        adherent.getParrain().getMatricule());
                throw new IllegalArgumentException("Cet adhérent a déjà un parrain");
            }

            adherent.setParrain(parrain);
            adherentRepository.save(adherent);
            logger.info(">>> [ParrainService] Adhérent lié au parrain avec succès");

        } else if (dto.getType() == AjouterFilleulDTO.TypeFilleul.PERSONNE_A_CHARGE) {
            logger.info(">>> [ParrainService] Type PERSONNE_A_CHARGE - Recherche de la personne ID: {}",
                    dto.getFilleulId());

            // Ajouter une personne à charge comme filleul
            PersonneACharge personne = personneAChargeRepository.findById(dto.getFilleulId())
                    .orElseThrow(() -> {
                        logger.error(">>> [ParrainService] Personne à charge non trouvée - ID: {}", dto.getFilleulId());
                        return new ResourceNotFoundException("Personne à charge non trouvée");
                    });

            logger.info(">>> [ParrainService] Personne à charge trouvée: {} {}",
                    personne.getNom(), personne.getPrenom());
            logger.info(">>> [ParrainService] Adhérent de la personne - MutuelleId: {}",
                    personne.getAdherent().getLocalite().getMutuelleId());

            // Vérifier que la personne appartient à la même mutuelle via son adhérent
            if (!personne.getAdherent().getLocalite().getMutuelleId().equals(mutuelleId)) {
                logger.error(
                        ">>> [ParrainService] Personne n'appartient pas à la mutuelle - Personne MutuelleId: {}, Attendu: {}",
                        personne.getAdherent().getLocalite().getMutuelleId(), mutuelleId);
                throw new IllegalArgumentException("Cette personne à charge n'appartient pas à cette mutuelle");
            }

            // Vérifier que la personne n'a pas déjà un parrain
            if (personne.getParrain() != null) {
                logger.error(">>> [ParrainService] Personne a déjà un parrain - Parrain actuel: {}",
                        personne.getParrain().getMatricule());
                throw new IllegalArgumentException("Cette personne à charge a déjà un parrain");
            }

            personne.setParrain(parrain);
            personneAChargeRepository.save(personne);
            logger.info(">>> [ParrainService] Personne à charge liée au parrain avec succès");

        } else {
            logger.error(">>> [ParrainService] Type de filleul invalide: {}", dto.getType());
            throw new IllegalArgumentException("Type de filleul invalide");
        }

        logger.info(">>> [ParrainService] ajouterFilleul - Terminé avec succès");
    }

    /**
     * Retire un ou plusieurs filleuls d'un parrain
     */
    @Transactional
    public void retirerFilleuls(UUID mutuelleId, UUID parrainId, RetirerFilleulsDTO dto) {
        logger.info(">>> [ParrainService] retirerFilleuls - MutuelleId: {}, ParrainId: {}, Nombre de filleuls: {}",
                mutuelleId, parrainId, dto.getFilleuls().size());

        // Vérifier que le parrain existe et appartient à la mutuelle
        Parrain parrain = parrainRepository.findByIdAndMutuelleIdAndDeletedAtIsNull(parrainId, mutuelleId)
                .orElseThrow(() -> {
                    logger.error(">>> [ParrainService] Parrain non trouvé - ID: {}, MutuelleId: {}", parrainId,
                            mutuelleId);
                    return new ResourceNotFoundException("Parrain non trouvé");
                });

        logger.info(">>> [ParrainService] Parrain trouvé: {} (Matricule: {})", parrain.getNom(),
                parrain.getMatricule());

        // Parcourir tous les filleuls à retirer
        for (RetirerFilleulsDTO.FilleulARetirer filleul : dto.getFilleuls()) {
            logger.info(">>> [ParrainService] Traitement filleul - Type: {}, ID: {}", filleul.getType(),
                    filleul.getFilleulId());

            if (filleul.getType() == RetirerFilleulsDTO.TypeFilleul.ADHERENT) {
                // Retirer un adhérent
                Adherent adherent = adherentRepository.findById(filleul.getFilleulId())
                        .orElseThrow(() -> {
                            logger.error(">>> [ParrainService] Adhérent non trouvé - ID: {}", filleul.getFilleulId());
                            return new ResourceNotFoundException("Adhérent non trouvé");
                        });

                logger.info(">>> [ParrainService] Adhérent trouvé: {} {} (Matricule: {})",
                        adherent.getNom(), adherent.getPrenom(), adherent.getMatricule());

                // Vérifier que l'adhérent appartient bien à ce parrain
                if (adherent.getParrain() == null || !adherent.getParrain().getId().equals(parrainId)) {
                    logger.error(">>> [ParrainService] L'adhérent n'appartient pas à ce parrain - Parrain actuel: {}",
                            adherent.getParrain() != null ? adherent.getParrain().getMatricule() : "aucun");
                    throw new IllegalArgumentException("Cet adhérent n'appartient pas à ce parrain");
                }

                // Retirer le parrain
                adherent.setParrain(null);
                adherentRepository.save(adherent);
                logger.info(">>> [ParrainService] Adhérent retiré du parrain avec succès");

            } else if (filleul.getType() == RetirerFilleulsDTO.TypeFilleul.PERSONNE_A_CHARGE) {
                // Retirer une personne à charge
                PersonneACharge personne = personneAChargeRepository.findById(filleul.getFilleulId())
                        .orElseThrow(() -> {
                            logger.error(">>> [ParrainService] Personne à charge non trouvée - ID: {}",
                                    filleul.getFilleulId());
                            return new ResourceNotFoundException("Personne à charge non trouvée");
                        });

                logger.info(">>> [ParrainService] Personne à charge trouvée: {} {}",
                        personne.getNom(), personne.getPrenom());

                // Vérifier que la personne appartient bien à ce parrain
                if (personne.getParrain() == null || !personne.getParrain().getId().equals(parrainId)) {
                    logger.error(">>> [ParrainService] La personne n'appartient pas à ce parrain - Parrain actuel: {}",
                            personne.getParrain() != null ? personne.getParrain().getMatricule() : "aucun");
                    throw new IllegalArgumentException("Cette personne à charge n'appartient pas à ce parrain");
                }

                // Retirer le parrain
                personne.setParrain(null);
                personneAChargeRepository.save(personne);
                logger.info(">>> [ParrainService] Personne à charge retirée du parrain avec succès");

            } else {
                logger.error(">>> [ParrainService] Type de filleul invalide: {}", filleul.getType());
                throw new IllegalArgumentException("Type de filleul invalide");
            }
        }

        logger.info(">>> [ParrainService] retirerFilleuls - Terminé avec succès - {} filleuls retirés",
                dto.getFilleuls().size());
    }

    /**
     * Génère un matricule unique pour un parrain (PAR-001, PAR-002, etc.)
     */
    private String generateMatricule(UUID mutuelleId) {
        long count = parrainRepository.countByMutuelleId(mutuelleId);
        String matricule;
        int numero = (int) count + 1;

        do {
            matricule = String.format("PAR-%03d", numero);
            numero++;
        } while (parrainRepository.existsByMatricule(matricule));

        return matricule;
    }

    /**
     * Convertit une entité Parrain en DTO
     */
    private ParrainDTO mapToDTO(Parrain parrain) {
        ParrainDTO dto = new ParrainDTO();
        dto.setId(parrain.getId());
        dto.setMatricule(parrain.getMatricule());
        dto.setNom(parrain.getNom());
        dto.setTelephone(parrain.getTelephone());
        dto.setEmail(parrain.getEmail());
        dto.setAdresse(parrain.getAdresse());
        dto.setMutuelleId(parrain.getMutuelle().getId());
        dto.setMutuelleNom(parrain.getMutuelle().getNom());
        dto.setDeletedAt(parrain.getDeletedAt());
        dto.setCreatedAt(parrain.getCreatedAt());
        dto.setUpdatedAt(parrain.getUpdatedAt());

        // Charger les filleuls (adhérents et personnes à charge)
        List<FilleulDTO> filleuls = new ArrayList<>();

        // Ajouter les adhérents filleuls
        if (parrain.getAdherents() != null) {
            for (Adherent adherent : parrain.getAdherents()) {
                FilleulDTO filleulDTO = new FilleulDTO();
                filleulDTO.setId(adherent.getId());
                filleulDTO.setMatricule(adherent.getMatricule());
                filleulDTO.setNom(adherent.getNom());
                filleulDTO.setPrenom(adherent.getPrenom());
                filleulDTO.setTelephone(adherent.getTelephone());
                filleulDTO.setType("ADHERENT");
                filleulDTO.setSystemeAdhesionId(adherent.getSystemeAdhesionId());

                // Récupérer le nom du système d'adhésion
                if (adherent.getSystemeAdhesionId() != null) {
                    systemeAdhesionRepository.findById(adherent.getSystemeAdhesionId())
                            .ifPresent(systeme -> filleulDTO.setSystemeAdhesionNom(systeme.getLibelle()));
                }

                filleuls.add(filleulDTO);
            }
        }

        // Ajouter les personnes à charge filleuls
        if (parrain.getPersonnesACharge() != null) {
            for (PersonneACharge personne : parrain.getPersonnesACharge()) {
                FilleulDTO filleulDTO = new FilleulDTO();
                filleulDTO.setId(personne.getId());
                filleulDTO.setNom(personne.getNom());
                filleulDTO.setPrenom(personne.getPrenom());
                filleulDTO.setTelephone(personne.getTelephone());
                filleulDTO.setType("PERSONNE_A_CHARGE");

                // Ajouter les infos de l'adhérent principal
                if (personne.getAdherent() != null) {
                    filleulDTO.setAdherentPrincipalMatricule(personne.getAdherent().getMatricule());
                    filleulDTO.setAdherentPrincipalNom(
                            personne.getAdherent().getNom() + " " + personne.getAdherent().getPrenom());

                    // Récupérer le système d'adhésion de l'adhérent principal
                    filleulDTO.setSystemeAdhesionId(personne.getAdherent().getSystemeAdhesionId());
                    if (personne.getAdherent().getSystemeAdhesionId() != null) {
                        systemeAdhesionRepository.findById(personne.getAdherent().getSystemeAdhesionId())
                                .ifPresent(systeme -> filleulDTO.setSystemeAdhesionNom(systeme.getLibelle()));
                    }
                }

                filleuls.add(filleulDTO);
            }
        }

        dto.setFilleuls(filleuls);
        return dto;
    }
}
