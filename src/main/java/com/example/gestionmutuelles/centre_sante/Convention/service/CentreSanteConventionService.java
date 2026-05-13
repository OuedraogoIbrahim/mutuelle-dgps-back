package com.example.gestionmutuelles.centre_sante.Convention.service;

import com.example.gestionmutuelles.Entity.Convention;
import com.example.gestionmutuelles.centre_sante.Convention.dto.ConventionCentreSanteResponse;
import com.example.gestionmutuelles.centre_sante.Convention.repository.CentreSanteConventionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Service pour la gestion des conventions côté centre de santé
 */
@Service
public class CentreSanteConventionService {

    private final CentreSanteConventionRepository conventionRepository;

    @Value("${file.storage.upload-dir:uploads/documents}")
    private String uploadDir;

    public CentreSanteConventionService(CentreSanteConventionRepository conventionRepository) {
        this.conventionRepository = conventionRepository;
    }

    /**
     * Récupère les conventions d'un centre de santé avec filtres
     * Par défaut : toutes les conventions (actives et inactives)
     */
    @Transactional(readOnly = true)
    public Page<ConventionCentreSanteResponse> getConventionsCentreSante(
            UUID centreSanteId,
            String reference,
            UUID mutuelleId,
            LocalDate dateDebutMin,
            LocalDate dateDebutMax,
            Boolean estActif,
            int page,
            int size) {

        // Par défaut, on affiche toutes les conventions (sans filtrer sur estActif)
        // L'utilisateur peut spécifier estActif=true ou estActif=false s'il le souhaite
        Boolean finalEstActif = estActif;

        Pageable pageable = PageRequest.of(page, size);

        Page<Convention> conventions = conventionRepository.findConventionsByCentreSanteWithFilters(
                centreSanteId,
                reference,
                mutuelleId,
                dateDebutMin,
                dateDebutMax,
                finalEstActif,
                pageable);

        return conventions.map(this::mapToResponse);
    }

    /**
     * Mappe une Convention en ConventionCentreSanteResponse
     */
    private ConventionCentreSanteResponse mapToResponse(Convention convention) {
        ConventionCentreSanteResponse response = new ConventionCentreSanteResponse();

        response.setId(convention.getId());
        response.setReference(convention.getReference());
        response.setDateDebut(convention.getDateDebut());
        response.setTauxCouverture(convention.getTauxCouverture());
        response.setFichierConvention(convention.getFichierConvention());

        // Utiliser le flag estActif de la convention
        response.setEstActif(convention.getEstActif());

        // Informations de la mutuelle
        if (convention.getMutuelle() != null) {
            response.setMutuelleId(convention.getMutuelle().getId());
            response.setMutuelleNom(convention.getMutuelle().getNom());
            response.setMutuelleCode(convention.getMutuelle().getCode());
        }

        // Nombre de centres associés
        // Nombre de centres associés
        long nombreCentres = conventionRepository.countCentresSanteByConvention(convention.getId());
        response.setNombreCentresSante((int) nombreCentres);

        return response;
    }

    /**
     * Toggle le statut actif d'une convention (actif -> inactif ou inactif -> actif)
     * Vérifie les permissions et les règles métier avant le toggle
     * 
     * Règle : On ne peut activer une convention que si le centre de santé
     * n'a pas d'autre convention active avec la même mutuelle
     */
    @Transactional
    public ConventionCentreSanteResponse toggleActifConvention(UUID centreSanteId, UUID conventionId) {
        // Vérifier que la convention existe et appartient au centre de santé
        if (!conventionRepository.existsConventionForCentreSante(centreSanteId, conventionId)) {
            throw new IllegalArgumentException(
                    "Cette convention n'existe pas ou n'est pas liée à votre centre de santé");
        }

        // Récupérer la convention
        Convention convention = conventionRepository.findById(conventionId)
                .orElseThrow(() -> new IllegalArgumentException("Convention non trouvée"));

        // Vérifier si on essaie d'activer la convention (false -> true)
        boolean essaiActivation = !convention.getEstActif();
        
        if (essaiActivation) {
            // Vérifier qu'aucune autre convention active n'existe pour la même mutuelle
            UUID mutuelleId = convention.getMutuelle().getId();
            
            Convention conventionActive = conventionRepository.findActiveConventionByMutuelleAndCentre(
                    centreSanteId, 
                    mutuelleId, 
                    conventionId);
            
            if (conventionActive != null) {
                String mutuelleNom = convention.getMutuelle().getNom();
                throw new RuntimeException(
                        "Impossible d'activer cette convention. Le centre de santé a déjà une convention active " +
                        "avec la mutuelle " + mutuelleNom);
            }
        }

        // Toggle le statut
        convention.setEstActif(!convention.getEstActif());

        // Sauvegarder
        Convention savedConvention = conventionRepository.save(convention);

        return mapToResponse(savedConvention);
    }

    /**
     * Télécharge le document d'une convention
     * Vérifie que la convention est liée au centre de santé
     */
    @Transactional(readOnly = true)
    public Map<String, Object> telechargerDocumentConvention(UUID centreSanteId, UUID conventionId) {
        // Vérifier que la convention existe et appartient au centre de santé
        if (!conventionRepository.existsConventionForCentreSante(centreSanteId, conventionId)) {
            throw new IllegalArgumentException(
                    "Cette convention n'existe pas ou n'est pas liée à votre centre de santé");
        }

        // Vérifier que la convention existe et récupérer ses détails
        Convention convention = conventionRepository.findById(conventionId)
                .orElseThrow(() -> new IllegalArgumentException("Convention non trouvée"));

        // Vérifier que le fichier existe
        if (convention.getFichierConvention() == null || convention.getFichierConvention().isEmpty()) {
            throw new IllegalArgumentException("Aucun document n'est associé à cette convention");
        }

        // Construire le chemin du fichier
        try {
            // Le chemin complet est déjà stocké en BDD, pas besoin d'ajouter uploadDir
            Path filePath = Paths.get(convention.getFichierConvention()).normalize();
            System.out.println("📄 fichier_convention: " + convention.getFichierConvention());
            System.out.println("🔍 filePath construite: " + filePath);
            System.out.println("🔍 filePath absolue: " + filePath.toAbsolutePath());
            System.out.println("✓ Existe: " + java.nio.file.Files.exists(filePath));
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new IllegalArgumentException("Le fichier de la convention est introuvable ou inaccessible");
            }

            Map<String, Object> result = new HashMap<>();
            result.put("resource", resource);
            result.put("filename", convention.getFichierConvention());
            result.put("contentType", "application/pdf");

            return result;

        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Erreur lors de la lecture du fichier: " + e.getMessage());
        }
    }
}
