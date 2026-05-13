package com.example.gestionmutuelles.Mutuelle.TypeService.service;

import com.example.gestionmutuelles.Entity.TypeService;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.service.repository.ServiceRepository;
import com.example.gestionmutuelles.Mutuelle.TypeService.dto.TypeServiceCreateDTO;
import com.example.gestionmutuelles.Mutuelle.TypeService.dto.TypeServiceDTO;
import com.example.gestionmutuelles.Mutuelle.TypeService.dto.TypeServiceUpdateDTO;
import com.example.gestionmutuelles.Mutuelle.TypeService.repository.TypeServiceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
public class TypeServiceMutuelleService {

    private final TypeServiceRepository typeServiceRepository;
    private final ServiceRepository serviceRepository;

    public TypeServiceMutuelleService(TypeServiceRepository typeServiceRepository,
            ServiceRepository serviceRepository) {
        this.typeServiceRepository = typeServiceRepository;
        this.serviceRepository = serviceRepository;
    }

    /**
     * Créer un type de service pour une mutuelle
     * Le code est généré automatiquement au format TS-XXX
     */
    public TypeServiceDTO creerTypeService(TypeServiceCreateDTO request, UUID mutuelleId) {
        if (mutuelleId == null) {
            throw new IllegalArgumentException("L'ID de la mutuelle est requis");
        }

        // Générer le code automatiquement
        String code = generateNextCode(mutuelleId);

        TypeService typeService = new TypeService();
        typeService.setCode(code);
        typeService.setLibelle(request.getLibelle());
        typeService.setMutuelleId(mutuelleId);

        typeService = typeServiceRepository.save(typeService);
        return mapToDTO(typeService);
    }

    /**
     * Lister tous les types de service d'une mutuelle
     */
    @Transactional(readOnly = true)
    public Page<TypeServiceDTO> listerTypesServices(UUID mutuelleId, Pageable pageable) {
        if (mutuelleId == null) {
            throw new IllegalArgumentException("L'ID de la mutuelle est requis");
        }

        return typeServiceRepository.findByMutuelleId(mutuelleId, pageable)
                .map(this::mapToDTO);
    }

    /**
     * Consulter un type de service
     */
    @Transactional(readOnly = true)
    public TypeServiceDTO getTypeService(UUID id, UUID mutuelleId) {
        TypeService typeService = typeServiceRepository.findActiveById(id)
                .orElseThrow(() -> new IllegalArgumentException("Type de service non trouvé"));

        // Vérifier que le type de service appartient à la mutuelle
        if (!typeService.getMutuelleId().equals(mutuelleId)) {
            throw new IllegalArgumentException("Vous n'avez pas accès à ce type de service");
        }

        return mapToDTO(typeService);
    }

    /**
     * Modifier un type de service
     */
    public TypeServiceDTO modifierTypeService(UUID id, TypeServiceUpdateDTO request, UUID mutuelleId) {
        TypeService typeService = typeServiceRepository.findActiveById(id)
                .orElseThrow(() -> new IllegalArgumentException("Type de service non trouvé"));

        // Vérifier que le type de service appartient à la mutuelle
        if (!typeService.getMutuelleId().equals(mutuelleId)) {
            throw new IllegalArgumentException("Vous n'avez pas accès à ce type de service");
        }

        typeService.setLibelle(request.getLibelle());
        typeService = typeServiceRepository.save(typeService);

        return mapToDTO(typeService);
    }

    /**
     * Supprimer un type de service
     * Bloque la suppression si des services actifs y sont liés
     */
    public void supprimerTypeService(UUID id, UUID mutuelleId) {
        TypeService typeService = typeServiceRepository.findActiveById(id)
                .orElseThrow(() -> new IllegalArgumentException("Type de service non trouvé"));

        // Vérifier que le type de service appartient à la mutuelle
        if (!typeService.getMutuelleId().equals(mutuelleId)) {
            throw new IllegalArgumentException("Vous n'avez pas accès à ce type de service");
        }

        // Vérifier si le type de service est lié à des services actifs
        long servicesCount = serviceRepository.countByTypeServiceId(id);

        if (servicesCount > 0) {
            // Bloquer la suppression et retourner un message clair
            throw new IllegalStateException(
                    String.format(
                            "%d service(s) est/sont lié(s) à ce type de service. Veuillez les réassigner avant de pouvoir supprimer ce type.",
                            servicesCount));
        }

        // Hard delete : suppression complète
        typeServiceRepository.delete(typeService);
    }

    /**
     * Génère le prochain code disponible pour une mutuelle
     * Format: TS-001, TS-002, TS-003...
     */
    private String generateNextCode(UUID mutuelleId) {
        long count = typeServiceRepository.countByMutuelleId(mutuelleId);

        // Boucle pour trouver un code unique
        String code;
        int attempt = 0;
        do {
            long nextNumber = count + attempt + 1;
            code = String.format("TS-%03d", nextNumber);
            attempt++;
        } while (typeServiceRepository.findByCode(code).isPresent());

        return code;
    }

    /**
     * Mapper TypeService vers TypeServiceDTO
     */
    private TypeServiceDTO mapToDTO(TypeService typeService) {
        return new TypeServiceDTO(
                typeService.getId(),
                typeService.getCode(),
                typeService.getLibelle(),
                typeService.getMutuelleId(),
                typeService.getCreatedAt(),
                typeService.getUpdatedAt());
    }
}
