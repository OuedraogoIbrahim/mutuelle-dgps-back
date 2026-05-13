package com.example.gestionmutuelles.Mutuelle.Parametres.service;

import com.example.gestionmutuelles.Entity.*;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.Repository.UnionRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.repository.CommuneRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.repository.ProvinceRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.repository.RegionRepository;
import com.example.gestionmutuelles.Mutuelle.Parametres.dto.ParametresMutuelleDTO;
import com.example.gestionmutuelles.Mutuelle.Parametres.dto.ParametresMutuelleUpdateDTO;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service pour gérer les paramètres d'une mutuelle
 */
@Service
@Transactional(readOnly = true)
public class ParametresMutuelleService {

    private final MutuelleRepository mutuelleRepository;
    private final RegionRepository regionRepository;
    private final ProvinceRepository provinceRepository;
    private final CommuneRepository communeRepository;
    private final UnionRepository unionRepository;

    public ParametresMutuelleService(
            MutuelleRepository mutuelleRepository,
            RegionRepository regionRepository,
            ProvinceRepository provinceRepository,
            CommuneRepository communeRepository,
            UnionRepository unionRepository) {
        this.mutuelleRepository = mutuelleRepository;
        this.regionRepository = regionRepository;
        this.provinceRepository = provinceRepository;
        this.communeRepository = communeRepository;
        this.unionRepository = unionRepository;
    }

    /**
     * Récupère les paramètres d'une mutuelle
     */
    public ParametresMutuelleDTO getParametres(UUID mutuelleId) {
        Mutuelle mutuelle = mutuelleRepository.findById(mutuelleId)
                .orElseThrow(() -> new ResourceNotFoundException("Mutuelle non trouvée avec l'ID : " + mutuelleId));

        return mapToDTO(mutuelle);
    }

    /**
     * Met à jour les paramètres d'une mutuelle
     */
    @Transactional
    public ParametresMutuelleDTO updateParametres(UUID mutuelleId, ParametresMutuelleUpdateDTO request) {
        Mutuelle mutuelle = mutuelleRepository.findById(mutuelleId)
                .orElseThrow(() -> new ResourceNotFoundException("Mutuelle non trouvée avec l'ID : " + mutuelleId));

        // Mise à jour des informations de base
        mutuelle.setNom(request.getNom());
        mutuelle.setAbbreviation(request.getAbbreviation());
        mutuelle.setAdresse(request.getAdresse());
        mutuelle.setTelephone(request.getTelephone());
        mutuelle.setMail(request.getEmail());
        mutuelle.setSiteWeb(request.getSiteWeb());
        mutuelle.setMontantCotisation(request.getMontantCotisation());
        mutuelle.setType(request.getType());
        mutuelle.setDureeObservationMois(request.getDureeObservationMois());
        mutuelle.setAlerteDureePenaliteJours(request.getAlerteDureePenaliteJours());

        // Mise à jour de la région
        Region region = regionRepository.findById(request.getRegionId())
                .orElseThrow(() -> new ResourceNotFoundException("Région non trouvée"));
        mutuelle.setRegion(region);

        // Mise à jour de la province
        Province province = provinceRepository.findById(request.getProvinceId())
                .orElseThrow(() -> new ResourceNotFoundException("Province non trouvée"));
        mutuelle.setProvince(province);

        // Mise à jour de la commune
        Commune commune = communeRepository.findById(request.getCommuneId())
                .orElseThrow(() -> new ResourceNotFoundException("Commune non trouvée"));
        mutuelle.setCommune(commune);

        // Mise à jour de l'union (optionnel)
        if (request.getUnionId() != null) {
            Union union = unionRepository.findById(request.getUnionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Union non trouvée"));
            mutuelle.setUnion(union);
        } else {
            mutuelle.setUnion(null);
        }

        // Sauvegarder les modifications
        Mutuelle mutuelleUpdated = mutuelleRepository.save(mutuelle);

        return mapToDTO(mutuelleUpdated);
    }

    /**
     * Convertit une entité Mutuelle en DTO
     */
    private ParametresMutuelleDTO mapToDTO(Mutuelle mutuelle) {
        ParametresMutuelleDTO dto = new ParametresMutuelleDTO();

        dto.setId(mutuelle.getId());
        dto.setCode(mutuelle.getCode());
        dto.setNom(mutuelle.getNom());
        dto.setAbbreviation(mutuelle.getAbbreviation());
        dto.setAdresse(mutuelle.getAdresse());
        dto.setTelephone(mutuelle.getTelephone());
        dto.setEmail(mutuelle.getMail());
        dto.setSiteWeb(mutuelle.getSiteWeb());
        dto.setMontantCotisation(mutuelle.getMontantCotisation());
        dto.setStatut(mutuelle.getStatut());
        dto.setType(mutuelle.getType());
        dto.setEstAgreee(mutuelle.getEstAgreee());
        dto.setDureeObservationMois(mutuelle.getDureeObservationMois());
        dto.setAlerteDureePenaliteJours(mutuelle.getAlerteDureePenaliteJours());

        // Relations
        if (mutuelle.getRegion() != null) {
            dto.setRegionId(mutuelle.getRegion().getId());
            dto.setRegionNom(mutuelle.getRegion().getNom());
        }

        if (mutuelle.getProvince() != null) {
            dto.setProvinceId(mutuelle.getProvince().getId());
            dto.setProvinceNom(mutuelle.getProvince().getNom());
        }

        if (mutuelle.getCommune() != null) {
            dto.setCommuneId(mutuelle.getCommune().getId());
            dto.setCommuneNom(mutuelle.getCommune().getNom());
        }

        if (mutuelle.getUnion() != null) {
            dto.setUnionId(mutuelle.getUnion().getId());
            dto.setUnionNom(mutuelle.getUnion().getIntitule());
        }

        return dto;
    }
}
