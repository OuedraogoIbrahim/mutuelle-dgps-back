package com.example.gestionmutuelles.Gestion_des_Mutuelles.service.service;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.service.dto.ServiceCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.service.dto.ServiceUpdateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.service.dto.ServiceResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ServiceService {

    // Nouvelles méthodes avec contrôle d'accès
    ServiceResponse creerService(ServiceCreateRequest request, UUID mutuelleId, boolean isAdmin);

    ServiceResponse modifierService(UUID id, ServiceUpdateRequest request, UUID mutuelleId, boolean isAdmin);

    ServiceResponse toggleStatutService(UUID id, UUID mutuelleId, boolean isAdmin);

    Page<ServiceResponse> listerServices(Pageable pageable, UUID mutuelleId, boolean isAdmin);

    void supprimerService(UUID id, UUID mutuelleId, boolean isAdmin);

    // Méthodes de listing spécifiques
    Page<ServiceResponse> listerServicesStandards(Pageable pageable);

    Page<ServiceResponse> listerServicesMutuelle(UUID mutuelleId, Pageable pageable);

    // Méthodes publiques
    ServiceResponse getService(UUID id);

    // Anciennes méthodes (deprecated pour compatibilité)
    @Deprecated
    ServiceResponse creerService(ServiceCreateRequest request);

    @Deprecated
    ServiceResponse modifierService(String id, ServiceUpdateRequest request);

    @Deprecated
    ServiceResponse toggleStatutService(String id);

    @Deprecated
    Page<ServiceResponse> listerServices(Pageable pageable);

    @Deprecated
    void supprimerService(String id);
}
