package com.example.gestionmutuelles.Public.Controller;

import com.example.gestionmutuelles.Entity.Commune;
import com.example.gestionmutuelles.Entity.Federation;
import com.example.gestionmutuelles.Entity.Province;
import com.example.gestionmutuelles.Entity.Region;
import com.example.gestionmutuelles.Entity.Union;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.repository.CommuneRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.Repository.FederationRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.repository.ProvinceRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.repository.RegionRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.Repository.UnionRepository;
import com.example.gestionmutuelles.Public.DTO.PublicCommuneDTO;
import com.example.gestionmutuelles.Public.DTO.PublicFederationDTO;
import com.example.gestionmutuelles.Public.DTO.PublicProvinceDTO;
import com.example.gestionmutuelles.Public.DTO.PublicUnionDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller PUBLIC pour les référentiels géographiques et organisationnels
 * Accessible sans authentification - utilisé pour les formulaires publics
 */
@RestController
@RequestMapping("/api/public/referentiels")
@CrossOrigin(origins = "*")
public class ReferentielPublicController {

    private final RegionRepository regionRepository;
    private final ProvinceRepository provinceRepository;
    private final CommuneRepository communeRepository;
    private final UnionRepository unionRepository;
    private final FederationRepository federationRepository;

    public ReferentielPublicController(
            RegionRepository regionRepository,
            ProvinceRepository provinceRepository,
            CommuneRepository communeRepository,
            UnionRepository unionRepository,
            FederationRepository federationRepository) {
        this.regionRepository = regionRepository;
        this.provinceRepository = provinceRepository;
        this.communeRepository = communeRepository;
        this.unionRepository = unionRepository;
        this.federationRepository = federationRepository;
    }

    /**
     * Récupère la liste complète des régions
     * GET /api/public/referentiels/regions
     */
    @GetMapping("/regions")
    public ResponseEntity<Map<String, Object>> getAllRegions() {
        try {
            List<Region> regions = regionRepository.findAll();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", regions);
            response.put("total", regions.size());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération des régions");
            error.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    /**
     * Récupère la liste complète des provinces
     * GET /api/public/referentiels/provinces
     */
    @GetMapping("/provinces")
    public ResponseEntity<Map<String, Object>> getAllProvinces() {
        try {
            List<Province> provinces = provinceRepository.findAll();
            List<PublicProvinceDTO> provinceDTOs = provinces.stream()
                    .map(this::mapProvinceToDTO)
                    .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", provinceDTOs);
            response.put("total", provinceDTOs.size());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération des provinces");
            error.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    /**
     * Récupère la liste complète des communes
     * GET /api/public/referentiels/communes
     */
    @GetMapping("/communes")
    public ResponseEntity<Map<String, Object>> getAllCommunes() {
        try {
            List<Commune> communes = communeRepository.findAll();
            List<PublicCommuneDTO> communeDTOs = communes.stream()
                    .map(this::mapCommuneToDTO)
                    .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", communeDTOs);
            response.put("total", communeDTOs.size());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération des communes");
            error.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    /**
     * Récupère la liste complète des unions
     * GET /api/public/referentiels/unions
     */
    @GetMapping("/unions")
    public ResponseEntity<Map<String, Object>> getAllUnions() {
        try {
            List<Union> unions = unionRepository.findAll();
            List<PublicUnionDTO> unionDTOs = unions.stream()
                    .filter(Union::getStatut) // Seulement les unions actives
                    .map(this::mapUnionToDTO)
                    .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", unionDTOs);
            response.put("total", unionDTOs.size());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération des unions");
            error.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    /**
     * Récupère la liste complète des fédérations
     * GET /api/public/referentiels/federations
     */
    @GetMapping("/federations")
    public ResponseEntity<Map<String, Object>> getAllFederations() {
        try {
            List<Federation> federations = federationRepository.findAll();
            List<PublicFederationDTO> federationDTOs = federations.stream()
                    .map(this::mapFederationToDTO)
                    .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", federationDTOs);
            response.put("total", federationDTOs.size());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération des fédérations");
            error.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    /**
     * Mapper Province vers PublicProvinceDTO avec relation region
     */
    private PublicProvinceDTO mapProvinceToDTO(Province province) {
        PublicProvinceDTO dto = new PublicProvinceDTO();
        dto.setId(province.getId());
        dto.setNom(province.getNom());
        dto.setCode(province.getCode());
        dto.setCreatedAt(province.getCreatedAt());
        dto.setUpdatedAt(province.getUpdatedAt());

        if (province.getRegion() != null) {
            PublicProvinceDTO.RegionDTO regionDTO = new PublicProvinceDTO.RegionDTO();
            regionDTO.setId(province.getRegion().getId());
            regionDTO.setNom(province.getRegion().getNom());
            dto.setRegion(regionDTO);
        }

        return dto;
    }

    /**
     * Mapper Commune vers PublicCommuneDTO avec relation province
     */
    private PublicCommuneDTO mapCommuneToDTO(Commune commune) {
        PublicCommuneDTO dto = new PublicCommuneDTO();
        dto.setId(commune.getId());
        dto.setNom(commune.getNom());
        dto.setCode(commune.getCode());
        dto.setCreatedAt(commune.getCreatedAt());
        dto.setUpdatedAt(commune.getUpdatedAt());

        if (commune.getProvince() != null) {
            PublicCommuneDTO.ProvinceDTO provinceDTO = new PublicCommuneDTO.ProvinceDTO();
            provinceDTO.setId(commune.getProvince().getId());
            provinceDTO.setNom(commune.getProvince().getNom());
            dto.setProvince(provinceDTO);
        }

        return dto;
    }

    /**
     * Mapper Union vers PublicUnionDTO avec relation région et fédération
     */
    private PublicUnionDTO mapUnionToDTO(Union union) {
        PublicUnionDTO dto = new PublicUnionDTO();
        dto.setId(union.getId());
        dto.setCode(union.getCode());
        dto.setIntitule(union.getIntitule());
        dto.setAbreviation(union.getAbreviation());
        dto.setTelephone(union.getTelephone());
        dto.setEmail(union.getEmail());
        dto.setAdresse(union.getAdresse());
        dto.setCreatedAt(union.getCreatedAt());
        dto.setUpdatedAt(union.getUpdatedAt());

        // Charger les informations de la région
        if (union.getRegionId() != null) {
            regionRepository.findById(union.getRegionId()).ifPresent(region -> {
                PublicUnionDTO.RegionDTO regionDTO = new PublicUnionDTO.RegionDTO();
                regionDTO.setId(region.getId());
                regionDTO.setNom(region.getNom());
                regionDTO.setCode(region.getCode());
                dto.setRegion(regionDTO);
            });
        }

        // Charger les informations de la fédération
        if (union.getFederationId() != null) {
            federationRepository.findById(union.getFederationId()).ifPresent(federation -> {
                PublicUnionDTO.FederationDTO federationDTO = new PublicUnionDTO.FederationDTO();
                federationDTO.setId(federation.getId());
                federationDTO.setNom(federation.getNom());
                federationDTO.setCode(federation.getCode());
                dto.setFederation(federationDTO);
            });
        }

        return dto;
    }

    /**
     * Mapper Federation vers PublicFederationDTO
     */
    private PublicFederationDTO mapFederationToDTO(Federation federation) {
        PublicFederationDTO dto = new PublicFederationDTO();
        dto.setId(federation.getId());
        dto.setCode(federation.getCode());
        dto.setNom(federation.getNom());
        dto.setSigle(federation.getSigle());
        dto.setTelephone(federation.getTelephone());
        dto.setEmail(federation.getEmail());
        dto.setAdresse(federation.getAdresse());
        dto.setCreatedAt(federation.getCreatedAt());
        dto.setUpdatedAt(federation.getUpdatedAt());

        return dto;
    }
}
