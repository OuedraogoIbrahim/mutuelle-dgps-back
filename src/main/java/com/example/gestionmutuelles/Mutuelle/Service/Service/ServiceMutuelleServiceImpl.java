package com.example.gestionmutuelles.Mutuelle.Service.Service;

import com.example.gestionmutuelles.Entity.PackService;
import com.example.gestionmutuelles.Entity.Service;
import com.example.gestionmutuelles.Enum.StatutMutuelle;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.service.repository.ServiceRepository;
import com.example.gestionmutuelles.Mutuelle.Pack.repository.PackServiceRepository;
import com.example.gestionmutuelles.Mutuelle.Service.dto.ServiceMutuelleCreateDTO;
import com.example.gestionmutuelles.Mutuelle.Service.dto.ServiceMutuelleDTO;
import com.example.gestionmutuelles.Mutuelle.Service.dto.ServiceMutuelleUpdateDTO;
import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Service.AuthenticationHelper;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
@Transactional
public class ServiceMutuelleServiceImpl implements ServiceMutuelleService {

    private final ServiceRepository serviceRepository;
    private final AuthenticationHelper authHelper;
    private final PackServiceRepository packServiceRepository;
    private final com.example.gestionmutuelles.Mutuelle.Pack.repository.PackRepository packRepository;

    public ServiceMutuelleServiceImpl(ServiceRepository serviceRepository,
            AuthenticationHelper authHelper,
            PackServiceRepository packServiceRepository,
            com.example.gestionmutuelles.Mutuelle.Pack.repository.PackRepository packRepository) {
        this.serviceRepository = serviceRepository;
        this.authHelper = authHelper;
        this.packServiceRepository = packServiceRepository;
        this.packRepository = packRepository;
    }

    @Override
    public ServiceMutuelleDTO creerService(ServiceMutuelleCreateDTO request) {
        UUID mutuelleId = authHelper.getCurrentUserMutuelleId();
        if (mutuelleId == null) {
            throw new IllegalStateException("L'utilisateur connecté n'est pas associé à une mutuelle");
        }

        // Générer automatiquement le code au format MUT-XXX
        String code = generateNextCodeForMutuelle(mutuelleId);

        Service service = new Service();
        service.setCode(code);
        service.setLibelle(request.getLibelle());
        service.setDescription(request.getDescription());
        service.setTypeServiceId(request.getTypeServiceId()); // Peut être null

        // Gestion du pack
        if (request.getPackId() == null || "standard".equalsIgnoreCase(request.getPackId())) {
            // Si packId est null ou "standard", on marque le service comme standard
            service.setEstStandard(true);
        } else {
            // Sinon, c'est un service personnalisé lié à un pack spécifique
            service.setEstStandard(false);
        }

        service.setMutuelleId(mutuelleId);
        service.setStatut(StatutMutuelle.ACTIVE);
        service.setDerniereModification(LocalDateTime.now());

        Service saved = serviceRepository.save(service);

        // Si packId est fourni ET n'est pas "standard", créer la liaison dans la table
        // pivot
        if (request.getPackId() != null && !"standard".equalsIgnoreCase(request.getPackId())) {
            try {
                UUID packUuid = UUID.fromString(request.getPackId());
                createPackServiceLink(packUuid, saved.getId());
            } catch (IllegalArgumentException e) {
                // Si packId n'est pas un UUID valide, on ignore silencieusement
                System.err.println("⚠️ PackId invalide (ni 'standard' ni UUID valide): " + request.getPackId());
            }
        }

        return mapToDTO(saved);
    }

    /**
     * Génère le prochain code disponible pour une mutuelle
     * Format: PRE-XXX (PRE-001, PRE-002...)
     */
    private String generateNextCodeForMutuelle(UUID mutuelleId) {
        long count = serviceRepository.countMutuelleServices(mutuelleId);

        // Boucle pour trouver un code unique
        String code;
        int attempt = 0;
        do {
            long nextNumber = count + attempt + 1;
            code = String.format("PRE-%03d", nextNumber);
            attempt++;
        } while (serviceRepository.findByCode(code).isPresent());

        return code;
    }

    @Override
    public ServiceMutuelleDTO modifierService(UUID id, ServiceMutuelleUpdateDTO request) {
        UUID mutuelleId = authHelper.getCurrentUserMutuelleId();
        Service service = serviceRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service non trouvé"));

        // Autoriser la modification si le service est standard
        // ou s'il appartient à la mutuelle connectée
        if (!Boolean.TRUE.equals(service.getEstStandard()) && !canModifyService(service, mutuelleId)) {
            throw new IllegalArgumentException("Vous n'avez pas le droit de modifier ce service");
        }

        if (request.getLibelle() != null) {
            service.setLibelle(request.getLibelle());
        }
        if (request.getDescription() != null) {
            service.setDescription(request.getDescription());
        }
        if (request.getTypeServiceId() != null) {
            service.setTypeServiceId(request.getTypeServiceId());
        }

        // Gestion du pack lors de la mise à jour
        if (request.getPackId() != null) {
            // Supprimer les anciennes liaisons pack-service
            packServiceRepository.deleteByServiceId(service.getId());

            if ("standard".equalsIgnoreCase(request.getPackId())) {
                // Marquer comme standard
                service.setEstStandard(true);
            } else {
                // Service personnalisé avec pack
                service.setEstStandard(false);
                try {
                    UUID packUuid = UUID.fromString(request.getPackId());
                    createPackServiceLink(packUuid, service.getId());
                } catch (IllegalArgumentException e) {
                    System.err.println("⚠️ PackId invalide lors de la mise à jour: " + request.getPackId());
                }
            }
        } else {
            // Si packId est null, on considère que c'est un service standard par défaut
            packServiceRepository.deleteByServiceId(service.getId());
            service.setEstStandard(true);
        }

        service.setDerniereModification(LocalDateTime.now());

        Service updated = serviceRepository.save(service);
        return mapToDTO(updated);
    }

    @Override
    public ServiceMutuelleDTO toggleStatutService(UUID id) {
        UUID mutuelleId = authHelper.getCurrentUserMutuelleId();
        Service service = serviceRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service non trouvé"));

        // Autoriser si le service est standard ou s'il appartient à la mutuelle
        if (!Boolean.TRUE.equals(service.getEstStandard()) && !canModifyService(service, mutuelleId)) {
            throw new IllegalArgumentException("Vous n'avez pas le droit de modifier ce service");
        }

        service.setStatut(service.getStatut() == StatutMutuelle.ACTIVE
                ? StatutMutuelle.INACTIVE
                : StatutMutuelle.ACTIVE);
        service.setDerniereModification(LocalDateTime.now());

        Service updated = serviceRepository.save(service);
        return mapToDTO(updated);
    }

    @Override
    public Page<ServiceMutuelleDTO> listerServices(Pageable pageable, UUID typeServiceId, StatutMutuelle statut) {
        UUID mutuelleId = authHelper.getCurrentUserMutuelleId();

        // Filtrer par type et statut si spécifiés
        if (typeServiceId != null && statut != null) {
            return serviceRepository.findByMutuelleAndTypeServiceAndStatut(mutuelleId, typeServiceId, statut, pageable)
                    .map(this::mapToDTO);
        }

        // Filtrer par type de service si spécifié
        if (typeServiceId != null) {
            return serviceRepository.findByMutuelleAndTypeService(mutuelleId, typeServiceId, pageable)
                    .map(this::mapToDTO);
        }

        // Filtrer par statut si spécifié
        if (statut != null) {
            return serviceRepository.findByMutuelleAndStatut(mutuelleId, statut, pageable)
                    .map(this::mapToDTO);
        }

        // Sinon, récupérer TOUS les services de cette mutuelle
        return serviceRepository.findByMutuelle(mutuelleId, pageable)
                .map(this::mapToDTO);
    }

    @Override
    public ServiceMutuelleDTO getService(UUID id) {
        Service service = serviceRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service non trouvé"));
        return mapToDTO(service);
    }

    @Override
    public void supprimerService(UUID id) {
        UUID mutuelleId = authHelper.getCurrentUserMutuelleId();
        Service service = serviceRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service non trouvé"));

        // Autoriser si le service est standard ou s'il appartient à la mutuelle
        if (!Boolean.TRUE.equals(service.getEstStandard()) && !canModifyService(service, mutuelleId)) {
            throw new IllegalArgumentException("Vous n'avez pas le droit de supprimer ce service");
        }

        service.setDeletedAt(LocalDateTime.now());
        serviceRepository.save(service);
    }

    // Helper methods

    /**
     * Crée une liaison entre un pack et un service dans la table pivot
     */
    private void createPackServiceLink(UUID packId, UUID serviceId) {
        PackService packService = new PackService();
        packService.setPackId(packId);
        packService.setServiceId(serviceId);
        packServiceRepository.save(packService);
    }

    private boolean canModifyService(Service service, UUID mutuelleId) {
        // Les mutuelles ne peuvent modifier que leurs propres services (non-standards)
        return !service.getEstStandard() && service.getMutuelleId() != null
                && service.getMutuelleId().equals(mutuelleId);
    }

    private ServiceMutuelleDTO mapToDTO(Service service) {
        ServiceMutuelleDTO dto = new ServiceMutuelleDTO();
        dto.setId(service.getId().toString());
        dto.setCode(service.getCode());
        dto.setLibelle(service.getLibelle());
        dto.setDescription(service.getDescription());
        dto.setEstStandard(service.getEstStandard());
        dto.setMutuelleId(service.getMutuelleId());

        // Charger les informations du TypeService depuis la relation @ManyToOne
        if (service.getTypeService() != null) {
            dto.setTypeServiceId(service.getTypeService().getId());
            dto.setTypeServiceCode(service.getTypeService().getCode());
            dto.setTypeServiceLibelle(service.getTypeService().getLibelle());
        }

        // Récupérer le nom du pack
        if (Boolean.TRUE.equals(service.getEstStandard())) {
            dto.setPackNom("Standard");
        } else {
            // Rechercher le pack lié via la table pivot pack_services
            packServiceRepository.findByServiceId(service.getId())
                    .stream()
                    .findFirst()
                    .ifPresent(packService -> {
                        packRepository.findActiveById(packService.getPackId())
                                .ifPresent(pack -> dto.setPackNom(pack.getLibelle()));
                    });
        }

        dto.setStatut(service.getStatut());
        dto.setCreatedAt(service.getCreatedAt());
        dto.setUpdatedAt(service.getUpdatedAt());
        dto.setDerniereModification(service.getDerniereModification());
        return dto;
    }
}
