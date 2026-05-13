package com.example.gestionmutuelles.Public.Service;

import com.example.gestionmutuelles.Entity.Mutuelle;
import com.example.gestionmutuelles.Enum.StatutMutuelle;
import com.example.gestionmutuelles.Enum.TypeMutuelle;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Public.DTO.PublicMutuelleDTO;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service pour gérer les opérations publiques sur les mutuelles
 * Accessible sans authentification
 */
@Service
@Transactional(readOnly = true)
public class PublicMutuelleService {

    private final MutuelleRepository mutuelleRepository;

    public PublicMutuelleService(MutuelleRepository mutuelleRepository) {
        this.mutuelleRepository = mutuelleRepository;
    }

    /**
     * Récupérer toutes les mutuelles avec pagination et filtres
     * Retourne uniquement les mutuelles ACTIVES
     * Filtres: unionId, federationId, regionId, provinceId, communeId, type,
     * agreee, nom, structureAccompagnementId
     */
    public Page<PublicMutuelleDTO> getAllMutuelles(int page, int size, UUID unionId, UUID federationId,
            UUID regionId, UUID provinceId, UUID communeId, TypeMutuelle type, Boolean agreee,
            String nom, UUID structureAccompagnementId) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("nom").ascending());

        // Si aucun filtre, retourner toutes les mutuelles actives paginées (avec
        // relations optimisées)
        if (unionId == null && federationId == null && regionId == null && provinceId == null
                && communeId == null && type == null && agreee == null && nom == null
                && structureAccompagnementId == null) {
            Page<Mutuelle> mutuelles = mutuelleRepository.findAllWithRelations(pageable);
            // Filtrer uniquement les mutuelles ACTIVE
            List<PublicMutuelleDTO> activeMutuelles = mutuelles.getContent().stream()
                    .filter(m -> m.getStatut() == StatutMutuelle.ACTIVE)
                    .map(this::mapToPublicDTO)
                    .collect(Collectors.toList());
            return new PageImpl<>(activeMutuelles, pageable, mutuelleRepository.countByStatutActive());
        }

        // Sinon, appliquer les filtres manuellement
        List<Mutuelle> allMutuelles = mutuelleRepository.findAll(Sort.by("nom").ascending());

        List<Mutuelle> filteredMutuelles = allMutuelles.stream()
                .filter(m -> m.getStatut() == StatutMutuelle.ACTIVE)
                .filter(m -> unionId == null || (m.getUnion() != null && m.getUnion().getId().equals(unionId)))
                .filter(m -> federationId == null || (m.getUnion() != null && m.getUnion().getFederationId() != null
                        && m.getUnion().getFederationId().equals(federationId)))
                .filter(m -> regionId == null || (m.getRegion() != null && m.getRegion().getId().equals(regionId)))
                .filter(m -> provinceId == null
                        || (m.getProvince() != null && m.getProvince().getId().equals(provinceId)))
                .filter(m -> communeId == null || (m.getCommune() != null && m.getCommune().getId().equals(communeId)))
                .filter(m -> type == null || m.getType() == type)
                .filter(m -> agreee == null || m.getEstAgreee().equals(agreee))
                .filter(m -> nom == null || m.getNom().toLowerCase().contains(nom.toLowerCase()))
                .filter(m -> structureAccompagnementId == null || (m.getStructureAccompagnement() != null
                        && m.getStructureAccompagnement().getId().equals(structureAccompagnementId)))
                .collect(Collectors.toList());

        // Pagination manuelle
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), filteredMutuelles.size());

        List<PublicMutuelleDTO> pageContent = filteredMutuelles.subList(start, end)
                .stream()
                .map(this::mapToPublicDTO)
                .collect(Collectors.toList());

        return new PageImpl<>(pageContent, pageable, filteredMutuelles.size());
    }

    /**
     * Récupérer les détails d'une mutuelle par son ID
     * Retourne uniquement les mutuelles ACTIVES
     */
    public PublicMutuelleDTO getMutuelleById(UUID id) {
        Mutuelle mutuelle = mutuelleRepository.findByIdWithRelations(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mutuelle non trouvée"));

        // Vérifier que la mutuelle est active
        if (mutuelle.getStatut() != StatutMutuelle.ACTIVE) {
            throw new ResourceNotFoundException("Mutuelle non disponible");
        }

        return mapToPublicDTO(mutuelle);
    }

    /**
     * Récupérer le nombre total de mutuelles actives
     */
    public long getTotalMutuellesActives() {
        return mutuelleRepository.countByStatutActive();
    }

    /**
     * Convertir une entité Mutuelle en DTO public
     * Contient uniquement les informations publiques
     */
    private PublicMutuelleDTO mapToPublicDTO(Mutuelle mutuelle) {
        PublicMutuelleDTO dto = new PublicMutuelleDTO();

        dto.setId(mutuelle.getId());
        dto.setCode(mutuelle.getCode());
        dto.setNom(mutuelle.getNom());
        dto.setAbbreviation(mutuelle.getAbbreviation());
        dto.setMail(mutuelle.getMail());
        dto.setAdresse(mutuelle.getAdresse());
        dto.setTelephone(mutuelle.getTelephone());
        dto.setSiteWeb(mutuelle.getSiteWeb());
        dto.setType(mutuelle.getType());
        dto.setStatut(mutuelle.getStatut());
        dto.setEstAgreee(mutuelle.getEstAgreee());
        dto.setMontantCotisation(mutuelle.getMontantCotisation());

        // Ajouter les informations géographiques
        if (mutuelle.getRegion() != null) {
            dto.setRegionNom(mutuelle.getRegion().getNom());
        }

        if (mutuelle.getProvince() != null) {
            dto.setProvinceNom(mutuelle.getProvince().getNom());
        }

        if (mutuelle.getCommune() != null) {
            dto.setCommuneNom(mutuelle.getCommune().getNom());
        }

        // Ajouter l'information Union
        if (mutuelle.getUnion() != null) {
            dto.setUnionNom(mutuelle.getUnion().getIntitule());
        }

        return dto;
    }
}
