package com.example.gestionmutuelles.centre_sante;

import com.example.gestionmutuelles.Entity.CentreSante;
import com.example.gestionmutuelles.Entity.Commune;
import com.example.gestionmutuelles.Entity.Localite;
import com.example.gestionmutuelles.Entity.Province;
import com.example.gestionmutuelles.Entity.Region;
import com.example.gestionmutuelles.Enum.StatutCentreSante;
import com.example.gestionmutuelles.Enum.TypeCentreSante;
import com.example.gestionmutuelles.centre_sante.dto.CentreSanteRequest;
import com.example.gestionmutuelles.centre_sante.dto.CentreSanteResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.repository.CommuneRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.repository.ProvinceRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.repository.RegionRepository;
import com.example.gestionmutuelles.Mutuelle.Localite.Repository.LocaliteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CentreSanteService {

    private final CentreSanteRepository centreSanteRepository;
    private final RegionRepository regionRepository;
    private final ProvinceRepository provinceRepository;
    private final CommuneRepository communeRepository;
    private final LocaliteRepository localiteRepository;

    public CentreSanteService(
            CentreSanteRepository centreSanteRepository,
            RegionRepository regionRepository,
            ProvinceRepository provinceRepository,
            CommuneRepository communeRepository,
            LocaliteRepository localiteRepository) {
        this.centreSanteRepository = centreSanteRepository;
        this.regionRepository = regionRepository;
        this.provinceRepository = provinceRepository;
        this.communeRepository = communeRepository;
        this.localiteRepository = localiteRepository;
    }

    // Créer un centre de santé
    @Transactional
    public CentreSanteResponse createCentreSante(CentreSanteRequest request) {
        // Vérifier si le code existe déjà
        centreSanteRepository.findByCodeAndDeletedAtIsNull(request.code())
                .ifPresent(existing -> {
                    throw new RuntimeException("Un centre de santé avec ce code existe déjà");
                });

        CentreSante centreSante = new CentreSante();
        centreSante.setNom(request.nom());
        centreSante.setCode(request.code());
        centreSante.setType(request.type());
        centreSante.setStatut(request.statut());

        // Affecter les relations géographiques si fournies
        if (request.regionId() != null) {
            Region region = regionRepository.findById(request.regionId())
                    .orElseThrow(() -> new RuntimeException("Région non trouvée"));
            centreSante.setRegion(region);
        }

        if (request.provinceId() != null) {
            Province province = provinceRepository.findById(request.provinceId())
                    .orElseThrow(() -> new RuntimeException("Province non trouvée"));
            centreSante.setProvince(province);
        }

        if (request.communeId() != null) {
            Commune commune = communeRepository.findById(request.communeId())
                    .orElseThrow(() -> new RuntimeException("Commune non trouvée"));
            centreSante.setCommune(commune);
        }

        if (request.localiteId() != null) {
            Localite localite = localiteRepository.findById(request.localiteId())
                    .orElseThrow(() -> new RuntimeException("Localité non trouvée"));
            centreSante.setLocalite(localite);
        }

        centreSante.setLongitude(request.longitude());
        centreSante.setLatitude(request.latitude());
        centreSante.setTelephone(request.telephone());
        centreSante.setEmail(request.email());

        CentreSante saved = centreSanteRepository.save(centreSante);
        return CentreSanteResponse.fromEntity(saved);
    }

    // Récupérer tous les centres de santé
    public List<CentreSanteResponse> getAllCentresSante() {
        return centreSanteRepository.findAllByDeletedAtIsNull()
                .stream()
                .map(CentreSanteResponse::fromEntity)
                .collect(Collectors.toList());
    }

    // Récupérer avec pagination
    public Page<CentreSanteResponse> getAllCentresSante(Pageable pageable) {
        return centreSanteRepository.findAllByDeletedAtIsNull(pageable)
                .map(CentreSanteResponse::fromEntity);
    }

    // Récupérer un centre de santé par ID
    public CentreSanteResponse getCentreSanteById(UUID id) {
        CentreSante centreSante = centreSanteRepository.findById(id)
                .filter(c -> c.getDeletedAt() == null)
                .orElseThrow(() -> new RuntimeException("Centre de santé non trouvé"));
        return CentreSanteResponse.fromEntity(centreSante);
    }

    // Récupérer par code
    public CentreSanteResponse getCentreSanteByCode(String code) {
        CentreSante centreSante = centreSanteRepository.findByCodeAndDeletedAtIsNull(code)
                .orElseThrow(() -> new RuntimeException("Centre de santé non trouvé"));
        return CentreSanteResponse.fromEntity(centreSante);
    }

    // Mettre à jour un centre de santé
    @Transactional
    public CentreSanteResponse updateCentreSante(UUID id, CentreSanteRequest request) {
        CentreSante centreSante = centreSanteRepository.findById(id)
                .filter(c -> c.getDeletedAt() == null)
                .orElseThrow(() -> new RuntimeException("Centre de santé non trouvé"));

        // Vérifier si le code est déjà utilisé par un autre centre
        if (!centreSante.getCode().equals(request.code())) {
            centreSanteRepository.findByCodeAndDeletedAtIsNull(request.code())
                    .ifPresent(existing -> {
                        throw new RuntimeException("Un centre de santé avec ce code existe déjà");
                    });
        }

        centreSante.setNom(request.nom());
        centreSante.setCode(request.code());
        centreSante.setType(request.type());
        centreSante.setStatut(request.statut());

        // Mise à jour des relations géographiques
        if (request.regionId() != null) {
            Region region = regionRepository.findById(request.regionId())
                    .orElseThrow(() -> new RuntimeException("Région non trouvée"));
            centreSante.setRegion(region);
        } else {
            centreSante.setRegion(null);
        }

        if (request.provinceId() != null) {
            Province province = provinceRepository.findById(request.provinceId())
                    .orElseThrow(() -> new RuntimeException("Province non trouvée"));
            centreSante.setProvince(province);
        } else {
            centreSante.setProvince(null);
        }

        if (request.communeId() != null) {
            Commune commune = communeRepository.findById(request.communeId())
                    .orElseThrow(() -> new RuntimeException("Commune non trouvée"));
            centreSante.setCommune(commune);
        } else {
            centreSante.setCommune(null);
        }

        if (request.localiteId() != null) {
            Localite localite = localiteRepository.findById(request.localiteId())
                    .orElseThrow(() -> new RuntimeException("Localité non trouvée"));
            centreSante.setLocalite(localite);
        } else {
            centreSante.setLocalite(null);
        }

        centreSante.setLongitude(request.longitude());
        centreSante.setLatitude(request.latitude());
        centreSante.setTelephone(request.telephone());
        centreSante.setEmail(request.email());

        CentreSante updated = centreSanteRepository.save(centreSante);
        return CentreSanteResponse.fromEntity(updated);
    }

    // Supprimer un centre de santé (soft delete)
    @Transactional
    public void deleteCentreSante(UUID id) {
        CentreSante centreSante = centreSanteRepository.findById(id)
                .filter(c -> c.getDeletedAt() == null)
                .orElseThrow(() -> new RuntimeException("Centre de santé non trouvé"));

        centreSante.setDeletedAt(LocalDateTime.now());
        centreSanteRepository.save(centreSante);
    }

    // Rechercher par type
    public List<CentreSanteResponse> getCentresSanteByType(TypeCentreSante type) {
        return centreSanteRepository.findByTypeAndDeletedAtIsNull(type)
                .stream()
                .map(CentreSanteResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public Page<CentreSanteResponse> getCentresSanteByType(TypeCentreSante type, Pageable pageable) {
        return centreSanteRepository.findByTypeAndDeletedAtIsNull(type, pageable)
                .map(CentreSanteResponse::fromEntity);
    }

    // Rechercher par statut
    public List<CentreSanteResponse> getCentresSanteByStatut(StatutCentreSante statut) {
        return centreSanteRepository.findByStatutAndDeletedAtIsNull(statut)
                .stream()
                .map(CentreSanteResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public Page<CentreSanteResponse> getCentresSanteByStatut(StatutCentreSante statut, Pageable pageable) {
        return centreSanteRepository.findByStatutAndDeletedAtIsNull(statut, pageable)
                .map(CentreSanteResponse::fromEntity);
    }

    // Rechercher par région
    public List<CentreSanteResponse> getCentresSanteByRegion(UUID regionId) {
        return centreSanteRepository.findByRegionIdAndDeletedAtIsNull(regionId)
                .stream()
                .map(CentreSanteResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public Page<CentreSanteResponse> getCentresSanteByRegion(UUID regionId, Pageable pageable) {
        return centreSanteRepository.findByRegionIdAndDeletedAtIsNull(regionId, pageable)
                .map(CentreSanteResponse::fromEntity);
    }

    // Rechercher par nom
    public List<CentreSanteResponse> searchCentresSanteByNom(String nom) {
        return centreSanteRepository.searchByNom(nom)
                .stream()
                .map(CentreSanteResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public Page<CentreSanteResponse> searchCentresSanteByNom(String nom, Pageable pageable) {
        return centreSanteRepository.searchByNom(nom, pageable)
                .map(CentreSanteResponse::fromEntity);
    }

    // Recherche combinée
    public Page<CentreSanteResponse> searchCentresSante(
            TypeCentreSante type,
            StatutCentreSante statut,
            UUID regionId,
            String nom,
            Pageable pageable) {
        return centreSanteRepository.searchCentres(type, statut, regionId, nom, pageable)
                .map(CentreSanteResponse::fromEntity);
    }

    // Statistiques
    public long countTotalCentres() {
        return centreSanteRepository.countByDeletedAtIsNull();
    }

    public long countByType(TypeCentreSante type) {
        return centreSanteRepository.countByTypeAndDeletedAtIsNull(type);
    }

    public long countByStatut(StatutCentreSante statut) {
        return centreSanteRepository.countByStatutAndDeletedAtIsNull(statut);
    }

    public long countByRegion(UUID regionId) {
        return centreSanteRepository.countByRegionIdAndDeletedAtIsNull(regionId);
    }
}
