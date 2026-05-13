package com.example.gestionmutuelles.Union.Convention.Service;

import com.example.gestionmutuelles.Entity.CentreSante;
import com.example.gestionmutuelles.Entity.ConventionUnion;
import com.example.gestionmutuelles.Entity.ConventionUnionCentreSante;
import com.example.gestionmutuelles.Entity.ConventionUnionFederation;
import com.example.gestionmutuelles.Entity.Federation;
import com.example.gestionmutuelles.Entity.Union;
import com.example.gestionmutuelles.Enum.ConventionType;
import com.example.gestionmutuelles.Union.Convention.Repository.ConventionUnionCentreSanteRepository;
import com.example.gestionmutuelles.Union.Convention.Repository.ConventionUnionFederationRepository;
import com.example.gestionmutuelles.Union.Convention.Repository.ConventionUnionRepository;
import com.example.gestionmutuelles.Union.Convention.dto.ConventionUnionRequest;
import com.example.gestionmutuelles.Union.Convention.dto.ConventionUnionResponse;
import com.example.gestionmutuelles.centre_sante.CentreSanteRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UNION.Repository.UnionRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.Repository.FederationRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ConventionUnionService {

    private static final String UPLOAD_DIR = "uploads/conventions/";
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10 MB
    private static final String ALLOWED_CONTENT_TYPE = "application/pdf";

    @PersistenceContext
    private EntityManager entityManager;

    private final ConventionUnionRepository conventionUnionRepository;
    private final ConventionUnionCentreSanteRepository conventionUnionCentreSanteRepository;
    private final ConventionUnionFederationRepository conventionUnionFederationRepository;
    private final UnionRepository unionRepository;
    private final CentreSanteRepository centreSanteRepository;
    private final FederationRepository federationRepository;

    public ConventionUnionService(
            ConventionUnionRepository conventionUnionRepository,
            ConventionUnionCentreSanteRepository conventionUnionCentreSanteRepository,
            ConventionUnionFederationRepository conventionUnionFederationRepository,
            UnionRepository unionRepository,
            CentreSanteRepository centreSanteRepository,
            FederationRepository federationRepository) {
        this.conventionUnionRepository = conventionUnionRepository;
        this.conventionUnionCentreSanteRepository = conventionUnionCentreSanteRepository;
        this.conventionUnionFederationRepository = conventionUnionFederationRepository;
        this.unionRepository = unionRepository;
        this.centreSanteRepository = centreSanteRepository;
        this.federationRepository = federationRepository;
    }

    @Transactional
    public ConventionUnionResponse createConvention(UUID unionId, ConventionUnionRequest request,
            MultipartFile fichier) {
        // Vérifier que l'union existe
        Union union = unionRepository.findById(unionId)
                .orElseThrow(() -> new RuntimeException("Union non trouvée"));

        // Vérifier que le type est fourni
        if (request.getType() == null) {
            throw new RuntimeException("Le type de convention est obligatoire");
        }

        // Vérifier unicité de la référence si fournie
        if (request.getReference() != null && !request.getReference().isEmpty()) {
            if (conventionUnionRepository.existsByReferenceAndUnionIdAndDeletedAtIsNull(request.getReference(),
                    unionId)) {
                throw new RuntimeException("Une convention avec cette référence existe déjà pour cette union");
            }
        }

        // Vérifier les conflits selon le type
        if (ConventionType.CENTRE_SANTE.equals(request.getType())) {
            // Vérifier qu'aucun centre de santé n'a déjà une convention active
            List<ConventionUnion> conventionsActives = conventionUnionRepository.findConventionsActivesByCentresSante(
                    unionId,
                    request.getCentresSanteIds());

            if (!conventionsActives.isEmpty()) {
                List<UUID> conventionIds = conventionsActives.stream()
                        .map(ConventionUnion::getId)
                        .collect(Collectors.toList());

                List<ConventionUnionCentreSante> associations = conventionUnionCentreSanteRepository
                        .findByConventionUnionIdIn(conventionIds);

                List<ConventionUnionCentreSante> conflits = associations.stream()
                        .filter(assoc -> request.getCentresSanteIds().contains(assoc.getCentreSante().getId()))
                        .collect(Collectors.toList());

                if (!conflits.isEmpty()) {
                    StringBuilder message = new StringBuilder(
                            "Impossible de créer cette convention. Les centres de santé suivants ont déjà une convention active : ");

                    for (int i = 0; i < conflits.size(); i++) {
                        ConventionUnionCentreSante assoc = conflits.get(i);
                        message.append(assoc.getCentreSante().getNom());

                        if (i < conflits.size() - 1) {
                            message.append("; ");
                        }
                    }

                    throw new RuntimeException(message.toString());
                }
            }
        } else if (ConventionType.FEDERATION.equals(request.getType())) {
            // Vérifier qu'aucune fédération n'a déjà une convention active
            List<ConventionUnion> conventionsActives = conventionUnionRepository.findConventionsActivesByFederations(
                    unionId,
                    request.getFederationIds());

            if (!conventionsActives.isEmpty()) {
                List<UUID> conventionIds = conventionsActives.stream()
                        .map(ConventionUnion::getId)
                        .collect(Collectors.toList());

                List<ConventionUnionFederation> associations = conventionUnionFederationRepository
                        .findByConventionUnionIdIn(conventionIds);

                List<ConventionUnionFederation> conflits = associations.stream()
                        .filter(assoc -> request.getFederationIds().contains(assoc.getFederation().getId()))
                        .collect(Collectors.toList());

                if (!conflits.isEmpty()) {
                    StringBuilder message = new StringBuilder(
                            "Impossible de créer cette convention. Les fédérations suivantes ont déjà une convention active : ");

                    for (int i = 0; i < conflits.size(); i++) {
                        ConventionUnionFederation assoc = conflits.get(i);
                        message.append(assoc.getFederation().getNom());

                        if (i < conflits.size() - 1) {
                            message.append("; ");
                        }
                    }

                    throw new RuntimeException(message.toString());
                }
            }
        }

        // Créer la convention avec estActif = false par défaut
        ConventionUnion convention = new ConventionUnion();
        convention.setReference(request.getReference());
        convention.setDateDebut(request.getDateDebut());
        convention.setType(request.getType());
        convention.setEstActif(false);
        convention.setUnion(union);

        ConventionUnion savedConvention = conventionUnionRepository.save(convention);

        // Gérer le fichier si fourni
        if (fichier != null && !fichier.isEmpty()) {
            String fichierPath = saveFile(fichier, unionId, savedConvention.getId());
            savedConvention.setFichierConvention(fichierPath);
            conventionUnionRepository.save(savedConvention);
        }

        // Associer les éléments selon le type
        if (ConventionType.CENTRE_SANTE.equals(request.getType())) {
            List<CentreSante> centresSante = associerCentresSante(savedConvention, request.getCentresSanteIds());
            return ConventionUnionResponse.fromEntityWithCentresSante(savedConvention, centresSante);
        } else if (ConventionType.FEDERATION.equals(request.getType())) {
            List<Federation> federations = associerFederations(savedConvention, request.getFederationIds());
            return ConventionUnionResponse.fromEntityWithFederations(savedConvention, federations);
        }

        throw new RuntimeException("Type de convention non supporté");
    }

    public Page<ConventionUnionResponse> getConventionsByUnion(
            UUID unionId,
            String reference,
            LocalDate dateDebut,
            UUID centreSanteId,
            UUID federationId,
            Pageable pageable) {
        Page<ConventionUnion> conventions;
        List<UUID> conventionIds = null;

        // Filtrer par centre de santé si spécifié
        if (centreSanteId != null) {
            List<ConventionUnionCentreSante> associations = conventionUnionCentreSanteRepository
                    .findByCentreSanteId(centreSanteId);
            conventionIds = associations.stream()
                    .map(assoc -> assoc.getConventionUnion().getId())
                    .collect(Collectors.toList());

            if (conventionIds.isEmpty()) {
                return Page.empty(pageable);
            }
        }

        // Filtrer par fédération si spécifié
        if (federationId != null) {
            List<ConventionUnionFederation> associations = conventionUnionFederationRepository
                    .findByFederationId(federationId);
            List<UUID> federationConventionIds = associations.stream()
                    .map(assoc -> assoc.getConventionUnion().getId())
                    .collect(Collectors.toList());

            // Si les deux filtres sont spécifiés, faire une intersection
            if (conventionIds != null) {
                conventionIds.retainAll(federationConventionIds);
            } else {
                conventionIds = federationConventionIds;
            }

            if (conventionIds.isEmpty()) {
                return Page.empty(pageable);
            }
        }

        // Construire la requête avec tous les filtres
        conventions = conventionUnionRepository.findByFilters(
                unionId,
                reference,
                dateDebut,
                conventionIds,
                pageable);

        return conventions.map(convention -> {
            if (ConventionType.CENTRE_SANTE.equals(convention.getType())) {
                List<CentreSante> centresSante = getCentresSanteByConvention(convention.getId());
                return ConventionUnionResponse.fromEntityWithCentresSante(convention, centresSante);
            } else if (ConventionType.FEDERATION.equals(convention.getType())) {
                List<Federation> federations = getFederationsByConvention(convention.getId());
                return ConventionUnionResponse.fromEntityWithFederations(convention, federations);
            }
            throw new RuntimeException("Type de convention non supporté");
        });
    }

    public ConventionUnionResponse getConventionById(UUID unionId, UUID conventionId) {
        ConventionUnion convention = conventionUnionRepository
                .findByIdAndUnionIdAndDeletedAtIsNull(conventionId, unionId)
                .orElseThrow(() -> new RuntimeException("Convention non trouvée"));

        if (ConventionType.CENTRE_SANTE.equals(convention.getType())) {
            List<CentreSante> centresSante = getCentresSanteByConvention(conventionId);
            return ConventionUnionResponse.fromEntityWithCentresSante(convention, centresSante);
        } else if (ConventionType.FEDERATION.equals(convention.getType())) {
            List<Federation> federations = getFederationsByConvention(conventionId);
            return ConventionUnionResponse.fromEntityWithFederations(convention, federations);
        }

        throw new RuntimeException("Type de convention non supporté");
    }

    @Transactional
    public ConventionUnionResponse updateConvention(UUID unionId, UUID conventionId, ConventionUnionRequest request,
            MultipartFile fichier) {
        // Récupérer la convention
        ConventionUnion convention = conventionUnionRepository
                .findByIdAndUnionIdAndDeletedAtIsNull(conventionId, unionId)
                .orElseThrow(() -> new RuntimeException("Convention non trouvée"));

        // Vérifier unicité de la référence si modifiée
        if (request.getReference() != null && !request.getReference().isEmpty()) {
            if (!request.getReference().equals(convention.getReference())) {
                if (conventionUnionRepository.existsByReferenceAndUnionIdAndDeletedAtIsNull(request.getReference(),
                        unionId)) {
                    throw new RuntimeException("Une convention avec cette référence existe déjà pour cette union");
                }
            }
        }

        // Mettre à jour les champs
        convention.setReference(request.getReference());
        convention.setDateDebut(request.getDateDebut());
        convention.setType(request.getType());
        convention.setUpdatedAt(LocalDateTime.now());

        // Gérer le nouveau fichier si fourni
        if (fichier != null && !fichier.isEmpty()) {
            // Supprimer l'ancien fichier
            if (convention.getFichierConvention() != null) {
                deleteFile(convention.getFichierConvention());
            }
            // Sauvegarder le nouveau fichier
            String fichierPath = saveFile(fichier, unionId, conventionId);
            convention.setFichierConvention(fichierPath);
        }

        ConventionUnion updatedConvention = conventionUnionRepository.save(convention);

        // Supprimer les anciennes associations et créer les nouvelles selon le type
        if (ConventionType.CENTRE_SANTE.equals(request.getType())) {
            conventionUnionCentreSanteRepository.deleteByConventionUnionId(conventionId);
            // Forcer la suppression en base avant d'insérer les nouvelles associations
            entityManager.flush();
            List<CentreSante> centresSante = associerCentresSante(updatedConvention, request.getCentresSanteIds());
            return ConventionUnionResponse.fromEntityWithCentresSante(updatedConvention, centresSante);
        } else if (ConventionType.FEDERATION.equals(request.getType())) {
            conventionUnionFederationRepository.deleteByConventionUnionId(conventionId);
            // Forcer la suppression en base avant d'insérer les nouvelles associations
            entityManager.flush();
            List<Federation> federations = associerFederations(updatedConvention, request.getFederationIds());
            return ConventionUnionResponse.fromEntityWithFederations(updatedConvention, federations);
        }

        throw new RuntimeException("Type de convention non supporté");
    }

    @Transactional
    public void deleteConvention(UUID unionId, UUID conventionId) {
        ConventionUnion convention = conventionUnionRepository
                .findByIdAndUnionIdAndDeletedAtIsNull(conventionId, unionId)
                .orElseThrow(() -> new RuntimeException("Convention non trouvée"));

        // Supprimer le fichier si existe
        if (convention.getFichierConvention() != null) {
            deleteFile(convention.getFichierConvention());
        }

        // Soft delete
        convention.setDeletedAt(LocalDateTime.now());
        conventionUnionRepository.save(convention);

        // Supprimer les associations selon le type
        if (ConventionType.CENTRE_SANTE.equals(convention.getType())) {
            conventionUnionCentreSanteRepository.deleteByConventionUnionId(conventionId);
        } else if (ConventionType.FEDERATION.equals(convention.getType())) {
            conventionUnionFederationRepository.deleteByConventionUnionId(conventionId);
        }
    }

    /**
     * Active ou désactive une convention
     * Si activation : vérifier qu'aucun centre de santé/fédération n'a déjà une
     * convention active
     */
    @Transactional
    public ConventionUnionResponse toggleActifConvention(UUID unionId, UUID conventionId) {
        ConventionUnion convention = conventionUnionRepository
                .findByIdAndUnionIdAndDeletedAtIsNull(conventionId, unionId)
                .orElseThrow(() -> new RuntimeException("Convention non trouvée"));

        // Si on veut ACTIVER la convention (passer de false à true)
        if (!convention.getEstActif()) {
            if (ConventionType.CENTRE_SANTE.equals(convention.getType())) {
                // Vérifier les conflits avec les centres de santé
                List<CentreSante> centresSante = getCentresSanteByConvention(conventionId);
                List<UUID> centresSanteIds = centresSante.stream()
                        .map(CentreSante::getId)
                        .collect(Collectors.toList());

                List<ConventionUnion> conventionsActives = conventionUnionRepository
                        .findConventionsActivesByCentresSante(
                                unionId,
                                centresSanteIds);

                if (!conventionsActives.isEmpty()) {
                    StringBuilder message = new StringBuilder(
                            "Impossible d'activer cette convention. Les centres de santé suivants ont déjà une convention active : ");

                    List<UUID> conventionIds = conventionsActives.stream()
                            .map(ConventionUnion::getId)
                            .collect(Collectors.toList());

                    List<ConventionUnionCentreSante> associations = conventionUnionCentreSanteRepository
                            .findByConventionUnionIdIn(conventionIds);

                    List<ConventionUnionCentreSante> conflits = associations.stream()
                            .filter(assoc -> centresSanteIds.contains(assoc.getCentreSante().getId()))
                            .collect(Collectors.toList());

                    for (int i = 0; i < conflits.size(); i++) {
                        ConventionUnionCentreSante assoc = conflits.get(i);
                        message.append(assoc.getCentreSante().getNom());

                        if (i < conflits.size() - 1) {
                            message.append("; ");
                        }
                    }

                    throw new RuntimeException(message.toString());
                }
            } else if (ConventionType.FEDERATION.equals(convention.getType())) {
                // Vérifier les conflits avec les fédérations
                List<Federation> federations = getFederationsByConvention(conventionId);
                List<UUID> federationIds = federations.stream()
                        .map(Federation::getId)
                        .collect(Collectors.toList());

                List<ConventionUnion> conventionsActives = conventionUnionRepository
                        .findConventionsActivesByFederations(
                                unionId,
                                federationIds);

                if (!conventionsActives.isEmpty()) {
                    StringBuilder message = new StringBuilder(
                            "Impossible d'activer cette convention. Les fédérations suivantes ont déjà une convention active : ");

                    List<UUID> conventionIds = conventionsActives.stream()
                            .map(ConventionUnion::getId)
                            .collect(Collectors.toList());

                    List<ConventionUnionFederation> associations = conventionUnionFederationRepository
                            .findByConventionUnionIdIn(conventionIds);

                    List<ConventionUnionFederation> conflits = associations.stream()
                            .filter(assoc -> federationIds.contains(assoc.getFederation().getId()))
                            .collect(Collectors.toList());

                    for (int i = 0; i < conflits.size(); i++) {
                        ConventionUnionFederation assoc = conflits.get(i);
                        message.append(assoc.getFederation().getNom());

                        if (i < conflits.size() - 1) {
                            message.append("; ");
                        }
                    }

                    throw new RuntimeException(message.toString());
                }
            }
        }

        // Inverser le statut actif
        convention.setEstActif(!convention.getEstActif());
        ConventionUnion updatedConvention = conventionUnionRepository.save(convention);

        // Retourner la réponse selon le type
        if (ConventionType.CENTRE_SANTE.equals(updatedConvention.getType())) {
            List<CentreSante> centresSante = getCentresSanteByConvention(conventionId);
            return ConventionUnionResponse.fromEntityWithCentresSante(updatedConvention, centresSante);
        } else if (ConventionType.FEDERATION.equals(updatedConvention.getType())) {
            List<Federation> federations = getFederationsByConvention(conventionId);
            return ConventionUnionResponse.fromEntityWithFederations(updatedConvention, federations);
        }

        throw new RuntimeException("Type de convention non supporté");
    }

    /**
     * Associe des centres de santé à une convention union
     */
    private List<CentreSante> associerCentresSante(ConventionUnion convention, List<UUID> centresSanteIds) {
        List<CentreSante> centresSante = centreSanteRepository.findAllById(centresSanteIds);

        if (centresSante.size() != centresSanteIds.size()) {
            throw new RuntimeException("Un ou plusieurs centres de santé n'ont pas été trouvés");
        }

        for (CentreSante centre : centresSante) {
            ConventionUnionCentreSante association = new ConventionUnionCentreSante(convention, centre);
            conventionUnionCentreSanteRepository.save(association);
        }

        return centresSante;
    }

    /**
     * Associe des fédérations à une convention union
     */
    private List<Federation> associerFederations(ConventionUnion convention, List<UUID> federationIds) {
        List<Federation> federations = federationRepository.findAllById(federationIds);

        if (federations.size() != federationIds.size()) {
            throw new RuntimeException("Une ou plusieurs fédérations n'ont pas été trouvées");
        }

        for (Federation federation : federations) {
            ConventionUnionFederation association = new ConventionUnionFederation(convention, federation);
            conventionUnionFederationRepository.save(association);
        }

        return federations;
    }

    /**
     * Récupère les centres de santé associés à une convention union
     */
    private List<CentreSante> getCentresSanteByConvention(UUID conventionId) {
        List<ConventionUnionCentreSante> associations = conventionUnionCentreSanteRepository
                .findByConventionUnionId(conventionId);

        return associations.stream()
                .map(ConventionUnionCentreSante::getCentreSante)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les fédérations associées à une convention union
     */
    private List<Federation> getFederationsByConvention(UUID conventionId) {
        List<ConventionUnionFederation> associations = conventionUnionFederationRepository
                .findByConventionUnionId(conventionId);

        return associations.stream()
                .map(ConventionUnionFederation::getFederation)
                .collect(Collectors.toList());
    }

    /**
     * Sauvegarde un fichier de convention union
     */
    private String saveFile(MultipartFile file, UUID unionId, UUID conventionId) {
        try {
            // Valider la taille du fichier
            if (file.getSize() > MAX_FILE_SIZE) {
                throw new RuntimeException("Le fichier ne doit pas dépasser 20 MB");
            }

            // Valider le type de fichier (PDF uniquement)
            String contentType = file.getContentType();
            if (contentType == null || !contentType.equals(ALLOWED_CONTENT_TYPE)) {
                throw new RuntimeException("Seuls les fichiers PDF sont autorisés");
            }

            // Créer le dossier si nécessaire
            String uploadPath = UPLOAD_DIR + unionId;
            Path directory = Paths.get(uploadPath);
            if (!Files.exists(directory)) {
                Files.createDirectories(directory);
            }

            // Générer nom de fichier unique avec extension .pdf
            String filename = conventionId + ".pdf";

            // Sauvegarder le fichier
            Path filePath = directory.resolve(filename);
            Files.write(filePath, file.getBytes());

            return uploadPath + "/" + filename;
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la sauvegarde du fichier: " + e.getMessage());
        }
    }

    /**
     * Supprime un fichier de convention union
     */
    private void deleteFile(String filePath) {
        try {
            Path path = Paths.get(filePath);
            if (Files.exists(path)) {
                Files.delete(path);
            }
        } catch (IOException e) {
            // Log l'erreur mais ne bloque pas la suppression de la convention
            System.err.println("Erreur lors de la suppression du fichier: " + e.getMessage());
        }
    }

    /**
     * Télécharge le fichier PDF d'une convention union
     */
    public Resource downloadFichierConvention(UUID unionId, UUID conventionId) {
        // Récupérer la convention
        ConventionUnion convention = conventionUnionRepository
                .findByIdAndUnionIdAndDeletedAtIsNull(conventionId, unionId)
                .orElseThrow(() -> new RuntimeException("Convention non trouvée"));

        // Vérifier que le fichier existe
        if (convention.getFichierConvention() == null || convention.getFichierConvention().isEmpty()) {
            throw new RuntimeException("Aucun fichier associé à cette convention");
        }

        try {
            // Charger le fichier en tant que Resource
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
