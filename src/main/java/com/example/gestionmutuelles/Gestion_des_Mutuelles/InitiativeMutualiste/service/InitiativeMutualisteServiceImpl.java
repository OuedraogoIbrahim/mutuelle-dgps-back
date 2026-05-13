package com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.service;

import com.example.gestionmutuelles.Entity.*;
import com.example.gestionmutuelles.Enum.TypeMutuelle;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.dto.InitiativeMutualisteCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.dto.InitiativeMutualisteResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.dto.InitiativeMutualisteUpdateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.dto.ReferentielItemDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.dto.ReferentielPageDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.dto.ReferentielStatsDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.dto.CommuneDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.dto.ProvinceDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.dto.RegionDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.InitiativeMutualiste.repository.InitiativeMutualisteRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.repository.CommuneRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.repository.ProvinceRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.repository.RegionRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.structure_accompagnement.repository.StructureAccompagnementRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.Repository.UnionRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.Service.UnionService;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.Repository.FederationRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.Service.FederationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.List;

@Service
@Transactional
public class InitiativeMutualisteServiceImpl implements InitiativeMutualisteService {

    private final InitiativeMutualisteRepository initiativeMutualisteRepository;
    private final RegionRepository regionRepository;
    private final ProvinceRepository provinceRepository;
    private final CommuneRepository communeRepository;
    private final StructureAccompagnementRepository structureAccompagnementRepository;
    private final UnionRepository unionRepository;
    private final FederationRepository federationRepository;
    private final FederationService federationService;
    private final UnionService unionService;
    private final ObjectMapper objectMapper;

    public InitiativeMutualisteServiceImpl(
            InitiativeMutualisteRepository initiativeMutualisteRepository,
            RegionRepository regionRepository,
            ProvinceRepository provinceRepository,
            CommuneRepository communeRepository,
            StructureAccompagnementRepository structureAccompagnementRepository,
            UnionRepository unionRepository,
            FederationRepository federationRepository,
            FederationService federationService,
            UnionService unionService) {
        this.initiativeMutualisteRepository = initiativeMutualisteRepository;
        this.regionRepository = regionRepository;
        this.provinceRepository = provinceRepository;
        this.communeRepository = communeRepository;
        this.structureAccompagnementRepository = structureAccompagnementRepository;
        this.unionRepository = unionRepository;
        this.federationRepository = federationRepository;
        this.federationService = federationService;
        this.unionService = unionService;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.findAndRegisterModules(); // Importe automatiquement les modules comme JavaTimeModule
    }

    @Override
    public InitiativeMutualisteResponse creerInitiativeMutualiste(InitiativeMutualisteCreateRequest request) {
        Mutuelle mutuelle = new Mutuelle();
        mutuelle.setCode(request.getCode());
        mutuelle.setNom(request.getNom());
        mutuelle.setAbbreviation(request.getAbbreviation());
        mutuelle.setCategorie(request.getCategorie());
        mutuelle.setMail(request.getMail());
        mutuelle.setAdresse(request.getAdresse());
        mutuelle.setTelephone(request.getTelephone());
        mutuelle.setSiteWeb(request.getSiteWeb());
        mutuelle.setType(TypeMutuelle.INITIATIVE_MUTUALISTE);
        mutuelle.setMontantCotisation(request.getMontantCotisation());
        mutuelle.setDureeObservationMois(request.getDureeObservationMois());
        mutuelle.setAlerteNombreContact(request.getAlerteNombreContact());
        mutuelle.setAlerteNombreMandatParPersonne(request.getAlerteNombreMandatParPersonne());
        mutuelle.setAlerteDureePenaliteJours(request.getAlerteDureePenaliteJours());
        mutuelle.setEstAgreee(request.getEstAgreee() != null ? request.getEstAgreee() : false);

        // Assigner les relations
        if (request.getRegionId() != null) {
            Region region = regionRepository.findById(UUID.fromString(request.getRegionId()))
                    .orElseThrow(() -> new IllegalArgumentException("Région non trouvée"));
            mutuelle.setRegion(region);
        }

        if (request.getProvinceId() != null) {
            Province province = provinceRepository.findById(UUID.fromString(request.getProvinceId()))
                    .orElseThrow(() -> new IllegalArgumentException("Province non trouvée"));
            mutuelle.setProvince(province);
        }

        if (request.getCommuneId() != null) {
            Commune commune = communeRepository.findById(UUID.fromString(request.getCommuneId()))
                    .orElseThrow(() -> new IllegalArgumentException("Commune non trouvée"));
            mutuelle.setCommune(commune);
        }

        if (request.getStructureAccompagnementId() != null) {
            StructureAccompagnement structure = structureAccompagnementRepository
                    .findById(UUID.fromString(request.getStructureAccompagnementId()))
                    .orElseThrow(() -> new IllegalArgumentException("Structure d'accompagnement non trouvée"));
            mutuelle.setStructureAccompagnement(structure);
        }

        Mutuelle saved = initiativeMutualisteRepository.save(mutuelle);
        return mapToResponse(saved);
    }

    @Override
    public InitiativeMutualisteResponse modifierInitiativeMutualiste(String id,
            InitiativeMutualisteUpdateRequest request) {
        Mutuelle mutuelle = initiativeMutualisteRepository.findByIdInitiativeMutualiste(UUID.fromString(id))
                .orElseThrow(() -> new IllegalArgumentException("Initiative mutualiste non trouvée"));

        mutuelle.setCode(request.getCode());
        mutuelle.setNom(request.getNom());
        mutuelle.setAbbreviation(request.getAbbreviation());
        mutuelle.setCategorie(request.getCategorie());
        mutuelle.setMail(request.getMail());
        mutuelle.setAdresse(request.getAdresse());
        mutuelle.setTelephone(request.getTelephone());
        mutuelle.setSiteWeb(request.getSiteWeb());
        mutuelle.setMontantCotisation(request.getMontantCotisation());
        mutuelle.setDureeObservationMois(request.getDureeObservationMois());
        mutuelle.setAlerteNombreContact(request.getAlerteNombreContact());
        mutuelle.setAlerteNombreMandatParPersonne(request.getAlerteNombreMandatParPersonne());
        mutuelle.setAlerteDureePenaliteJours(request.getAlerteDureePenaliteJours());

        if (request.getRegionId() != null && !request.getRegionId().trim().isEmpty()) {
            try {
                Region region = regionRepository.findById(UUID.fromString(request.getRegionId()))
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Région non trouvée avec l'ID: " + request.getRegionId()));
                mutuelle.setRegion(region);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("ID Région invalide: " + request.getRegionId());
            }
        }

        if (request.getProvinceId() != null && !request.getProvinceId().trim().isEmpty()) {
            try {
                Province province = provinceRepository.findById(UUID.fromString(request.getProvinceId()))
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Province non trouvée avec l'ID: " + request.getProvinceId()));
                mutuelle.setProvince(province);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("ID Province invalide: " + request.getProvinceId());
            }
        }

        if (request.getCommuneId() != null && !request.getCommuneId().trim().isEmpty()) {
            try {
                Commune commune = communeRepository.findById(UUID.fromString(request.getCommuneId()))
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Commune non trouvée avec l'ID: " + request.getCommuneId()));
                mutuelle.setCommune(commune);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("ID Commune invalide: " + request.getCommuneId());
            }
        }

        if (request.getStructureAccompagnementId() != null
                && !request.getStructureAccompagnementId().trim().isEmpty()) {
            try {
                StructureAccompagnement structure = structureAccompagnementRepository
                        .findById(UUID.fromString(request.getStructureAccompagnementId()))
                        .orElseThrow(
                                () -> new IllegalArgumentException("Structure d'accompagnement non trouvée avec l'ID: "
                                        + request.getStructureAccompagnementId()));
                mutuelle.setStructureAccompagnement(structure);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        "ID Structure d'accompagnement invalide: " + request.getStructureAccompagnementId());
            }
        }

        Mutuelle updated = initiativeMutualisteRepository.save(mutuelle);
        return mapToResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public InitiativeMutualisteResponse getInitiativeMutualiste(String id) {
        Mutuelle mutuelle = initiativeMutualisteRepository.findByIdInitiativeMutualiste(UUID.fromString(id))
                .orElseThrow(() -> new IllegalArgumentException("Initiative mutualiste non trouvée"));
        return mapToResponse(mutuelle);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InitiativeMutualisteResponse> listerInitiativesMutualistes(Pageable pageable) {
        return initiativeMutualisteRepository.findAllInitiativeMutualiste(pageable)
                .map(this::mapToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InitiativeMutualisteResponse> listerInitiativesMutualistesFiltrées(
            String code,
            String nom,
            String categorie,
            UUID regionId,
            Pageable pageable) {
        return initiativeMutualisteRepository.findByFilters(code, nom, categorie, regionId, pageable)
                .map(this::mapToResponse);
    }

    @Override
    public void supprimerInitiativeMutualiste(String id) {
        Mutuelle mutuelle = initiativeMutualisteRepository.findByIdInitiativeMutualiste(UUID.fromString(id))
                .orElseThrow(() -> new IllegalArgumentException("Initiative mutualiste non trouvée"));
        initiativeMutualisteRepository.delete(mutuelle);
    }

    @Override
    @Transactional(readOnly = true)
    public Object getInitiativeByType(String id, String type) {
        try {
            UUID uuid = UUID.fromString(id);
            switch (type.toUpperCase()) {
                case "MUTUELLE":
                    return getInitiativeMutualiste(id);
                case "FEDERATION":
                    return federationService.getFederation(uuid);
                case "UNION":
                    return unionService.getUnion(uuid);
                default:
                    throw new IllegalArgumentException(
                            "Type inconnu: " + type + ". Types valides: MUTUELLE, FEDERATION, UNION");
            }
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("ID invalide: " + id);
        }
    }

    @Override
    @Transactional
    public Object modifierInitiativeByType(String id, String type, java.util.Map<String, Object> requestBody) {
        try {
            UUID uuid = UUID.fromString(id);
            switch (type.toUpperCase()) {
                case "MUTUELLE":
                    InitiativeMutualisteUpdateRequest mutuelleReq = objectMapper.convertValue(requestBody,
                            InitiativeMutualisteUpdateRequest.class);
                    return modifierInitiativeMutualiste(id, mutuelleReq);
                case "FEDERATION":
                    com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.DTO.FederationUpdateRequest federationReq = objectMapper
                            .convertValue(requestBody,
                                    com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.DTO.FederationUpdateRequest.class);
                    return federationService.modifierFederation(uuid, federationReq);
                case "UNION":
                    com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.DTO.UnionUpdateRequest unionReq = objectMapper
                            .convertValue(requestBody,
                                    com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.DTO.UnionUpdateRequest.class);
                    return unionService.modifierUnion(uuid, unionReq);
                default:
                    throw new IllegalArgumentException(
                            "Type inconnu: " + type + ". Types valides: MUTUELLE, FEDERATION, UNION");
            }
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("Invalid UUID string")) {
                throw new IllegalArgumentException("ID invalide: " + id);
            }
            throw e;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ReferentielPageDTO listerTousLesReferentiels(String type, String nom, Pageable pageable) {
        // Récupérer TOUTES les mutuelles d'initiative SANS pagination d'abord
        List<Mutuelle> mutuelles = initiativeMutualisteRepository.findAllInitiativeMutualiste();

        // Récupérer TOUTES les unions et fédérations
        List<Union> unions = unionRepository.findAll();

        // Récupérer toutes les fédérations
        List<Federation> federations = federationRepository.findAll();

        // Combiner tous les éléments
        List<ReferentielItemDTO> items = new java.util.ArrayList<>();

        // Ajouter les mutuelles
        mutuelles.forEach(m -> {
            ReferentielItemDTO item = new ReferentielItemDTO();
            item.setId(m.getId());
            item.setType("MUTUELLE");
            item.setNom(m.getNom());
            item.setCode(m.getCode());
            item.setAbbreviation(m.getAbbreviation());
            item.setMail(m.getMail());
            item.setAdresse(m.getAdresse());
            item.setTelephone(m.getTelephone());
            item.setSiteWeb(m.getSiteWeb());
            item.setCategorie(m.getCategorie());
            item.setEstAgreee(m.getEstAgreee());

            if (m.getRegion() != null) {
                RegionDTO regionDTO = new RegionDTO();
                regionDTO.setId(m.getRegion().getId().toString());
                regionDTO.setNom(m.getRegion().getNom());
                item.setRegion(regionDTO);
            }

            if (m.getProvince() != null) {
                ProvinceDTO provinceDTO = new ProvinceDTO();
                provinceDTO.setId(m.getProvince().getId().toString());
                provinceDTO.setNom(m.getProvince().getNom());
                item.setProvince(provinceDTO);
            }

            if (m.getCommune() != null) {
                CommuneDTO communeDTO = new CommuneDTO();
                communeDTO.setId(m.getCommune().getId().toString());
                communeDTO.setNom(m.getCommune().getNom());
                item.setCommune(communeDTO);
            }

            items.add(item);
        });

        // Ajouter les unions non agréées (numeroImmatriculation IS NULL)
        unions.forEach(u -> {
            if (u.getNumeroImmatriculation() == null) {
                ReferentielItemDTO item = new ReferentielItemDTO();
                item.setId(u.getId());
                item.setType("UNION");
                item.setNom(u.getIntitule());
                item.setCode(u.getCode());
                item.setAbbreviation(u.getAbreviation());
                item.setEstAgreee(false);
                items.add(item);
            }
        });

        // Ajouter les fédérations non agréées (numeroImmatriculation IS NULL)
        federations.forEach(f -> {
            if (f.getNumeroImmatriculation() == null) {
                ReferentielItemDTO item = new ReferentielItemDTO();
                item.setId(f.getId());
                item.setType("FEDERATION");
                item.setNom(f.getNom());
                item.setCode(f.getCode());
                item.setEstAgreee(false);
                items.add(item);
            }
        });

        // Appliquer les filtres
        List<ReferentielItemDTO> filtered = items;

        if (type != null && !type.isEmpty()) {
            final String typeFilter = type;
            filtered = filtered.stream()
                    .filter(item -> item.getType().equalsIgnoreCase(typeFilter))
                    .toList();
        }

        if (nom != null && !nom.isEmpty()) {
            final String nomFilter = nom.toLowerCase();
            filtered = filtered.stream()
                    .filter(item -> item.getNom().toLowerCase().contains(nomFilter))
                    .toList();
        }

        // Créer une page à partir de la liste combinée et filtrée
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), filtered.size());
        List<ReferentielItemDTO> pagedItems = filtered.subList(start, end);

        // Compter les éléments pour les stats
        long mutuelsCount = mutuelles.size();
        long unionsCount = unions.stream().filter(u -> u.getNumeroImmatriculation() == null).count();
        long federationsCount = federations.stream().filter(f -> f.getNumeroImmatriculation() == null).count();

        // Créer la réponse avec les stats
        Page<ReferentielItemDTO> page = new org.springframework.data.domain.PageImpl<>(pagedItems, pageable,
                filtered.size());
        ReferentielStatsDTO stats = new ReferentielStatsDTO(mutuelsCount, federationsCount, unionsCount);

        return new ReferentielPageDTO(page, stats);
    }

    private InitiativeMutualisteResponse mapToResponse(Mutuelle mutuelle) {
        InitiativeMutualisteResponse response = new InitiativeMutualisteResponse();
        response.setId(mutuelle.getId());
        response.setCode(mutuelle.getCode());
        response.setNom(mutuelle.getNom());
        response.setAbbreviation(mutuelle.getAbbreviation());
        response.setCategorie(mutuelle.getCategorie());
        response.setMail(mutuelle.getMail());
        response.setAdresse(mutuelle.getAdresse());
        response.setTelephone(mutuelle.getTelephone());
        response.setSiteWeb(mutuelle.getSiteWeb());
        response.setStatut(mutuelle.getStatut() != null ? mutuelle.getStatut().toString() : null);
        response.setEstAgreee(mutuelle.getEstAgreee());
        response.setMontantCotisation(mutuelle.getMontantCotisation());
        response.setDureeObservationMois(mutuelle.getDureeObservationMois());
        response.setAlerteNombreContact(mutuelle.getAlerteNombreContact());
        response.setAlerteNombreMandatParPersonne(mutuelle.getAlerteNombreMandatParPersonne());
        response.setAlerteDureePenaliteJours(mutuelle.getAlerteDureePenaliteJours());

        // Mapper les relations
        if (mutuelle.getRegion() != null) {
            RegionDTO regionDTO = new RegionDTO();
            regionDTO.setId(mutuelle.getRegion().getId().toString());
            regionDTO.setNom(mutuelle.getRegion().getNom());
            response.setRegion(regionDTO);
        }

        if (mutuelle.getProvince() != null) {
            ProvinceDTO provinceDTO = new ProvinceDTO();
            provinceDTO.setId(mutuelle.getProvince().getId().toString());
            provinceDTO.setNom(mutuelle.getProvince().getNom());
            response.setProvince(provinceDTO);
        }

        if (mutuelle.getCommune() != null) {
            CommuneDTO communeDTO = new CommuneDTO();
            communeDTO.setId(mutuelle.getCommune().getId().toString());
            communeDTO.setNom(mutuelle.getCommune().getNom());
            response.setCommune(communeDTO);
        }

        if (mutuelle.getStructureAccompagnement() != null) {
            com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.dto.StructureAccompagnementDTO structureDTO = new com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.dto.StructureAccompagnementDTO();
            structureDTO.setId(mutuelle.getStructureAccompagnement().getId().toString());
            structureDTO.setRaisonSociale(mutuelle.getStructureAccompagnement().getRaisonSociale());
            response.setStructureAccompagnement(structureDTO);
        }

        return response;
    }
}
