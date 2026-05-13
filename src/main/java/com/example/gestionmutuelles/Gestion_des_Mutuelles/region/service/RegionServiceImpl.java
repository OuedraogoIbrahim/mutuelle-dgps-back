package com.example.gestionmutuelles.Gestion_des_Mutuelles.region.service;

import com.example.gestionmutuelles.Entity.Region;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.repository.ProvinceRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.dto.RegionCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.dto.RegionResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.dto.RegionUpdateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.repository.RegionRepository;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RegionServiceImpl implements RegionService {

    private final RegionRepository repository;
    private final ProvinceRepository provinceRepository;
    private final MutuelleRepository mutuelleRepository;

    public RegionServiceImpl(RegionRepository repository,
            ProvinceRepository provinceRepository,
            MutuelleRepository mutuelleRepository) {
        this.repository = repository;
        this.provinceRepository = provinceRepository;
        this.mutuelleRepository = mutuelleRepository;
    }

    @Override
    @Transactional
    public RegionResponse creerRegion(RegionCreateRequest request) {
        // Vérification de l'unicité du nom
        if (repository.existsByNom(request.getNom())) {
            throw new IllegalArgumentException("Une région avec le nom " + request.getNom() + " existe déjà");
        }

        Region region = new Region();
        region.setNom(request.getNom());
        region.setCode(request.getCode());

        Region saved = repository.save(region);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public RegionResponse modifierRegion(UUID id, RegionUpdateRequest request) {
        Region region = getEntity(id);

        // Vérifier si le nouveau nom n'est pas déjà utilisé par une autre région
        if (!region.getNom().equals(request.getNom()) && repository.existsByNom(request.getNom())) {
            throw new IllegalArgumentException("Une région avec le nom " + request.getNom() + " existe déjà");
        }

        region.setNom(request.getNom());
        region.setCode(request.getCode());

        return mapToResponse(region);
    }

    @Override
    @Transactional(Transactional.TxType.REQUIRED)
    public RegionResponse getRegion(UUID id) {
        return mapToResponse(getEntity(id));
    }

    @Override
    @Transactional(Transactional.TxType.REQUIRED)
    public List<RegionResponse> listerRegions() {
        return repository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void supprimerRegion(UUID id) {
        Region region = getEntity(id);

        // Vérifier les dépendances avant suppression
        List<String> dependances = new ArrayList<>();

        long nombreProvinces = provinceRepository.countByRegionId(id);
        if (nombreProvinces > 0) {
            dependances.add(nombreProvinces + " province(s)");
        }

        long nombreMutuelles = mutuelleRepository.countByRegionId(id);
        if (nombreMutuelles > 0) {
            dependances.add(nombreMutuelles + " mutuelle(s)");
        }

        if (!dependances.isEmpty()) {
            String message = String.format(
                    "Impossible de supprimer la région '%s'. Elle est utilisée par : %s. " +
                            "Veuillez d'abord réassigner ou supprimer ces éléments.",
                    region.getNom(),
                    String.join(", ", dependances));
            throw new IllegalStateException(message);
        }

        repository.delete(region);
    }

    // --- Helpers ---
    private Region getEntity(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Région introuvable avec l'ID: " + id));
    }

    private RegionResponse mapToResponse(Region region) {
        RegionResponse response = new RegionResponse();
        response.setId(region.getId());
        response.setNom(region.getNom());
        response.setCode(region.getCode());
        response.setCreatedAt(region.getCreatedAt());
        response.setUpdatedAt(region.getUpdatedAt());
        return response;
    }
}
