package com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.Service;

import com.example.gestionmutuelles.Entity.Federation;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.Repository.FederationRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.DTO.FederationCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.DTO.FederationResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.DTO.FederationUpdateRequest;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class FederationServiceImpl implements FederationService {

    private final FederationRepository repository;

    public FederationServiceImpl(FederationRepository repository) {
        this.repository = repository;
    }

    @Override
    public FederationResponse creerFederation(FederationCreateRequest request) {
        if (repository.existsByCode(request.getCode())) {
            throw new IllegalArgumentException("Code fédération déjà utilisé");
        }

        System.out.println(">>> DATE REÇUE DANS REQUEST: " + request.getDateCreation());

        Federation federation = new Federation();
        federation.setCode(request.getCode());
        federation.setNom(request.getNom());
        federation.setSigle(request.getSigle());
        federation.setAdresse(request.getAdresse());
        federation.setSiege(request.getSiege());
        federation.setTelephone(request.getTelephone());
        federation.setEmail(request.getEmail());
        federation.setDateCreation(request.getDateCreation());
        federation.setDescription(request.getDescription());

        System.out.println(">>> DATE AVANT SAVE: " + federation.getDateCreation());

        Federation saved = repository.save(federation);

        System.out.println(">>> DATE APRÈS SAVE: " + saved.getDateCreation());

        return mapToResponse(saved);
    }

    @Override
    public FederationResponse modifierFederation(UUID id, FederationUpdateRequest request) {
        Federation federation = getEntity(id);
        federation.setNom(request.getNom());
        federation.setSigle(request.getSigle());
        federation.setAdresse(request.getAdresse());
        federation.setSiege(request.getSiege());
        federation.setTelephone(request.getTelephone());
        federation.setEmail(request.getEmail());
        federation.setDescription(request.getDescription());
        federation.setNomPresident(request.getNomPresident());
        federation.setPrenomPresident(request.getPrenomPresident());
        federation.setTelephonePresident(request.getTelephonePresident());

        // Mettre à jour uniquement si les valeurs sont fournies (non null et non vides)
        if (request.getNumeroImmatriculation() != null && !request.getNumeroImmatriculation().trim().isEmpty()) {
            federation.setNumeroImmatriculation(request.getNumeroImmatriculation());
        }
        if (request.getNumeroArrete() != null && !request.getNumeroArrete().trim().isEmpty()) {
            federation.setNumeroArrete(request.getNumeroArrete());
        }

        return mapToResponse(federation);
    }

    @Override
    @Transactional(Transactional.TxType.REQUIRED)
    public FederationResponse getFederation(UUID id) {
        return mapToResponse(getEntity(id));
    }

    @Override
    @Transactional(Transactional.TxType.REQUIRED)
    public Page<FederationResponse> listerFederations(String code, String nom, Pageable pageable) {
        Page<Federation> page = repository.findByFilters(code, nom, pageable);

        return new PageImpl<>(
                page.getContent().stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList()),
                pageable,
                page.getTotalElements());
    }

    @Override
    @Transactional
    public void supprimerFederation(UUID id) {
        Federation federation = getEntity(id);
        repository.delete(federation);
    }

    // --- Helpers ---
    private Federation getEntity(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new com.example.gestionmutuelles.exception.ResourceNotFoundException(
                        "Fédération introuvable avec l'ID: " + id));
    }

    private FederationResponse mapToResponse(Federation federation) {
        FederationResponse response = new FederationResponse();
        response.setId(federation.getId());
        response.setCode(federation.getCode());
        response.setNom(federation.getNom());
        response.setSigle(federation.getSigle());
        response.setAdresse(federation.getAdresse());
        response.setSiege(federation.getSiege());
        response.setTelephone(federation.getTelephone());
        response.setEmail(federation.getEmail());
        response.setDateCreation(federation.getDateCreation());
        response.setDescription(federation.getDescription());
        response.setNomPresident(federation.getNomPresident());
        response.setPrenomPresident(federation.getPrenomPresident());
        response.setTelephonePresident(federation.getTelephonePresident());
        response.setNumeroImmatriculation(federation.getNumeroImmatriculation());
        response.setNumeroArrete(federation.getNumeroArrete());
        return response;
    }
}
