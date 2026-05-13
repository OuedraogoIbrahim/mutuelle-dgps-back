package com.example.gestionmutuelles.Gestion_des_Mutuelles.SERVICE_ADMIN;

import com.example.gestionmutuelles.Entity.Service;
import com.example.gestionmutuelles.Enum.StatutMutuelle;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.service.repository.ServiceRepository;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Service pour la gestion des services standards côté admin
 */
@org.springframework.stereotype.Service
public class AdminServiceService {

    private final ServiceRepository serviceRepository;

    public AdminServiceService(ServiceRepository serviceRepository) {
        this.serviceRepository = serviceRepository;
    }

    /**
     * Récupère tous les services standards (uniquement estStandard = true et mutuelleId = null)
     */
    public Page<AdminServiceDTO> getAllServicesStandards(Pageable pageable) {
        return serviceRepository.findAllStandard(pageable)
                .map(this::mapToDTO);
    }

    /**
     * Récupère un service standard par ID
     */
    public AdminServiceDTO getServiceStandard(UUID serviceId) {
        Service service = serviceRepository.findActiveById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service non trouvé"));

        if (!Boolean.TRUE.equals(service.getEstStandard()) || service.getMutuelleId() != null) {
            throw new IllegalStateException("Ce service n'est pas un service standard");
        }

        return mapToDTO(service);
    }

    /**
     * Crée un nouveau service standard
     */
    @Transactional
    public AdminServiceDTO createServiceStandard(AdminServiceDTO createDTO) {
        // Générer automatiquement le code
        String code = genererProchainCode();

        Service service = new Service();
        service.setCode(code);
        service.setLibelle(createDTO.getLibelle());
        service.setDescription(createDTO.getDescription());
        service.setEstStandard(true);
        service.setMutuelleId(null); // Service standard = mutuelleId null
        service.setTypeServiceId(createDTO.getTypeServiceId());
        service.setStatut(createDTO.getStatut() != null ? createDTO.getStatut() : StatutMutuelle.ACTIVE);
        service.setDerniereModification(LocalDateTime.now());

        Service saved = serviceRepository.save(service);
        return mapToDTO(saved);
    }

    /**
     * Met à jour un service standard
     */
    @Transactional
    public AdminServiceDTO updateServiceStandard(UUID serviceId, AdminServiceDTO updateDTO) {
        Service service = serviceRepository.findActiveById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service non trouvé"));

        // Vérifier que c'est bien un service standard
        if (!Boolean.TRUE.equals(service.getEstStandard()) || service.getMutuelleId() != null) {
            throw new IllegalStateException("Seuls les services standards peuvent être modifiés");
        }

        // Le code ne peut PAS être modifié
        service.setLibelle(updateDTO.getLibelle());
        service.setDescription(updateDTO.getDescription());
        service.setTypeServiceId(updateDTO.getTypeServiceId());
        if (updateDTO.getStatut() != null) {
            service.setStatut(updateDTO.getStatut());
        }
        service.setDerniereModification(LocalDateTime.now());

        Service updated = serviceRepository.save(service);
        return mapToDTO(updated);
    }

    /**
     * Supprime définitivement un service standard
     * Vérifie que estStandard = true et mutuelleId = null
     */
    @Transactional
    public void deleteServiceStandard(UUID serviceId) {
        Service service = serviceRepository.findActiveById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service non trouvé"));

        // Vérifications de sécurité
        if (!Boolean.TRUE.equals(service.getEstStandard())) {
            throw new IllegalStateException("Seuls les services standards peuvent être supprimés");
        }

        if (service.getMutuelleId() != null) {
            throw new IllegalStateException("Ce service est lié à une mutuelle et ne peut pas être supprimé");
        }

        // Suppression définitive (pas de soft delete)
        serviceRepository.delete(service);
    }

    /**
     * Convertit une entité Service en AdminServiceDTO
     */    /**
     * Génère le prochain code pour un service standard
     * Format: SYS-001, SYS-002, SYS-003, etc.
     */
    private String genererProchainCode() {
        long count = serviceRepository.countStandardServices();
        int prochainNumero = (int) count + 1;
        return String.format("SYS-%03d", prochainNumero);
    }
    private AdminServiceDTO mapToDTO(Service service) {
        AdminServiceDTO dto = new AdminServiceDTO();
        dto.setId(service.getId());
        dto.setCode(service.getCode());
        dto.setLibelle(service.getLibelle());
        dto.setDescription(service.getDescription());
        dto.setEstStandard(service.getEstStandard());
        dto.setTypeServiceId(service.getTypeServiceId());
        dto.setStatut(service.getStatut());
        dto.setCreatedAt(service.getCreatedAt());
        dto.setUpdatedAt(service.getUpdatedAt());

        // Récupérer le libellé du type de service si disponible
        if (service.getTypeService() != null) {
            dto.setTypeServiceLibelle(service.getTypeService().getLibelle());
        }

        return dto;
    }
}
