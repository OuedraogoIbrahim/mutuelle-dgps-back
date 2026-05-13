package com.example.gestionmutuelles.Mutuelle.Service.Service;

import com.example.gestionmutuelles.Enum.StatutMutuelle;
import com.example.gestionmutuelles.Mutuelle.Service.dto.ServiceMutuelleCreateDTO;
import com.example.gestionmutuelles.Mutuelle.Service.dto.ServiceMutuelleDTO;
import com.example.gestionmutuelles.Mutuelle.Service.dto.ServiceMutuelleUpdateDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

/**
 * Service pour la gestion des services depuis le contexte des mutuelles
 */
public interface ServiceMutuelleService {

    /**
     * Créer un service personnalisé pour une mutuelle
     */
    ServiceMutuelleDTO creerService(ServiceMutuelleCreateDTO request);

    /**
     * Modifier un service de la mutuelle
     */
    ServiceMutuelleDTO modifierService(UUID id, ServiceMutuelleUpdateDTO request);

    /**
     * Activer/Désactiver un service de la mutuelle
     */
    ServiceMutuelleDTO toggleStatutService(UUID id);

    /**
     * Lister les services de la mutuelle (avec filtres optionnels par type et
     * statut)
     */
    Page<ServiceMutuelleDTO> listerServices(Pageable pageable, UUID typeServiceId, StatutMutuelle statut);

    /**
     * Obtenir un service par ID
     */
    ServiceMutuelleDTO getService(UUID id);

    /**
     * Supprimer (soft delete) un service de la mutuelle
     */
    void supprimerService(UUID id);
}
