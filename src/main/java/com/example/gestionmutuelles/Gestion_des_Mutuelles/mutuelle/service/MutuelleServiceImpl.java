package com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.service;

import com.example.gestionmutuelles.Entity.*;
import com.example.gestionmutuelles.Enum.StatutMutuelle;
import com.example.gestionmutuelles.Enum.TypeMutuelle;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.dto.*;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.repository.RegionRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.repository.ProvinceRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.repository.CommuneRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.Repository.UnionRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.structure_accompagnement.repository.StructureAccompagnementRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class MutuelleServiceImpl implements MutuelleService {

    private final MutuelleRepository mutuelleRepository;
    private final RegionRepository regionRepository;
    private final ProvinceRepository provinceRepository;
    private final CommuneRepository communeRepository;
    private final UnionRepository unionRepository;
    private final StructureAccompagnementRepository structureAccompagnementRepository;

    public MutuelleServiceImpl(MutuelleRepository mutuelleRepository,
            RegionRepository regionRepository,
            ProvinceRepository provinceRepository,
            CommuneRepository communeRepository,
            UnionRepository unionRepository,
            StructureAccompagnementRepository structureAccompagnementRepository) {
        this.mutuelleRepository = mutuelleRepository;
        this.regionRepository = regionRepository;
        this.provinceRepository = provinceRepository;
        this.communeRepository = communeRepository;
        this.unionRepository = unionRepository;
        this.structureAccompagnementRepository = structureAccompagnementRepository;
    }

    @Override
    public MutuelleResponse creerMutuelle(MutuelleCreateRequest request) {
        // Validation conditionnelle du code basée sur estAgreee
        Boolean estAgreee = request.getEstAgreee() != null ? request.getEstAgreee() : false;

        if (estAgreee) {
            // Si estAgreee est true, le code est REQUIS
            if (request.getCode() == null || request.getCode().trim().isEmpty()) {
                throw new IllegalArgumentException("Le code est obligatoire pour une mutuelle agréée");
            }
            // Vérifier l'unicité du code
            if (mutuelleRepository.existsByCode(request.getCode())) {
                throw new IllegalArgumentException("Une mutuelle avec ce code existe déjà");
            }
        } else {
            // Si estAgreee est false, le code ne doit pas être renseigné
            if (request.getCode() != null && !request.getCode().trim().isEmpty()) {
                throw new IllegalArgumentException("Le code ne doit pas être renseigné pour une mutuelle non agréée");
            }
        }

        Mutuelle mutuelle = new Mutuelle();
        mutuelle.setCode(estAgreee ? request.getCode() : null);
        mutuelle.setNom(request.getNom());
        mutuelle.setAbbreviation(request.getAbbreviation());
        mutuelle.setMail(request.getMail());
        mutuelle.setAdresse(request.getAdresse());
        mutuelle.setTelephone(request.getTelephone());
        mutuelle.setSiteWeb(request.getSiteWeb());
        mutuelle.setType(request.getType());

        // Mettre à jour la catégorie uniquement si le type est INITIATIVE_MUTUALISTE
        if (TypeMutuelle.INITIATIVE_MUTUALISTE == request.getType()) {
            mutuelle.setCategorie(request.getCategorie());
        } else {
            mutuelle.setCategorie(null);
        }

        // Charger l'union si fournie
        if (request.getUnionId() != null && !request.getUnionId().isEmpty()) {
            Union union = unionRepository.findById(UUID.fromString(request.getUnionId()))
                    .orElseThrow(() -> new IllegalArgumentException("Union non trouvée"));
            mutuelle.setUnion(union);
        }

        mutuelle.setMontantCotisation(request.getMontantCotisation());

        // Charger la région (obligatoire)
        if (request.getRegionId() == null || request.getRegionId().isEmpty()) {
            throw new IllegalArgumentException("La région est obligatoire");
        }
        Region region = regionRepository.findById(UUID.fromString(request.getRegionId()))
                .orElseThrow(() -> new IllegalArgumentException("Région non trouvée"));
        mutuelle.setRegion(region);

        // Charger la province si fournie
        if (request.getProvinceId() != null && !request.getProvinceId().isEmpty()) {
            Province province = provinceRepository.findById(UUID.fromString(request.getProvinceId()))
                    .orElseThrow(() -> new IllegalArgumentException("Province non trouvée"));
            mutuelle.setProvince(province);
        }

        // Charger la commune si fournie
        if (request.getCommuneId() != null && !request.getCommuneId().isEmpty()) {
            Commune commune = communeRepository.findById(UUID.fromString(request.getCommuneId()))
                    .orElseThrow(() -> new IllegalArgumentException("Commune non trouvée"));
            mutuelle.setCommune(commune);
        }

        // Charger la structure d'accompagnement si fournie
        if (request.getStructureAccompagnementId() != null && !request.getStructureAccompagnementId().isEmpty()) {
            StructureAccompagnement structure = structureAccompagnementRepository
                    .findById(UUID.fromString(request.getStructureAccompagnementId()))
                    .orElseThrow(() -> new IllegalArgumentException("Structure d'accompagnement non trouvée"));
            mutuelle.setStructureAccompagnement(structure);
        }

        mutuelle.setDureeObservationMois(request.getDureeObservationMois());
        mutuelle.setAlerteNombreContact(request.getAlerteNombreContact());
        mutuelle.setAlerteNombreMandatParPersonne(
                request.getAlerteNombreMandatParPersonne() != null ? request.getAlerteNombreMandatParPersonne() : 2);
        mutuelle.setAlerteDureePenaliteJours(request.getAlerteDureePenaliteJours());
        mutuelle.setStatut(request.getStatut() != null ? request.getStatut() : StatutMutuelle.ACTIVE);
        mutuelle.setEstAgreee(request.getEstAgreee() != null ? request.getEstAgreee() : false);

        mutuelle = mutuelleRepository.save(mutuelle);
        // Recharger avec toutes les relations pour la réponse
        mutuelle = mutuelleRepository.findByIdWithRelations(mutuelle.getId())
                .orElseThrow(() -> new IllegalStateException("Erreur lors de la récupération de la mutuelle"));
        return mapToResponse(mutuelle);
    }

    @Override
    public MutuelleResponse modifierMutuelle(String id, MutuelleUpdateRequest request) {
        Mutuelle mutuelle = mutuelleRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new IllegalArgumentException("Mutuelle non trouvée"));

        // Validation conditionnelle du code basée sur estAgreee
        Boolean estAgreee = request.getEstAgreee() != null ? request.getEstAgreee() : mutuelle.getEstAgreee();

        if (request.getCode() != null) {
            if (estAgreee) {
                // Si estAgreee est true, le code est REQUIS
                if (request.getCode().trim().isEmpty()) {
                    throw new IllegalArgumentException("Le code est obligatoire pour une mutuelle agréée");
                }
                // Vérifier l'unicité du code (sauf si c'est le code existant)
                if (!request.getCode().equals(mutuelle.getCode())
                        && mutuelleRepository.existsByCode(request.getCode())) {
                    throw new IllegalArgumentException("Une mutuelle avec ce code existe déjà");
                }
                mutuelle.setCode(request.getCode());
            } else {
                // Si estAgreee est false, le code ne doit pas être renseigné
                if (!request.getCode().trim().isEmpty()) {
                    throw new IllegalArgumentException(
                            "Le code ne doit pas être renseigné pour une mutuelle non agréée");
                }
                mutuelle.setCode(null);
            }
        } else if (request.getEstAgreee() != null) {
            // Si estAgreee est changé mais pas le code fourni
            if (request.getEstAgreee()) {
                // Passage à agréée : le code existant doit être non vide
                if (mutuelle.getCode() == null || mutuelle.getCode().trim().isEmpty()) {
                    throw new IllegalArgumentException("Le code est obligatoire pour une mutuelle agréée");
                }
            } else {
                // Passage à non agréée : supprime le code
                mutuelle.setCode(null);
            }
        }

        if (request.getNom() != null)
            mutuelle.setNom(request.getNom());
        if (request.getAbbreviation() != null)
            mutuelle.setAbbreviation(request.getAbbreviation());
        if (request.getMail() != null)
            mutuelle.setMail(request.getMail());
        if (request.getAdresse() != null)
            mutuelle.setAdresse(request.getAdresse());
        if (request.getTelephone() != null)
            mutuelle.setTelephone(request.getTelephone());
        if (request.getSiteWeb() != null)
            mutuelle.setSiteWeb(request.getSiteWeb());
        if (request.getType() != null)
            mutuelle.setType(request.getType());

        // Mettre à jour la catégorie uniquement si le type est INITIATIVE_MUTUALISTE
        if (request.getType() != null) {
            if (TypeMutuelle.INITIATIVE_MUTUALISTE == request.getType()) {
                if (request.getCategorie() != null) {
                    mutuelle.setCategorie(request.getCategorie());
                }
            } else {
                mutuelle.setCategorie(null);
            }
        } else if (mutuelle.getType() == TypeMutuelle.INITIATIVE_MUTUALISTE && request.getCategorie() != null) {
            // Si le type n'est pas modifié mais la mutuelle est INITIATIVE_MUTUALISTE et
            // categorie est fournie
            mutuelle.setCategorie(request.getCategorie());
        }

        // Union : null ou vide = supprimer la relation
        if (request.getUnionId() == null || request.getUnionId().isEmpty()) {
            mutuelle.setUnion(null);
        } else {
            Union union = unionRepository.findById(UUID.fromString(request.getUnionId()))
                    .orElseThrow(() -> new IllegalArgumentException("Union non trouvée"));
            mutuelle.setUnion(union);
        }

        if (request.getMontantCotisation() != null)
            mutuelle.setMontantCotisation(request.getMontantCotisation());

        // Region : OBLIGATOIRE (ne peut pas être null)
        if (request.getRegionId() != null) {
            if (request.getRegionId().isEmpty()) {
                throw new IllegalArgumentException("La région est obligatoire et ne peut pas être vide");
            }
            Region region = regionRepository.findById(UUID.fromString(request.getRegionId()))
                    .orElseThrow(() -> new IllegalArgumentException("Région non trouvée"));
            mutuelle.setRegion(region);
        }

        // Province : null ou vide = supprimer la relation
        if (request.getProvinceId() == null || request.getProvinceId().isEmpty()) {
            mutuelle.setProvince(null);
        } else {
            Province province = provinceRepository.findById(UUID.fromString(request.getProvinceId()))
                    .orElseThrow(() -> new IllegalArgumentException("Province non trouvée"));
            mutuelle.setProvince(province);
        }

        // Commune : null ou vide = supprimer la relation
        if (request.getCommuneId() == null || request.getCommuneId().isEmpty()) {
            mutuelle.setCommune(null);
        } else {
            Commune commune = communeRepository.findById(UUID.fromString(request.getCommuneId()))
                    .orElseThrow(() -> new IllegalArgumentException("Commune non trouvée"));
            mutuelle.setCommune(commune);
        }

        // Structure d'accompagnement : null ou vide = supprimer la relation
        if (request.getStructureAccompagnementId() == null || request.getStructureAccompagnementId().isEmpty()) {
            mutuelle.setStructureAccompagnement(null);
        } else {
            StructureAccompagnement structure = structureAccompagnementRepository
                    .findById(UUID.fromString(request.getStructureAccompagnementId()))
                    .orElseThrow(() -> new IllegalArgumentException("Structure d'accompagnement non trouvée"));
            mutuelle.setStructureAccompagnement(structure);
        }

        if (request.getDureeObservationMois() != null)
            mutuelle.setDureeObservationMois(request.getDureeObservationMois());
        if (request.getAlerteNombreContact() != null)
            mutuelle.setAlerteNombreContact(request.getAlerteNombreContact());
        if (request.getAlerteNombreMandatParPersonne() != null)
            mutuelle.setAlerteNombreMandatParPersonne(request.getAlerteNombreMandatParPersonne());
        if (request.getAlerteDureePenaliteJours() != null)
            mutuelle.setAlerteDureePenaliteJours(request.getAlerteDureePenaliteJours());
        if (request.getStatut() != null)
            mutuelle.setStatut(request.getStatut());
        if (request.getEstAgreee() != null)
            mutuelle.setEstAgreee(request.getEstAgreee());

        mutuelle = mutuelleRepository.save(mutuelle);
        // Recharger avec toutes les relations pour la réponse
        mutuelle = mutuelleRepository.findByIdWithRelations(mutuelle.getId())
                .orElseThrow(() -> new IllegalStateException("Erreur lors de la récupération de la mutuelle"));
        return mapToResponse(mutuelle);
    }

    @Override
    public MutuelleResponse toggleStatutMutuelle(String id) {
        Mutuelle mutuelle = mutuelleRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new IllegalArgumentException("Mutuelle non trouvée"));

        // Inverser le statut : ACTIVE -> INACTIVE et vice versa
        if (mutuelle.getStatut() == StatutMutuelle.ACTIVE) {
            mutuelle.setStatut(StatutMutuelle.INACTIVE);
        } else {
            mutuelle.setStatut(StatutMutuelle.ACTIVE);
        }

        mutuelle = mutuelleRepository.save(mutuelle);
        // Recharger avec toutes les relations pour la réponse
        mutuelle = mutuelleRepository.findByIdWithRelations(mutuelle.getId())
                .orElseThrow(() -> new IllegalStateException("Erreur lors de la récupération de la mutuelle"));
        return mapToResponse(mutuelle);
    }

    @Override
    @Transactional(readOnly = true)
    public MutuelleResponse getMutuelle(String id) {
        Mutuelle mutuelle = mutuelleRepository.findByIdWithRelations(UUID.fromString(id))
                .orElseThrow(() -> new IllegalArgumentException("Mutuelle non trouvée"));
        return mapToResponse(mutuelle);
    }

    @Override
    @Transactional(readOnly = true)
    public MutuellesListResponse listerMutuelles(UUID regionId, UUID unionId, String estAgreee, UUID structureId,
            String code, String nom, String type, Pageable pageable) {
        // Convertir estAgreee String en Boolean
        Boolean estAgreeBool = null;
        if (estAgreee != null && !estAgreee.isEmpty()) {
            estAgreeBool = Boolean.parseBoolean(estAgreee);
        }

        // Convertir type String en TypeMutuelle enum
        TypeMutuelle typeMutuelle = (type != null && !type.isEmpty()) ? TypeMutuelle.valueOf(type.toUpperCase()) : null;

        // Récupérer les mutuelles paginées (le repository exclut déjà les
        // INITIATIVE_MUTUALISTE)
        Page<MutuelleResponse> page = mutuelleRepository
                .findByFilters(regionId, unionId, estAgreeBool, structureId, code, nom, typeMutuelle, pageable)
                .map(this::mapToResponse);

        // Calculer les statistiques (sans filtres pour avoir les stats globales)
        MutuellesListResponse.Stats stats = calculerStats();

        return new MutuellesListResponse(stats, page);
    }

    /**
     * Calcule les statistiques des mutuelles (COMMUNAUTAIRE + PROFESSIONNELLE
     * uniquement)
     */
    private MutuellesListResponse.Stats calculerStats() {
        MutuellesListResponse.Stats stats = new MutuellesListResponse.Stats();

        // Récupérer toutes les mutuelles COMMUNAUTAIRE et PROFESSIONNELLE
        List<Mutuelle> mutuelles = mutuelleRepository.findAll()
                .stream()
                .filter(m -> m.getType() == TypeMutuelle.COMMUNAUTAIRE || m.getType() == TypeMutuelle.PROFESSIONNELLE)
                .toList();

        // Total général
        stats.setTotalMutuelles(mutuelles.size());

        // Statistiques COMMUNAUTAIRE
        List<Mutuelle> communautaires = mutuelles.stream()
                .filter(m -> m.getType() == TypeMutuelle.COMMUNAUTAIRE)
                .toList();
        MutuellesListResponse.TypeStats communautaireStats = new MutuellesListResponse.TypeStats();
        communautaireStats.setTotal(communautaires.size());
        communautaireStats.setAgreees(communautaires.stream().filter(Mutuelle::getEstAgreee).count());
        communautaireStats.setNonAgreees(communautaires.size() - communautaireStats.getAgreees());
        stats.setCommunautaire(communautaireStats);

        // Statistiques PROFESSIONNELLE
        List<Mutuelle> professionnelles = mutuelles.stream()
                .filter(m -> m.getType() == TypeMutuelle.PROFESSIONNELLE)
                .toList();
        MutuellesListResponse.TypeStats professionnelleStats = new MutuellesListResponse.TypeStats();
        professionnelleStats.setTotal(professionnelles.size());
        professionnelleStats.setAgreees(professionnelles.stream().filter(Mutuelle::getEstAgreee).count());
        professionnelleStats.setNonAgreees(professionnelles.size() - professionnelleStats.getAgreees());
        stats.setProfessionnelle(professionnelleStats);

        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MutuelleResponse> listerToutesMutuelles() {
        return mutuelleRepository.findAllExcludingInitiativeMutualiste()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private MutuelleResponse mapToResponse(Mutuelle mutuelle) {
        MutuelleResponse response = new MutuelleResponse();
        response.setId(mutuelle.getId().toString());
        response.setCode(mutuelle.getCode());
        response.setNom(mutuelle.getNom());
        response.setAbbreviation(mutuelle.getAbbreviation());
        response.setMail(mutuelle.getMail());
        response.setAdresse(mutuelle.getAdresse());
        response.setTelephone(mutuelle.getTelephone());
        response.setSiteWeb(mutuelle.getSiteWeb());
        response.setType(mutuelle.getType());
        response.setCategorie(mutuelle.getCategorie());

        // Mapper Union (peut être null)
        if (mutuelle.getUnion() != null) {
            UnionDTO unionDTO = new UnionDTO();
            unionDTO.setId(mutuelle.getUnion().getId().toString());
            unionDTO.setCode(mutuelle.getUnion().getCode());
            unionDTO.setIntitule(mutuelle.getUnion().getIntitule());
            response.setUnion(unionDTO);
        }

        response.setMontantCotisation(mutuelle.getMontantCotisation());

        // Mapper Region (obligatoire)
        if (mutuelle.getRegion() != null) {
            RegionDTO regionDTO = new RegionDTO();
            regionDTO.setId(mutuelle.getRegion().getId().toString());
            regionDTO.setNom(mutuelle.getRegion().getNom());
            response.setRegion(regionDTO);
        }

        // Mapper Province (peut être null)
        if (mutuelle.getProvince() != null) {
            ProvinceDTO provinceDTO = new ProvinceDTO();
            provinceDTO.setId(mutuelle.getProvince().getId().toString());
            provinceDTO.setNom(mutuelle.getProvince().getNom());
            response.setProvince(provinceDTO);
        }

        // Mapper Commune (peut être null)
        if (mutuelle.getCommune() != null) {
            CommuneDTO communeDTO = new CommuneDTO();
            communeDTO.setId(mutuelle.getCommune().getId().toString());
            communeDTO.setNom(mutuelle.getCommune().getNom());
            response.setCommune(communeDTO);
        }

        // Mapper Structure d'accompagnement (peut être null)
        if (mutuelle.getStructureAccompagnement() != null) {
            StructureAccompagnementDTO structureDTO = new StructureAccompagnementDTO();
            structureDTO.setId(mutuelle.getStructureAccompagnement().getId().toString());
            structureDTO.setRaisonSociale(mutuelle.getStructureAccompagnement().getRaisonSociale());
            structureDTO.setSigle(mutuelle.getStructureAccompagnement().getSigle());
            response.setStructureAccompagnement(structureDTO);
        }

        response.setDureeObservationMois(mutuelle.getDureeObservationMois());
        response.setAlerteNombreContact(mutuelle.getAlerteNombreContact());
        response.setAlerteNombreMandatParPersonne(mutuelle.getAlerteNombreMandatParPersonne());
        response.setAlerteDureePenaliteJours(mutuelle.getAlerteDureePenaliteJours());
        response.setStatut(mutuelle.getStatut());
        response.setEstAgreee(mutuelle.getEstAgreee());
        response.setCreatedAt(mutuelle.getCreatedAt());
        response.setUpdatedAt(mutuelle.getUpdatedAt());
        return response;
    }
}
