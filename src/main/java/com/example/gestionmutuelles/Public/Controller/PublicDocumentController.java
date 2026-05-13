package com.example.gestionmutuelles.Public.Controller;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.DOCUMENT.DTO.DocumentDTO;
import com.example.gestionmutuelles.Public.Service.PublicDocumentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Controller public pour l'affichage et le téléchargement des documents publiés
 * Accessible sans authentification
 */
@RestController
@RequestMapping("/api/public/documents")
@CrossOrigin(origins = "*")
public class PublicDocumentController {

    private static final Logger logger = LoggerFactory.getLogger(PublicDocumentController.class);
    private final PublicDocumentService publicDocumentService;

    public PublicDocumentController(PublicDocumentService publicDocumentService) {
        this.publicDocumentService = publicDocumentService;
    }

    /**
     * Liste paginée des documents publiés avec filtres optionnels
     * GET /api/public/documents?page=0&size=10&titre=guide
     */
    @GetMapping
    public ResponseEntity<Page<DocumentDTO>> getDocumentsPublies(
            @PageableDefault(size = 10) Pageable pageable,
            @RequestParam(required = false) String titre) {
        Page<DocumentDTO> documents = publicDocumentService.getDocumentsPublies(pageable, titre);
        return ResponseEntity.ok(documents);
    }

    /**
     * Visualiser un document dans le navigateur (inline - pour iframe/embed)
     * GET /api/public/documents/{id}/view
     */
    @GetMapping("/{id}/view")
    public ResponseEntity<Resource> viewDocument(@PathVariable UUID id) {
        try {
            logger.info("Tentative de visualisation du document ID: {}", id);

            // Récupérer le document et vérifier qu'il est publié
            com.example.gestionmutuelles.Entity.Document document = publicDocumentService.getDocumentPublie(id);
            logger.info("Document trouvé: {}, Chemin: {}", document.getTitre(), document.getCheminFichier());

            // Charger le fichier
            Resource resource = publicDocumentService.loadDocumentAsResource(id);
            logger.info("Resource chargée: exists={}, readable={}", resource.exists(), resource.isReadable());

            if (!resource.exists() || !resource.isReadable()) {
                logger.error("Fichier non accessible pour document ID: {}", id);
                return ResponseEntity.notFound().build();
            }

            // Déterminer le type MIME
            String contentType = document.getTypeFichier();
            if (contentType == null || contentType.isEmpty()) {
                contentType = "application/octet-stream";
            }
            logger.info("Type MIME: {}", contentType);

            // Retourner le fichier avec inline (affichage dans navigateur)
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + document.getNomFichierOriginal() + "\"")
                    .body(resource);

        } catch (Exception e) {
            logger.error("Erreur lors de la visualisation du document ID: {}", id, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Télécharger un document (attachment - force le téléchargement)
     * GET /api/public/documents/{id}/download
     */
    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadDocument(@PathVariable UUID id) {
        try {
            logger.info("Tentative de téléchargement du document ID: {}", id);

            // Récupérer le document et vérifier qu'il est publié
            com.example.gestionmutuelles.Entity.Document document = publicDocumentService.getDocumentPublie(id);
            logger.info("Document trouvé: {}, Chemin: {}", document.getTitre(), document.getCheminFichier());

            // Charger le fichier
            Resource resource = publicDocumentService.loadDocumentAsResource(id);
            logger.info("Resource chargée: exists={}, readable={}", resource.exists(), resource.isReadable());

            if (!resource.exists() || !resource.isReadable()) {
                logger.error("Fichier non accessible pour document ID: {}", id);
                return ResponseEntity.notFound().build();
            }

            // Déterminer le type MIME
            String contentType = document.getTypeFichier();
            if (contentType == null || contentType.isEmpty()) {
                contentType = "application/octet-stream";
            }
            logger.info("Type MIME: {}", contentType);

            // Retourner le fichier avec attachment (force le téléchargement)
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + document.getNomFichierOriginal() + "\"")
                    .body(resource);

        } catch (Exception e) {
            logger.error("Erreur lors du téléchargement du document ID: {}", id, e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
