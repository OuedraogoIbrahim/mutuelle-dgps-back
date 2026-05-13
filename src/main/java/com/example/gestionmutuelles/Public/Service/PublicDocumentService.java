package com.example.gestionmutuelles.Public.Service;

import com.example.gestionmutuelles.Config.FileStorageConfig;
import com.example.gestionmutuelles.Entity.Document;
import com.example.gestionmutuelles.Enum.StatutDocument;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DOCUMENT.DTO.DocumentDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DOCUMENT.Repository.DocumentRepository;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service pour gérer l'accès public aux documents publiés
 */
@Service
public class PublicDocumentService {

    private static final Logger logger = LoggerFactory.getLogger(PublicDocumentService.class);
    private final DocumentRepository documentRepository;
    private final FileStorageConfig fileStorageConfig;

    public PublicDocumentService(DocumentRepository documentRepository, FileStorageConfig fileStorageConfig) {
        this.documentRepository = documentRepository;
        this.fileStorageConfig = fileStorageConfig;
    }

    /**
     * Récupère tous les documents publiés avec pagination et filtres optionnels
     */
    public Page<DocumentDTO> getDocumentsPublies(Pageable pageable, String titre) {
        Page<Document> documentsPage;

        if (titre != null && !titre.trim().isEmpty()) {
            // Recherche avec filtre sur le titre
            List<Document> documents = documentRepository.findByTitreContainingIgnoreCase(titre);
            List<Document> documentsPublies = documents.stream()
                    .filter(doc -> doc.getStatut() == StatutDocument.PUBLIE)
                    .collect(Collectors.toList());

            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), documentsPublies.size());

            List<DocumentDTO> documentDTOs = documentsPublies.subList(start, end).stream()
                    .map(this::mapToDTO)
                    .collect(Collectors.toList());

            return new PageImpl<>(documentDTOs, pageable, documentsPublies.size());
        } else {
            // Sans filtre, pagination directe
            documentsPage = documentRepository.findByStatut(StatutDocument.PUBLIE, pageable);

            List<DocumentDTO> documentDTOs = documentsPage.getContent().stream()
                    .map(this::mapToDTO)
                    .collect(Collectors.toList());

            return new PageImpl<>(documentDTOs, pageable, documentsPage.getTotalElements());
        }
    }

    /**
     * Récupère un document publié par son ID (pour obtenir les métadonnées)
     */
    public Document getDocumentPublie(UUID documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document non trouvé"));

        // Vérifier que le document est bien publié
        if (document.getStatut() != StatutDocument.PUBLIE) {
            throw new ResourceNotFoundException("Ce document n'est pas accessible publiquement");
        }

        return document;
    }

    /**
     * Charge un document publié en tant que Resource pour
     * téléchargement/visualisation
     */
    public Resource loadDocumentAsResource(UUID documentId) {
        try {
            Document document = getDocumentPublie(documentId);

            logger.info("Chemin stocké en base: {}", document.getCheminFichier());
            logger.info("Répertoire de stockage: {}", fileStorageConfig.getUploadDir());

            // Construire le chemin complet du fichier
            Path filePath = Paths.get(fileStorageConfig.getUploadDir()).resolve(document.getCheminFichier())
                    .normalize();
            logger.info("Chemin complet résolu: {}", filePath.toAbsolutePath());

            Resource resource = new UrlResource(filePath.toUri());

            logger.info("Resource existe: {}, lisible: {}", resource.exists(), resource.isReadable());

            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("Fichier non trouvé ou illisible: " + filePath.toAbsolutePath());
            }

            return resource;

        } catch (Exception e) {
            logger.error("Erreur lors du chargement du fichier", e);
            throw new RuntimeException("Erreur lors du chargement du fichier : " + e.getMessage());
        }
    }

    /**
     * Convertit une entité Document en DTO
     */
    private DocumentDTO mapToDTO(Document document) {
        DocumentDTO dto = new DocumentDTO();
        dto.setId(document.getId());
        dto.setTitre(document.getTitre());
        dto.setDescription(document.getDescription());
        dto.setCheminFichier(document.getCheminFichier());
        dto.setNomFichierOriginal(document.getNomFichierOriginal());
        dto.setTypeFichier(document.getTypeFichier());
        dto.setTailleFichier(document.getTailleFichier());
        dto.setStatut(document.getStatut());
        dto.setDateCreation(document.getDateCreation());
        dto.setDateModification(document.getDateModification());
        // Ne pas exposer les IDs des créateurs/modificateurs en public
        // dto.setCreePar(document.getCreePar());
        // dto.setModifiePar(document.getModifiePar());
        return dto;
    }
}
