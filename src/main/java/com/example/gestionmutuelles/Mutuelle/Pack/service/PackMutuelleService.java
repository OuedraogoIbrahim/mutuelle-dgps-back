package com.example.gestionmutuelles.Mutuelle.Pack.service;

import com.example.gestionmutuelles.Entity.Pack;
import com.example.gestionmutuelles.Enum.StatutMutuelle;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.service.repository.ServiceRepository;
import com.example.gestionmutuelles.Mutuelle.Pack.dto.PackCreateDTO;
import com.example.gestionmutuelles.Mutuelle.Pack.dto.PackDTO;
import com.example.gestionmutuelles.Mutuelle.Pack.dto.PackUpdateDTO;
import com.example.gestionmutuelles.Mutuelle.Pack.repository.PackRepository;
import com.example.gestionmutuelles.Mutuelle.Pack.repository.PackServiceRepository;
import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Service.AuthenticationHelper;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@Transactional
public class PackMutuelleService {

    private final PackRepository packRepository;
    private final PackServiceRepository packServiceRepository;
    private final ServiceRepository serviceRepository;
    private final AuthenticationHelper authHelper;

    public PackMutuelleService(PackRepository packRepository,
            PackServiceRepository packServiceRepository,
            ServiceRepository serviceRepository,
            AuthenticationHelper authHelper) {
        this.packRepository = packRepository;
        this.packServiceRepository = packServiceRepository;
        this.serviceRepository = serviceRepository;
        this.authHelper = authHelper;
    }

    /**
     * Créer un pack avec ses services
     */
    public PackDTO creerPack(PackCreateDTO request) {
        UUID mutuelleId = authHelper.getCurrentUserMutuelleId();
        if (mutuelleId == null) {
            throw new IllegalStateException("L'utilisateur connecté n'est pas associé à une mutuelle");
        }

        // Vérifier si le libellé existe déjà
        if (packRepository.existsByLibelleAndMutuelleId(request.getLibelle(), mutuelleId)) {
            throw new IllegalArgumentException("Un pack avec ce libellé existe déjà");
        }

        // Valider les serviceIds
        if (request.getServiceIds() == null || request.getServiceIds().isEmpty()) {
            throw new IllegalArgumentException("Au moins un service est obligatoire");
        }

        // Créer le pack
        Pack pack = new Pack();
        pack.setLibelle(request.getLibelle());
        pack.setDescription(request.getDescription());
        pack.setPrix(request.getPrix());
        pack.setMutuelleId(mutuelleId);
        pack.setStatut(StatutMutuelle.ACTIVE);

        Pack savedPack = packRepository.save(pack);

        // Créer les liaisons pack-services
        for (UUID serviceId : request.getServiceIds()) {
            // Vérifier que le service existe
            if (!serviceRepository.existsById(serviceId)) {
                throw new IllegalArgumentException("Le service avec l'ID " + serviceId + " n'existe pas");
            }

            // Créer la liaison
            com.example.gestionmutuelles.Entity.PackService packService = new com.example.gestionmutuelles.Entity.PackService();
            packService.setPackId(savedPack.getId());
            packService.setServiceId(serviceId);
            packServiceRepository.save(packService);
        }

        return mapToDTO(savedPack);
    }

    /**
     * Lister les packs d'une mutuelle avec filtre par statut optionnel
     */
    @Transactional(readOnly = true)
    public Page<PackDTO> listerPacks(Pageable pageable, String statut) {
        UUID mutuelleId = authHelper.getCurrentUserMutuelleId();

        Page<Pack> packs;
        if (statut != null && !statut.isEmpty()) {
            // Convertir le String en Enum et filtrer par mutuelle et statut
            try {
                StatutMutuelle statutEnum = StatutMutuelle.valueOf(statut.toUpperCase());
                packs = packRepository.findByMutuelleIdAndStatut(mutuelleId, statutEnum, pageable);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Statut invalide: " + statut + ". Doit être ACTIVE ou INACTIVE");
            }
        } else {
            // Récupérer tous les packs de la mutuelle (sans filtre statut)
            packs = packRepository.findByMutuelleId(mutuelleId, pageable);
        }

        List<PackDTO> packDTOs = packs.getContent().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());

        return new PageImpl<>(packDTOs, pageable, packs.getTotalElements());
    }

    /**
     * Obtenir un pack par ID
     */
    @Transactional(readOnly = true)
    public PackDTO getPack(UUID id) {
        UUID mutuelleId = authHelper.getCurrentUserMutuelleId();

        Pack pack = packRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pack non trouvé"));

        // Vérifier que le pack appartient à la mutuelle
        if (!pack.getMutuelleId().equals(mutuelleId)) {
            throw new IllegalArgumentException("Vous n'avez pas accès à ce pack");
        }

        return mapToDTO(pack);
    }

    /**
     * Modifier un pack et ses services
     */
    public PackDTO modifierPack(UUID id, PackUpdateDTO request) {
        UUID mutuelleId = authHelper.getCurrentUserMutuelleId();

        Pack pack = packRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pack non trouvé"));

        // Vérifier que le pack appartient à la mutuelle
        if (!pack.getMutuelleId().equals(mutuelleId)) {
            throw new IllegalArgumentException("Vous n'avez pas le droit de modifier ce pack");
        }

        // Mettre à jour les informations du pack
        if (request.getLibelle() != null && !request.getLibelle().trim().isEmpty()) {
            // Vérifier si le nouveau libellé n'existe pas déjà (sauf pour le pack actuel)
            if (!request.getLibelle().equals(pack.getLibelle()) &&
                    packRepository.existsByLibelleAndMutuelleId(request.getLibelle(), mutuelleId)) {
                throw new IllegalArgumentException("Un pack avec ce libellé existe déjà");
            }
            pack.setLibelle(request.getLibelle());
        }

        if (request.getDescription() != null) {
            pack.setDescription(request.getDescription());
        }

        if (request.getPrix() != null) {
            pack.setPrix(request.getPrix());
        }

        Pack updatedPack = packRepository.save(pack);

        return mapToDTO(updatedPack);
    }

    /**
     * Toggle le statut d'un pack (ACTIF <-> INACTIF)
     */
    public PackDTO toggleStatutPack(UUID id) {
        UUID mutuelleId = authHelper.getCurrentUserMutuelleId();

        Pack pack = packRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pack non trouvé"));

        if (!pack.getMutuelleId().equals(mutuelleId)) {
            throw new IllegalArgumentException("Vous n'avez pas le droit de modifier ce pack");
        }

        pack.setStatut(pack.getStatut() == StatutMutuelle.ACTIVE
                ? StatutMutuelle.INACTIVE
                : StatutMutuelle.ACTIVE);

        Pack updatedPack = packRepository.save(pack);
        return mapToDTO(updatedPack);
    }

    /**
     * Supprimer un pack
     * Bloque la suppression si des services actifs y sont liés
     */
    public void supprimerPack(UUID id) {
        UUID mutuelleId = authHelper.getCurrentUserMutuelleId();

        Pack pack = packRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pack non trouvé"));

        if (!pack.getMutuelleId().equals(mutuelleId)) {
            throw new IllegalArgumentException("Vous n'avez pas le droit de supprimer ce pack");
        }

        // Vérifier s'il y a des services actifs associés via pack_services
        long servicesCount = packServiceRepository.countByPackId(id);

        if (servicesCount > 0) {
            // Bloquer la suppression et retourner un message clair
            throw new IllegalStateException(
                    String.format(
                            "%d service(s) est/sont lié(s) à ce pack. Veuillez les réassigner avant de pouvoir supprimer ce pack.",
                            servicesCount));
        }

        // Soft delete
        pack.setDeletedAt(LocalDateTime.now());
        packRepository.save(pack);
    }

    // ==================== Méthodes privées ====================

    /**
     * Mapper Pack vers PackDTO
     */
    private PackDTO mapToDTO(Pack pack) {
        PackDTO dto = new PackDTO();
        dto.setId(pack.getId());
        dto.setLibelle(pack.getLibelle());
        dto.setDescription(pack.getDescription());
        dto.setPrix(pack.getPrix());
        dto.setMutuelleId(pack.getMutuelleId());
        dto.setStatut(pack.getStatut());
        dto.setCreatedAt(pack.getCreatedAt());
        dto.setUpdatedAt(pack.getUpdatedAt());

        return dto;
    }
}
