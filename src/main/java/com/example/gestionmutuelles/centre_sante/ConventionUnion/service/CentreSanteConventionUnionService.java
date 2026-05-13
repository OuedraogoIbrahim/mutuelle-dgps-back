package com.example.gestionmutuelles.centre_sante.ConventionUnion.service;

import com.example.gestionmutuelles.Entity.ConventionUnion;
import com.example.gestionmutuelles.Entity.ConventionUnionCentreSante;
import com.example.gestionmutuelles.Union.Convention.Repository.ConventionUnionCentreSanteRepository;
import com.example.gestionmutuelles.Union.Convention.Repository.ConventionUnionRepository;
import com.example.gestionmutuelles.centre_sante.ConventionUnion.dto.ConventionUnionCentreSanteResponse;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CentreSanteConventionUnionService {

    private final ConventionUnionRepository conventionUnionRepository;
    private final ConventionUnionCentreSanteRepository conventionUnionCentreSanteRepository;

    public CentreSanteConventionUnionService(
            ConventionUnionRepository conventionUnionRepository,
            ConventionUnionCentreSanteRepository conventionUnionCentreSanteRepository) {
        this.conventionUnionRepository = conventionUnionRepository;
        this.conventionUnionCentreSanteRepository = conventionUnionCentreSanteRepository;
    }

    /**
     * Récupère les conventions union pour un centre de santé
     */
    public Page<ConventionUnionCentreSanteResponse> getConventionsUnionCentreSante(
            UUID centreSanteId,
            String reference,
            UUID unionId,
            LocalDate dateDebutMin,
            LocalDate dateDebutMax,
            Boolean estActif,
            Pageable pageable) {

        // Récupérer toutes les associations du centre de santé
        List<ConventionUnionCentreSante> associations = conventionUnionCentreSanteRepository
                .findByCentreSanteId(centreSanteId);

        // Extraire les conventions union et filtrer
        List<ConventionUnionCentreSanteResponse> conventions = associations.stream()
                .map(ConventionUnionCentreSante::getConventionUnion)
                .filter(c -> c.getDeletedAt() == null) // Non supprimées
                .filter(c -> reference == null || c.getReference().toLowerCase().contains(reference.toLowerCase()))
                .filter(c -> unionId == null || c.getUnion().getId().equals(unionId))
                .filter(c -> dateDebutMin == null || c.getDateDebut().isAfter(dateDebutMin)
                        || c.getDateDebut().isEqual(dateDebutMin))
                .filter(c -> dateDebutMax == null || c.getDateDebut().isBefore(dateDebutMax)
                        || c.getDateDebut().isEqual(dateDebutMax))
                .filter(c -> estActif == null || c.getEstActif().equals(estActif))
                .map(ConventionUnionCentreSanteResponse::fromEntity)
                .collect(Collectors.toList());

        // Appliquer la pagination manuellement
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), conventions.size());

        List<ConventionUnionCentreSanteResponse> pageContent = conventions.subList(start, end);

        return new PageImpl<>(pageContent, pageable, conventions.size());
    }

    /**
     * Télécharge le fichier PDF d'une convention union
     */
    public Resource downloadFichierConvention(UUID centreSanteId, UUID conventionId) {
        // Vérifier que la convention est associée au centre de santé
        List<ConventionUnionCentreSante> associations = conventionUnionCentreSanteRepository
                .findByConventionUnionId(conventionId);

        boolean hasAccess = associations.stream()
                .anyMatch(a -> a.getCentreSante().getId().equals(centreSanteId));

        if (!hasAccess) {
            throw new RuntimeException("Convention non trouvée ou accès refusé");
        }

        // Récupérer la convention
        ConventionUnion convention = conventionUnionRepository.findById(conventionId)
                .orElseThrow(() -> new RuntimeException("Convention non trouvée"));

        // Vérifier que le fichier existe
        if (convention.getFichierConvention() == null || convention.getFichierConvention().isEmpty()) {
            throw new RuntimeException("Aucun fichier associé à cette convention");
        }

        try {
            Path filePath = Paths.get(convention.getFichierConvention());
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("Fichier introuvable ou illisible");
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("Erreur lors du chargement du fichier: " + e.getMessage());
        }
    }
}
