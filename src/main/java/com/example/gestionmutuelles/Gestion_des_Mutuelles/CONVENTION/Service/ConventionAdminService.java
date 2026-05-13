package com.example.gestionmutuelles.Gestion_des_Mutuelles.CONVENTION.Service;

import com.example.gestionmutuelles.Entity.Convention;
import com.example.gestionmutuelles.Entity.ConventionCentreSante;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.CONVENTION.DTO.ConventionDetailResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.CONVENTION.DTO.ConventionListResponse;
import com.example.gestionmutuelles.Mutuelle.Convention.Repository.ConventionRepository;
import com.example.gestionmutuelles.Mutuelle.Convention.Repository.ConventionCentreSanteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import jakarta.persistence.criteria.Predicate;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service pour la gestion des conventions côté admin
 */
@Service
public class ConventionAdminService {

    private static final Logger log = LoggerFactory.getLogger(ConventionAdminService.class);
    private final ConventionRepository conventionRepository;
    private final ConventionCentreSanteRepository conventionCentreSanteRepository;
    private final String uploadDir = "uploads/conventions/";

    public ConventionAdminService(ConventionRepository conventionRepository,
            ConventionCentreSanteRepository conventionCentreSanteRepository) {
        this.conventionRepository = conventionRepository;
        this.conventionCentreSanteRepository = conventionCentreSanteRepository;
    }

    /**
     * Liste paginée des conventions avec filtres
     */
    public Page<ConventionListResponse> getConventions(
            UUID mutuelleId,
            UUID centreSanteId,
            LocalDate dateDebut,
            int page,
            int size,
            Pageable pageable) {

        Specification<Convention> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Toujours filtrer les conventions non supprimées
            predicates.add(cb.isNull(root.get("deletedAt")));

            // Filtre par mutuelle
            if (mutuelleId != null) {
                predicates.add(cb.equal(root.get("mutuelle").get("id"), mutuelleId));
            }

            // Filtre par centre de santé
            if (centreSanteId != null) {
                // Sous-requête pour vérifier l'existence d'une association
                var subquery = query.subquery(Long.class);
                var ccsRoot = subquery.from(ConventionCentreSante.class);
                subquery.select(cb.count(ccsRoot.get("id")));
                subquery.where(
                        cb.and(
                                cb.equal(ccsRoot.get("convention").get("id"), root.get("id")),
                                cb.equal(ccsRoot.get("centreSante").get("id"), centreSanteId)));
                predicates.add(cb.greaterThan(subquery, 0L));
            }

            // Filtre par date de début
            if (dateDebut != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("dateDebut"), dateDebut));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Convention> conventions = conventionRepository.findAll(spec, pageable);

        return conventions.map(this::mapToListResponse);
    }

    /**
     * Détails d'une convention
     */
    public ConventionDetailResponse getConventionDetails(UUID id) {
        Convention convention = conventionRepository.findById(id)
                .filter(c -> c.getDeletedAt() == null)
                .orElseThrow(() -> new RuntimeException("Convention non trouvée"));

        return mapToDetailResponse(convention);
    }

    /**
     * Téléchargement du document de convention
     */
    public Resource getConventionDocument(UUID id) throws IOException {
        log.info(">>> DEBUT getConventionDocument - ID Convention: {}", id);

        Convention convention = conventionRepository.findById(id)
                .filter(c -> c.getDeletedAt() == null)
                .orElseThrow(() -> {
                    log.error(">>> ERREUR: Convention non trouvée ou supprimée - ID: {}", id);
                    return new RuntimeException("Convention non trouvée");
                });

        log.info(">>> Convention trouvée - Référence: {}, Mutuelle: {}",
                convention.getReference(),
                convention.getMutuelle() != null ? convention.getMutuelle().getNom() : "NULL");
        log.info(">>> Champ fichier_convention en BD: '{}'", convention.getFichierConvention());

        if (convention.getFichierConvention() == null || convention.getFichierConvention().isEmpty()) {
            log.error(">>> ERREUR: Champ fichier_convention est NULL ou vide");
            throw new RuntimeException("Aucun document disponible pour cette convention");
        }

        // Le chemin complet est déjà dans la BD (uploads/conventions/nom_fichier)
        String cheminBD = convention.getFichierConvention();
        Path filePath = Paths.get(cheminBD);

        log.info(">>> Chemin du fichier depuis BD: '{}'", cheminBD);
        log.info(">>> Path absolu construit: '{}'", filePath.toAbsolutePath());
        log.info(">>> Fichier existe ? {}", Files.exists(filePath));

        if (!Files.exists(filePath)) {
            log.error(">>> ERREUR: Le fichier physique n'existe pas à l'emplacement: {}", filePath.toAbsolutePath());
            throw new RuntimeException("Le fichier de la convention est introuvable");
        }

        Resource resource = new UrlResource(filePath.toUri());
        if (!resource.exists() || !resource.isReadable()) {
            log.error(">>> ERREUR: Le fichier existe mais n'est pas lisible: {}", filePath.toAbsolutePath());
            throw new RuntimeException("Impossible de lire le fichier de la convention");
        }

        log.info(">>> SUCCESS: Fichier prêt à être téléchargé: {}", resource.getFilename());
        return resource;
    }

    /**
     * Mapper vers ConventionListResponse
     */
    private ConventionListResponse mapToListResponse(Convention convention) {
        ConventionListResponse.MutuelleInfo mutuelleInfo = new ConventionListResponse.MutuelleInfo(
                convention.getMutuelle().getId(),
                convention.getMutuelle().getNom(),
                convention.getMutuelle().getCode());

        // Récupérer les centres de santé liés à cette convention
        List<ConventionCentreSante> associations = conventionCentreSanteRepository
                .findByConventionId(convention.getId());

        List<ConventionListResponse.CentreSanteInfo> centresSante = new ArrayList<>();
        for (ConventionCentreSante assoc : associations) {
            centresSante.add(new ConventionListResponse.CentreSanteInfo(
                    assoc.getCentreSante().getId(),
                    assoc.getCentreSante().getNom(),
                    assoc.getCentreSante().getCode(),
                    assoc.getCentreSante().getType() != null ? assoc.getCentreSante().getType().toString() : null,
                    assoc.getCentreSante().getTelephone(),
                    assoc.getCentreSante().getEmail(),
                    assoc.getDateAssociation()));
        }

        return new ConventionListResponse(
                convention.getId(),
                convention.getReference(),
                convention.getDateDebut(),
                convention.getTauxCouverture(),
                convention.getDelaiContractuel(),
                convention.getFichierConvention() != null && !convention.getFichierConvention().isEmpty(),
                convention.getEstActif(),
                mutuelleInfo,
                centresSante,
                convention.getCreatedAt());
    }

    /**
     * Mapper vers ConventionDetailResponse
     */
    private ConventionDetailResponse mapToDetailResponse(Convention convention) {
        ConventionDetailResponse.MutuelleInfo mutuelleInfo = new ConventionDetailResponse.MutuelleInfo(
                convention.getMutuelle().getId(),
                convention.getMutuelle().getNom(),
                convention.getMutuelle().getCode(),
                convention.getMutuelle().getTelephone(),
                convention.getMutuelle().getMail(),
                convention.getMutuelle().getAdresse());

        // Récupérer les centres de santé liés à cette convention
        List<ConventionCentreSante> associations = conventionCentreSanteRepository
                .findByConventionId(convention.getId());

        List<ConventionDetailResponse.CentreSanteInfo> centresSante = new ArrayList<>();
        for (ConventionCentreSante assoc : associations) {
            centresSante.add(new ConventionDetailResponse.CentreSanteInfo(
                    assoc.getCentreSante().getId(),
                    assoc.getCentreSante().getNom(),
                    assoc.getCentreSante().getCode(),
                    assoc.getCentreSante().getType() != null ? assoc.getCentreSante().getType().toString() : null,
                    assoc.getCentreSante().getTelephone(),
                    assoc.getCentreSante().getEmail(),
                    assoc.getDateAssociation()));
        }

        return new ConventionDetailResponse(
                convention.getId(),
                convention.getReference(),
                convention.getDateDebut(),
                convention.getTauxCouverture(),
                convention.getDelaiContractuel(),
                convention.getFichierConvention(),
                convention.getEstActif(),
                mutuelleInfo,
                centresSante,
                convention.getCreatedAt(),
                convention.getUpdatedAt());
    }
}
