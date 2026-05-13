package com.example.gestionmutuelles.Gestion_des_Mutuelles.structure_accompagnement.service;

import com.example.gestionmutuelles.Entity.StructureAccompagnement;
import com.example.gestionmutuelles.Enum.StatutMutuelle;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.structure_accompagnement.dto.StructureAccompagnementCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.structure_accompagnement.dto.StructureAccompagnementResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.structure_accompagnement.dto.StructureAccompagnementUpdateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.structure_accompagnement.repository.StructureAccompagnementRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class StructureAccompagnementServiceImpl implements StructureAccompagnementService {

    private final StructureAccompagnementRepository structureRepository;

    public StructureAccompagnementServiceImpl(StructureAccompagnementRepository structureRepository) {
        this.structureRepository = structureRepository;
    }

    @Override
    public StructureAccompagnementResponse creerStructure(StructureAccompagnementCreateRequest request) {
        if (structureRepository.existsBySigle(request.getSigle())) {
            throw new IllegalArgumentException("Une structure avec ce sigle existe déjà");
        }

        StructureAccompagnement structure = new StructureAccompagnement();
        structure.setRaisonSociale(request.getRaisonSociale());
        structure.setSigle(request.getSigle());
        structure.setTelephone(request.getTelephone());
        structure.setAdresse(request.getAdresse());
        structure.setMail(request.getMail());
        structure.setNomResponsable(request.getNomResponsable());
        structure.setPrenomResponsable(request.getPrenomResponsable());
        structure.setTelephoneResponsable(request.getTelephoneResponsable());

        structure = structureRepository.save(structure);
        return mapToResponse(structure);
    }

    @Override
    public StructureAccompagnementResponse modifierStructure(String id, StructureAccompagnementUpdateRequest request) {
        StructureAccompagnement structure = structureRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new IllegalArgumentException("Structure d'accompagnement non trouvée"));

        if (request.getSigle() != null && !request.getSigle().equals(structure.getSigle())) {
            if (structureRepository.existsBySigle(request.getSigle())) {
                throw new IllegalArgumentException("Une structure avec ce sigle existe déjà");
            }
            structure.setSigle(request.getSigle());
        }

        if (request.getRaisonSociale() != null)
            structure.setRaisonSociale(request.getRaisonSociale());
        if (request.getTelephone() != null)
            structure.setTelephone(request.getTelephone());
        if (request.getAdresse() != null)
            structure.setAdresse(request.getAdresse());
        if (request.getMail() != null)
            structure.setMail(request.getMail());
        if (request.getNomResponsable() != null)
            structure.setNomResponsable(request.getNomResponsable());
        if (request.getPrenomResponsable() != null)
            structure.setPrenomResponsable(request.getPrenomResponsable());
        if (request.getTelephoneResponsable() != null)
            structure.setTelephoneResponsable(request.getTelephoneResponsable());

        structure = structureRepository.save(structure);
        return mapToResponse(structure);
    }

    @Override
    public StructureAccompagnementResponse toggleStatutStructure(String id) {
        StructureAccompagnement structure = structureRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new IllegalArgumentException("Structure d'accompagnement non trouvée"));

        // Inverser le statut : ACTIVE -> INACTIVE et vice versa
        if (structure.getStatut() == StatutMutuelle.ACTIVE) {
            structure.setStatut(StatutMutuelle.INACTIVE);
        } else {
            structure.setStatut(StatutMutuelle.ACTIVE);
        }

        structure = structureRepository.save(structure);
        return mapToResponse(structure);
    }

    @Override
    @Transactional(readOnly = true)
    public StructureAccompagnementResponse getStructure(String id) {
        StructureAccompagnement structure = structureRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new IllegalArgumentException("Structure d'accompagnement non trouvée"));
        return mapToResponse(structure);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StructureAccompagnementResponse> listerStructures(Pageable pageable) {
        return structureRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StructureAccompagnementResponse> listerToutesStructures() {
        return structureRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private StructureAccompagnementResponse mapToResponse(StructureAccompagnement structure) {
        StructureAccompagnementResponse response = new StructureAccompagnementResponse();
        response.setId(structure.getId().toString());
        response.setRaisonSociale(structure.getRaisonSociale());
        response.setSigle(structure.getSigle());
        response.setTelephone(structure.getTelephone());
        response.setAdresse(structure.getAdresse());
        response.setMail(structure.getMail());
        response.setNomResponsable(structure.getNomResponsable());
        response.setPrenomResponsable(structure.getPrenomResponsable());
        response.setTelephoneResponsable(structure.getTelephoneResponsable());
        response.setStatut(structure.getStatut());
        response.setCreatedAt(structure.getCreatedAt());
        response.setUpdatedAt(structure.getUpdatedAt());
        return response;
    }
}
