package com.example.gestionmutuelles.Gestion_des_Mutuelles.province.service;

import com.example.gestionmutuelles.Entity.Province;
import com.example.gestionmutuelles.Entity.Region;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.repository.CommuneRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.dto.ProvinceCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.dto.ProvinceResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.dto.ProvinceUpdateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.repository.ProvinceRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.repository.RegionRepository;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProvinceServiceImpl implements ProvinceService {

    private final ProvinceRepository repository;
    private final RegionRepository regionRepository;
    private final CommuneRepository communeRepository;
    private final MutuelleRepository mutuelleRepository;

    public ProvinceServiceImpl(ProvinceRepository repository,
            RegionRepository regionRepository,
            CommuneRepository communeRepository,
            MutuelleRepository mutuelleRepository) {
        this.repository = repository;
        this.regionRepository = regionRepository;
        this.communeRepository = communeRepository;
        this.mutuelleRepository = mutuelleRepository;
    }

    @Override
    @Transactional
    public ProvinceResponse creerProvince(ProvinceCreateRequest request) {
        // Vérification de l'unicité du nom
        if (repository.existsByNom(request.getNom())) {
            throw new IllegalArgumentException("Une province avec le nom " + request.getNom() + " existe déjà");
        }

        Province province = new Province();
        province.setNom(request.getNom());
        province.setCode(request.getCode());

        // Lier à la région si fournie
        if (request.getRegionId() != null) {
            Region region = regionRepository.findById(request.getRegionId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Région introuvable avec l'ID: " + request.getRegionId()));
            province.setRegion(region);
        }

        Province saved = repository.save(province);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public ProvinceResponse modifierProvince(UUID id, ProvinceUpdateRequest request) {
        Province province = getEntity(id);

        // Vérifier l'unicité du nom si modifié
        if (!province.getNom().equals(request.getNom()) && repository.existsByNom(request.getNom())) {
            throw new IllegalArgumentException("Une province avec le nom " + request.getNom() + " existe déjà");
        }

        province.setNom(request.getNom());
        province.setCode(request.getCode());

        // Mettre à jour la région
        if (request.getRegionId() != null) {
            Region region = regionRepository.findById(request.getRegionId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Région introuvable avec l'ID: " + request.getRegionId()));
            province.setRegion(region);
        } else {
            province.setRegion(null);
        }

        return mapToResponse(province);
    }

    @Override
    @Transactional(Transactional.TxType.REQUIRED)
    public ProvinceResponse getProvince(UUID id) {
        return mapToResponse(getEntity(id));
    }

    @Override
    @Transactional(Transactional.TxType.REQUIRED)
    public List<ProvinceResponse> listerProvinces() {
        return repository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void supprimerProvince(UUID id) {
        Province province = getEntity(id);

        // Vérifier les dépendances avant suppression
        List<String> dependances = new ArrayList<>();

        long nombreCommunes = communeRepository.countByProvinceId(id);
        if (nombreCommunes > 0) {
            dependances.add(nombreCommunes + " commune(s)");
        }

        long nombreMutuelles = mutuelleRepository.countByProvinceId(id);
        if (nombreMutuelles > 0) {
            dependances.add(nombreMutuelles + " mutuelle(s)");
        }

        if (!dependances.isEmpty()) {
            String message = String.format(
                    "Impossible de supprimer la province '%s'. Elle est utilisée par : %s. " +
                            "Veuillez d'abord réassigner ou supprimer ces éléments.",
                    province.getNom(),
                    String.join(", ", dependances));
            throw new IllegalStateException(message);
        }

        repository.delete(province);
    }

    // --- Helpers ---
    private Province getEntity(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Province introuvable avec l'ID: " + id));
    }

    private ProvinceResponse mapToResponse(Province province) {
        ProvinceResponse response = new ProvinceResponse();
        response.setId(province.getId());
        response.setNom(province.getNom());
        response.setCode(province.getCode());
        response.setCreatedAt(province.getCreatedAt());
        response.setUpdatedAt(province.getUpdatedAt());

        // Mapper la région si elle existe
        if (province.getRegion() != null) {
            ProvinceResponse.RegionDTO regionDTO = new ProvinceResponse.RegionDTO();
            regionDTO.setId(province.getRegion().getId());
            regionDTO.setNom(province.getRegion().getNom());
            response.setRegion(regionDTO);
        }

        return response;
    }
}
