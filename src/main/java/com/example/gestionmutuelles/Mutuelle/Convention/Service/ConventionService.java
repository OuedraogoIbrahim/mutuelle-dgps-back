package com.example.gestionmutuelles.Mutuelle.Convention.Service;

import com.example.gestionmutuelles.Entity.CentreSante;
import com.example.gestionmutuelles.Entity.Convention;
import com.example.gestionmutuelles.Entity.ConventionCentreSante;
import com.example.gestionmutuelles.Entity.Mutuelle;
import com.example.gestionmutuelles.Enum.StatutMutuelle;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.repository.MutuelleRepository;
import com.example.gestionmutuelles.Mutuelle.Convention.Repository.ConventionCentreSanteRepository;
import com.example.gestionmutuelles.Mutuelle.Convention.Repository.ConventionRepository;
import com.example.gestionmutuelles.Mutuelle.Convention.dto.ConventionRequest;
import com.example.gestionmutuelles.Mutuelle.Convention.dto.ConventionResponse;
import com.example.gestionmutuelles.centre_sante.CentreSanteRepository;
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
public class ConventionService {

    private static final String UPLOAD_DIR = "uploads/conventions/";
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10 MB
    private static final String ALLOWED_CONTENT_TYPE = "application/pdf";

    @PersistenceContext
    private EntityManager entityManager;

    private final ConventionRepository conventionRepository;
    private final ConventionCentreSanteRepository conventionCentreSanteRepository;
    private final MutuelleRepository mutuelleRepository;
    private final CentreSanteRepository centreSanteRepository;

    public ConventionService(
            ConventionRepository conventionRepository,
            ConventionCentreSanteRepository conventionCentreSanteRepository,
            MutuelleRepository mutuelleRepository,
            CentreSanteRepository centreSanteRepository) {
        this.conventionRepository = conventionRepository;
        this.conventionCentreSanteRepository = conventionCentreSanteRepository;
        this.mutuelleRepository = mutuelleRepository;
        this.centreSanteRepository = centreSanteRepository;
    }

    @Transactional
    public ConventionResponse createConvention(UUID mutuelleId, ConventionRequest request, MultipartFile fichier) {
        // Vérifier que la mutuelle existe
        Mutuelle mutuelle = mutuelleRepository.findById(mutuelleId)
                .orElseThrow(() -> new RuntimeException("Mutuelle non trouvée"));

        // Vérifier unicité de la référence si fournie
        if (request.reference() != null && !request.reference().isEmpty()) {
            if (conventionRepository.existsByReferenceAndMutuelleIdAndDeletedAtIsNull(request.reference(),
                    mutuelleId)) {
                throw new RuntimeException("Une convention avec cette référence existe déjà pour cette mutuelle");
            }
        }

        // Note: estActif sera toujours false à la création, donc pas de vérification de
        // conflit

        // Créer la convention avec estActif = false par défaut
        Convention convention = new Convention();
        convention.setReference(request.reference());
        convention.setDateDebut(request.dateDebut());
        convention.setTauxCouverture(request.tauxCouverture());
        convention.setDelaiContractuel(request.delaiContractuel());
        convention.setEstActif(false); // Toujours false à la création
        convention.setMutuelle(mutuelle);

        Convention savedConvention = conventionRepository.save(convention);

        // Gérer le fichier si fourni
        if (fichier != null && !fichier.isEmpty()) {
            String fichierPath = saveFile(fichier, mutuelleId, savedConvention.getId());
            savedConvention.setFichierConvention(fichierPath);
            conventionRepository.save(savedConvention);
        }

        // Associer les centres de santé
        List<CentreSante> centresSante = associerCentresSante(savedConvention, request.centresSanteIds());

        return ConventionResponse.fromEntity(savedConvention, centresSante);
    }

    public Page<ConventionResponse> getConventionsByMutuelle(
            UUID mutuelleId,
            String reference,
            LocalDate dateDebut,
            UUID centreSanteId,
            Double taux,
            Pageable pageable) {
        Page<Convention> conventions;
        List<UUID> conventionIds = null;

        // Filtrer par centre de santé si spécifié
        if (centreSanteId != null) {
            List<ConventionCentreSante> associations = conventionCentreSanteRepository
                    .findByCentreSanteId(centreSanteId);
            conventionIds = associations.stream()
                    .map(assoc -> assoc.getConvention().getId())
                    .collect(Collectors.toList());

            if (conventionIds.isEmpty()) {
                return Page.empty(pageable);
            }
        }

        // Construire la requête avec tous les filtres
        conventions = conventionRepository.findByFilters(
                mutuelleId,
                reference,
                dateDebut,
                conventionIds,
                taux,
                pageable);

        return conventions.map(convention -> {
            List<CentreSante> centresSante = getCentresSanteByConvention(convention.getId());
            return ConventionResponse.fromEntity(convention, centresSante);
        });
    }

    public ConventionResponse getConventionById(UUID mutuelleId, UUID conventionId) {
        Convention convention = conventionRepository.findByIdAndMutuelleIdAndDeletedAtIsNull(conventionId, mutuelleId)
                .orElseThrow(() -> new RuntimeException("Convention non trouvée"));

        List<CentreSante> centresSante = getCentresSanteByConvention(conventionId);

        return ConventionResponse.fromEntity(convention, centresSante);
    }

    @Transactional
    public ConventionResponse updateConvention(UUID mutuelleId, UUID conventionId, ConventionRequest request,
            MultipartFile fichier) {
        // Récupérer la convention
        Convention convention = conventionRepository.findByIdAndMutuelleIdAndDeletedAtIsNull(conventionId, mutuelleId)
                .orElseThrow(() -> new RuntimeException("Convention non trouvée"));

        // Vérifier unicité de la référence si modifiée
        if (request.reference() != null && !request.reference().isEmpty()) {
            if (!request.reference().equals(convention.getReference())) {
                if (conventionRepository.existsByReferenceAndMutuelleIdAndDeletedAtIsNull(request.reference(),
                        mutuelleId)) {
                    throw new RuntimeException("Une convention avec cette référence existe déjà pour cette mutuelle");
                }
            }
        }

        // Note: estActif ne peut pas être modifié via cet endpoint

        // Mettre à jour les champs (estActif ne peut pas être modifié via cet endpoint)
        convention.setReference(request.reference());
        convention.setDateDebut(request.dateDebut());
        convention.setTauxCouverture(request.tauxCouverture());
        convention.setDelaiContractuel(request.delaiContractuel());
        convention.setUpdatedAt(LocalDateTime.now());

        // Gérer le nouveau fichier si fourni
        if (fichier != null && !fichier.isEmpty()) {
            // Supprimer l'ancien fichier
            if (convention.getFichierConvention() != null) {
                deleteFile(convention.getFichierConvention());
            }
            // Sauvegarder le nouveau fichier
            String fichierPath = saveFile(fichier, mutuelleId, conventionId);
            convention.setFichierConvention(fichierPath);
        }

        Convention updatedConvention = conventionRepository.save(convention);

        // Supprimer les anciennes associations
        conventionCentreSanteRepository.deleteByConventionId(conventionId);

        // Forcer la suppression en base avant d'insérer les nouvelles associations
        entityManager.flush();

        // Créer les nouvelles associations
        List<CentreSante> centresSante = associerCentresSante(updatedConvention, request.centresSanteIds());

        return ConventionResponse.fromEntity(updatedConvention, centresSante);
    }

    @Transactional
    public void deleteConvention(UUID mutuelleId, UUID conventionId) {
        Convention convention = conventionRepository.findByIdAndMutuelleIdAndDeletedAtIsNull(conventionId, mutuelleId)
                .orElseThrow(() -> new RuntimeException("Convention non trouvée"));

        // Supprimer le fichier si existe
        if (convention.getFichierConvention() != null) {
            deleteFile(convention.getFichierConvention());
        }

        // Soft delete
        convention.setDeletedAt(LocalDateTime.now());
        conventionRepository.save(convention);

        // Supprimer les associations
        conventionCentreSanteRepository.deleteByConventionId(conventionId);
    }

    /**
     * Active ou désactive une convention
     * Si activation : vérifier qu'aucun centre de santé n'a déjà une convention
     * active
     */
    @Transactional
    public ConventionResponse toggleActifConvention(UUID mutuelleId, UUID conventionId) {
        Convention convention = conventionRepository.findByIdAndMutuelleIdAndDeletedAtIsNull(conventionId, mutuelleId)
                .orElseThrow(() -> new RuntimeException("Convention non trouvée"));

        // Si on veut ACTIVER la convention (passer de false à true)
        if (!convention.getEstActif()) {
            // Récupérer les centres de santé associés à cette convention
            List<CentreSante> centresSante = getCentresSanteByConvention(conventionId);
            List<UUID> centresSanteIds = centresSante.stream()
                    .map(CentreSante::getId)
                    .collect(Collectors.toList());

            // Vérifier s'il y a d'autres conventions actives pour les mêmes centres
            List<Convention> conventionsActives = conventionRepository.findConventionsActivesByCentresSante(
                    mutuelleId,
                    centresSanteIds);

            if (!conventionsActives.isEmpty()) {
                // Construire un message détaillé avec les centres concernés
                StringBuilder message = new StringBuilder(
                        "Impossible d'activer cette convention. Les centres de santé suivants ont déjà une convention active : ");

                // Récupérer toutes les associations pour les conventions actives
                List<UUID> conventionIds = conventionsActives.stream()
                        .map(Convention::getId)
                        .collect(Collectors.toList());

                List<ConventionCentreSante> associations = conventionCentreSanteRepository
                        .findByConventionIdIn(conventionIds);

                // Filtrer pour ne garder que ceux qui sont dans la liste demandée
                List<ConventionCentreSante> conflits = associations.stream()
                        .filter(assoc -> centresSanteIds.contains(assoc.getCentreSante().getId()))
                        .collect(Collectors.toList());

                // Construire le message d'erreur détaillé
                for (int i = 0; i < conflits.size(); i++) {
                    ConventionCentreSante assoc = conflits.get(i);
                    message.append(assoc.getCentreSante().getNom());

                    if (i < conflits.size() - 1) {
                        message.append("; ");
                    }
                }

                throw new RuntimeException(message.toString());
            }
        }

        // Inverser le statut actif
        convention.setEstActif(!convention.getEstActif());
        Convention updatedConvention = conventionRepository.save(convention);

        List<CentreSante> centresSante = getCentresSanteByConvention(conventionId);
        return ConventionResponse.fromEntity(updatedConvention, centresSante);
    }

    /**
     * Associe des centres de santé à une convention
     */
    private List<CentreSante> associerCentresSante(Convention convention, List<UUID> centresSanteIds) {
        List<CentreSante> centresSante = centreSanteRepository.findAllById(centresSanteIds);

        if (centresSante.size() != centresSanteIds.size()) {
            throw new RuntimeException("Un ou plusieurs centres de santé n'ont pas été trouvés");
        }

        for (CentreSante centre : centresSante) {
            ConventionCentreSante association = new ConventionCentreSante(convention, centre);
            conventionCentreSanteRepository.save(association);
        }

        return centresSante;
    }

    /**
     * Récupère les centres de santé associés à une convention
     */
    private List<CentreSante> getCentresSanteByConvention(UUID conventionId) {
        List<ConventionCentreSante> associations = conventionCentreSanteRepository.findByConventionId(conventionId);

        return associations.stream()
                .map(ConventionCentreSante::getCentreSante)
                .collect(Collectors.toList());
    }

    /**
     * Sauvegarde un fichier de convention
     */
    private String saveFile(MultipartFile file, UUID mutuelleId, UUID conventionId) {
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
            String uploadPath = UPLOAD_DIR + mutuelleId;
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
     * Supprime un fichier de convention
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
     * Télécharge le fichier PDF d'une convention
     */
    public Resource downloadFichierConvention(UUID mutuelleId, UUID conventionId) {
        // Récupérer la convention
        Convention convention = conventionRepository.findByIdAndMutuelleIdAndDeletedAtIsNull(conventionId, mutuelleId)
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
