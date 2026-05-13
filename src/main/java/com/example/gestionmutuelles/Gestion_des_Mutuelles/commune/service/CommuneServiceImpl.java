package com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.service;

import com.example.gestionmutuelles.Entity.Commune;
import com.example.gestionmutuelles.Entity.Province;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.dto.CommuneCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.dto.CommuneResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.dto.CommuneUpdateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.repository.CommuneRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.repository.ProvinceRepository;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CommuneServiceImpl implements CommuneService {

    private final CommuneRepository repository;
    private final ProvinceRepository provinceRepository;
    private final MutuelleRepository mutuelleRepository;

    public CommuneServiceImpl(CommuneRepository repository,
            ProvinceRepository provinceRepository,
            MutuelleRepository mutuelleRepository) {
        this.repository = repository;
        this.provinceRepository = provinceRepository;
        this.mutuelleRepository = mutuelleRepository;
    }

    @Override
    @Transactional
    public CommuneResponse creerCommune(CommuneCreateRequest request) {
        if (repository.existsByNom(request.getNom())) {
            throw new IllegalArgumentException("Une commune avec le nom " + request.getNom() + " existe déjà");
        }

        Commune commune = new Commune();
        commune.setNom(request.getNom());
        commune.setCode(request.getCode());

        // Lier à la province si fournie
        if (request.getProvinceId() != null) {
            Province province = provinceRepository.findById(request.getProvinceId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Province introuvable avec l'ID: " + request.getProvinceId()));
            commune.setProvince(province);
        }

        Commune saved = repository.save(commune);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public CommuneResponse modifierCommune(UUID id, CommuneUpdateRequest request) {
        Commune commune = getEntity(id);

        if (!commune.getNom().equals(request.getNom()) && repository.existsByNom(request.getNom())) {
            throw new IllegalArgumentException("Une commune avec le nom " + request.getNom() + " existe déjà");
        }

        commune.setNom(request.getNom());
        commune.setCode(request.getCode());

        // Mettre à jour la province
        if (request.getProvinceId() != null) {
            Province province = provinceRepository.findById(request.getProvinceId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Province introuvable avec l'ID: " + request.getProvinceId()));
            commune.setProvince(province);
        } else {
            commune.setProvince(null);
        }

        return mapToResponse(commune);
    }

    @Override
    @Transactional(Transactional.TxType.REQUIRED)
    public CommuneResponse getCommune(UUID id) {
        return mapToResponse(getEntity(id));
    }

    @Override
    @Transactional(Transactional.TxType.REQUIRED)
    public Page<CommuneResponse> listerCommunes(Pageable pageable) {
        // Ajouter le tri par nom (alphabétique) au pageable existant
        Pageable pageableWithSort = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Order.asc("nom")));
        return repository.findAll(pageableWithSort).map(this::mapToResponse);
    }

    @Override
    @Transactional
    public void supprimerCommune(UUID id) {
        Commune commune = getEntity(id);

        // Vérifier les dépendances avant suppression
        long nombreMutuelles = mutuelleRepository.countByCommuneId(id);

        if (nombreMutuelles > 0) {
            String message = String.format(
                    "Impossible de supprimer la commune '%s'. Elle est utilisée par %d mutuelle(s). " +
                            "Veuillez d'abord réassigner ces mutuelles à une autre commune.",
                    commune.getNom(),
                    nombreMutuelles);
            throw new IllegalStateException(message);
        }

        repository.delete(commune);
    }

    @Override
    @Transactional(Transactional.TxType.REQUIRED)
    public List<CommuneResponse> listerToutesCommunes() {
        return repository.findAll().stream()
                .sorted((c1, c2) -> c1.getNom().compareToIgnoreCase(c2.getNom()))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private Commune getEntity(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Commune introuvable avec l'ID: " + id));
    }

    private CommuneResponse mapToResponse(Commune commune) {
        CommuneResponse response = new CommuneResponse();
        response.setId(commune.getId());
        response.setNom(commune.getNom());
        response.setCode(commune.getCode());
        response.setCreatedAt(commune.getCreatedAt());
        response.setUpdatedAt(commune.getUpdatedAt());

        // Mapper la province si elle existe
        if (commune.getProvince() != null) {
            CommuneResponse.ProvinceDTO provinceDTO = new CommuneResponse.ProvinceDTO();
            provinceDTO.setId(commune.getProvince().getId());
            provinceDTO.setNom(commune.getProvince().getNom());
            response.setProvince(provinceDTO);
        }

        return response;
    }
}
