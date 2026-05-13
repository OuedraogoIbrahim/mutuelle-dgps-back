package com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.Service;

import com.example.gestionmutuelles.Entity.Federation;
import com.example.gestionmutuelles.Entity.Region;
import com.example.gestionmutuelles.Entity.Union;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.DTO.UnionCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.DTO.UnionResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.DTO.UnionUpdateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.Repository.UnionRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.Repository.FederationRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.repository.RegionRepository;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UnionServiceImpl implements UnionService {

    private final UnionRepository repository;
    private final RegionRepository regionRepository;
    private final FederationRepository federationRepository;

    public UnionServiceImpl(UnionRepository repository, RegionRepository regionRepository,
            FederationRepository federationRepository) {
        this.repository = repository;
        this.regionRepository = regionRepository;
        this.federationRepository = federationRepository;
    }

    @Override
    @Transactional
    public UnionResponse creerUnion(UnionCreateRequest request) {
        // Vérification de l'unicité du code
        if (repository.existsByCode(request.getCode())) {
            throw new IllegalArgumentException("Une union avec le code " + request.getCode() + " existe déjà");
        }

        Union union = new Union();
        union.setCode(request.getCode());
        union.setIntitule(request.getIntitule());
        union.setAbreviation(request.getAbreviation());
        union.setRegionId(request.getRegionId());
        union.setFederationId(request.getFederationId());
        union.setTelephone(request.getTelephone());
        union.setEmail(request.getEmail());
        union.setNumeroImmatriculation(request.getNumeroImmatriculation());
        union.setNumeroArrete(request.getNumeroArrete());
        union.setAdresse(request.getAdresse());
        union.setDescription(request.getDescription());
        union.setStatut(true); // Actif par défaut

        Union saved = repository.save(union);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public UnionResponse modifierUnion(UUID id, UnionUpdateRequest request) {
        Union union = getEntity(id);

        union.setIntitule(request.getIntitule());
        union.setAbreviation(request.getAbreviation());
        union.setRegionId(request.getRegionId());
        union.setFederationId(request.getFederationId());
        union.setTelephone(request.getTelephone());
        union.setEmail(request.getEmail());

        // Mettre à jour uniquement si les valeurs sont fournies (non null et non vides)
        if (request.getNumeroImmatriculation() != null && !request.getNumeroImmatriculation().trim().isEmpty()) {
            union.setNumeroImmatriculation(request.getNumeroImmatriculation());
        }
        if (request.getNumeroArrete() != null && !request.getNumeroArrete().trim().isEmpty()) {
            union.setNumeroArrete(request.getNumeroArrete());
        }

        union.setAdresse(request.getAdresse());
        union.setDescription(request.getDescription());

        return mapToResponse(union);
    }

    @Override
    @Transactional(Transactional.TxType.REQUIRED)
    public UnionResponse getUnion(UUID id) {
        return mapToResponse(getEntity(id));
    }

    @Override
    @Transactional(Transactional.TxType.REQUIRED)
    public Page<UnionResponse> listerUnions(String code, String intitule, Boolean statut, Pageable pageable) {
        Page<Union> page = repository.findByFilters(code, intitule, statut, pageable);

        return new PageImpl<>(
                page.getContent().stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList()),
                pageable,
                page.getTotalElements());
    }

    @Override
    @Transactional
    public void supprimerUnion(UUID id) {
        Union union = getEntity(id);
        union.setStatut(false); // Suppression logique
    }

    @Override
    @Transactional
    public UnionResponse activerUnion(UUID id) {
        Union union = getEntity(id);
        union.setStatut(true);
        return mapToResponse(union);
    }

    @Override
    @Transactional
    public UnionResponse desactiverUnion(UUID id) {
        Union union = getEntity(id);
        union.setStatut(false);
        return mapToResponse(union);
    }

    // --- Helpers ---
    private Union getEntity(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Union introuvable avec l'ID: " + id));
    }

    private UnionResponse mapToResponse(Union union) {
        UnionResponse response = new UnionResponse();
        response.setId(union.getId());
        response.setCode(union.getCode());
        response.setIntitule(union.getIntitule());
        response.setAbreviation(union.getAbreviation());
        response.setRegionId(union.getRegionId());
        response.setFederationId(union.getFederationId());
        response.setTelephone(union.getTelephone());
        response.setEmail(union.getEmail());
        response.setNumeroImmatriculation(union.getNumeroImmatriculation());
        response.setNumeroArrete(union.getNumeroArrete());
        response.setAdresse(union.getAdresse());
        response.setStatut(union.getStatut());
        response.setDescription(union.getDescription());
        response.setCreatedAt(union.getCreatedAt());
        response.setUpdatedAt(union.getUpdatedAt());

        // Charger et mapper les informations de la région
        if (union.getRegionId() != null) {
            regionRepository.findById(union.getRegionId()).ifPresent(region -> {
                UnionResponse.RegionInfo regionInfo = new UnionResponse.RegionInfo(
                        region.getId(),
                        region.getNom(),
                        region.getCode());
                response.setRegion(regionInfo);
            });
        }

        // Charger et mapper les informations de la fédération
        if (union.getFederationId() != null) {
            federationRepository.findById(union.getFederationId()).ifPresent(federation -> {
                UnionResponse.FederationInfo federationInfo = new UnionResponse.FederationInfo(
                        federation.getId(),
                        federation.getCode(),
                        federation.getNom(),
                        federation.getSigle());
                response.setFederation(federationInfo);
            });
        }

        return response;
    }
}
