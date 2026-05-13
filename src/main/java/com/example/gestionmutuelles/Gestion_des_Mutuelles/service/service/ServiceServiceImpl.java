package com.example.gestionmutuelles.Gestion_des_Mutuelles.service.service;

import com.example.gestionmutuelles.Entity.Service;
import com.example.gestionmutuelles.Entity.TypeService;
import com.example.gestionmutuelles.Enum.StatutMutuelle;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.service.dto.ServiceCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.service.dto.ServiceUpdateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.service.dto.ServiceResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.service.repository.ServiceRepository;
import com.example.gestionmutuelles.Mutuelle.TypeService.repository.TypeServiceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@org.springframework.stereotype.Service
@Transactional
public class ServiceServiceImpl implements ServiceService {

    private final ServiceRepository serviceRepository;
    private final TypeServiceRepository typeServiceRepository;

    public ServiceServiceImpl(ServiceRepository serviceRepository, TypeServiceRepository typeServiceRepository) {
        this.serviceRepository = serviceRepository;
        this.typeServiceRepository = typeServiceRepository;
    }

    public ServiceResponse creerService(ServiceCreateRequest request, UUID mutuelleId, boolean isAdmin) {
        // Déterminer si c'est un service standard ou mutuelle
        boolean estStandard = isAdmin && (request.getEstStandard() != null ? request.getEstStandard() : false);

        // Générer le code automatiquement
        String code = generateNextCode(estStandard, mutuelleId);

        Service service = new Service();
        service.setCode(code);
        service.setLibelle(request.getLibelle());
        service.setDescription(request.getDescription());
        service.setEstStandard(estStandard);
        service.setMutuelleId(estStandard ? null : mutuelleId);
        service.setTypeServiceId(request.getTypeServiceId());
        service.setStatut(StatutMutuelle.ACTIVE);
        service.setDerniereModification(LocalDateTime.now());

        service = serviceRepository.save(service);
        return mapToResponse(service);
    }

    /**
     * Génère le prochain code disponible
     * Format: SYS-XXX pour les services standards (SYS-001, SYS-002...)
     * PRE-XXX pour les services personnalisés par mutuelle (PRE-001, PRE-002...)
     */
    private String generateNextCode(boolean estStandard, UUID mutuelleId) {
        String prefix = estStandard ? "SYS" : "PRE";
        long count;

        if (estStandard) {
            count = serviceRepository.countStandardServices();
        } else {
            count = mutuelleId != null ? serviceRepository.countMutuelleServices(mutuelleId) : 0;
        }

        // Boucle pour trouver un code unique
        String code;
        int attempt = 0;
        do {
            long nextNumber = count + attempt + 1;
            code = String.format("%s-%03d", prefix, nextNumber);
            attempt++;
        } while (serviceRepository.findByCode(code).isPresent());

        return code;
    }

    public ServiceResponse modifierService(UUID id, ServiceUpdateRequest request, UUID mutuelleId, boolean isAdmin) {
        Service service = serviceRepository.findActiveById(id)
                .orElseThrow(() -> new IllegalArgumentException("Service non trouvé"));

        if (!canModifyService(service, mutuelleId, isAdmin)) {
            throw new IllegalArgumentException("Vous n'avez pas les permissions pour modifier ce service");
        }

        if (request.getLibelle() != null && !request.getLibelle().trim().isEmpty()) {
            service.setLibelle(request.getLibelle());
        }
        if (request.getDescription() != null) {
            service.setDescription(request.getDescription());
        }
        if (request.getTypeServiceId() != null) {
            service.setTypeServiceId(request.getTypeServiceId());
        }

        service.setDerniereModification(LocalDateTime.now());
        service = serviceRepository.save(service);
        return mapToResponse(service);
    }

    public ServiceResponse toggleStatutService(UUID id, UUID mutuelleId, boolean isAdmin) {
        Service service = serviceRepository.findActiveById(id)
                .orElseThrow(() -> new IllegalArgumentException("Service non trouvé"));

        if (!canModifyService(service, mutuelleId, isAdmin)) {
            throw new IllegalArgumentException("Vous n'avez pas les permissions pour modifier ce service");
        }

        service.setStatut(
                service.getStatut() == StatutMutuelle.ACTIVE ? StatutMutuelle.INACTIVE : StatutMutuelle.ACTIVE);
        service.setDerniereModification(LocalDateTime.now());
        service = serviceRepository.save(service);
        return mapToResponse(service);
    }

    @Transactional(readOnly = true)
    public ServiceResponse getService(UUID id) {
        Service service = serviceRepository.findActiveById(id)
                .orElseThrow(() -> new IllegalArgumentException("Service non trouvé"));
        return mapToResponse(service);
    }

    @Transactional(readOnly = true)
    public Page<ServiceResponse> listerServices(Pageable pageable, UUID mutuelleId, boolean isAdmin) {
        if (isAdmin) {
            return serviceRepository.findAllActive(pageable).map(this::mapToResponse);
        } else if (mutuelleId != null) {
            // Les mutuelles voient uniquement LEURS services personnalisés (pas les
            // standards)
            return serviceRepository.findByMutuelle(mutuelleId, pageable).map(this::mapToResponse);
        } else {
            return serviceRepository.findAllStandard(pageable).map(this::mapToResponse);
        }
    }

    @Transactional(readOnly = true)
    public Page<ServiceResponse> listerServicesStandards(Pageable pageable) {
        return serviceRepository.findAllStandard(pageable).map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<ServiceResponse> listerServicesMutuelle(UUID mutuelleId, Pageable pageable) {
        if (mutuelleId == null) {
            throw new IllegalArgumentException("L'ID de la mutuelle est obligatoire");
        }
        return serviceRepository.findByMutuelle(mutuelleId, pageable).map(this::mapToResponse);
    }

    public void supprimerService(UUID id, UUID mutuelleId, boolean isAdmin) {
        Service service = serviceRepository.findActiveById(id)
                .orElseThrow(() -> new IllegalArgumentException("Service non trouvé"));

        if (!canModifyService(service, mutuelleId, isAdmin)) {
            throw new IllegalArgumentException("Vous n'avez pas les permissions pour supprimer ce service");
        }

        service.setDeletedAt(LocalDateTime.now());
        serviceRepository.save(service);
    }

    private boolean canModifyService(Service service, UUID mutuelleId, boolean isAdmin) {
        if (isAdmin) {
            return service.getEstStandard();
        } else {
            return !service.getEstStandard() && service.getMutuelleId() != null
                    && service.getMutuelleId().equals(mutuelleId);
        }
    }

    private ServiceResponse mapToResponse(Service service) {
        ServiceResponse response = new ServiceResponse();
        response.setId(service.getId().toString());
        response.setCode(service.getCode());
        response.setLibelle(service.getLibelle());
        response.setDescription(service.getDescription());
        response.setEstStandard(service.getEstStandard());
        response.setMutuelleId(service.getMutuelleId());

        // Charger les informations du TypeService depuis la relation @ManyToOne
        if (service.getTypeService() != null) {
            response.setTypeServiceId(service.getTypeService().getId());
            response.setTypeServiceCode(service.getTypeService().getCode());
            response.setTypeServiceLibelle(service.getTypeService().getLibelle());
        }

        response.setStatut(service.getStatut());
        response.setCreatedAt(service.getCreatedAt());
        response.setUpdatedAt(service.getUpdatedAt());
        response.setDerniereModification(service.getDerniereModification());
        return response;
    }

    // Anciennes méthodes pour compatibilité - À SUPPRIMER si pas utilisées
    @Override
    @Deprecated
    public ServiceResponse creerService(ServiceCreateRequest request) {
        throw new UnsupportedOperationException("Utilisez creerService(request, mutuelleId, isAdmin)");
    }

    @Override
    @Deprecated
    public ServiceResponse modifierService(String id, ServiceUpdateRequest request) {
        throw new UnsupportedOperationException("Utilisez modifierService(id, request, mutuelleId, isAdmin)");
    }

    @Override
    @Deprecated
    public ServiceResponse toggleStatutService(String id) {
        throw new UnsupportedOperationException("Utilisez toggleStatutService(id, mutuelleId, isAdmin)");
    }

    @Override
    @Deprecated
    public Page<ServiceResponse> listerServices(Pageable pageable) {
        throw new UnsupportedOperationException("Utilisez listerServices(pageable, mutuelleId, isAdmin)");
    }

    @Override
    @Deprecated
    public void supprimerService(String id) {
        throw new UnsupportedOperationException("Utilisez supprimerService(id, mutuelleId, isAdmin)");
    }
}
