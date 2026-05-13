package com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Controller;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Service.DemandeAgrementService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Controller pour servir les documents uploadés (visualisation/téléchargement)
 * Accessible publiquement pour permettre l'affichage dans iframe/embed
 */
@RestController
@RequestMapping("/api/public/demandes-agrement")
@CrossOrigin(origins = "*")
public class DocumentViewController {

    private final DemandeAgrementService demandeAgrementService;

    public DocumentViewController(DemandeAgrementService demandeAgrementService) {
        this.demandeAgrementService = demandeAgrementService;
    }

    /**
     * Visualiser un document dans le navigateur (inline - pour iframe/embed)
     */
    @GetMapping("/{demandeId}/documents/{documentId}/view")
    public ResponseEntity<Resource> viewDocument(
            @PathVariable UUID demandeId,
            @PathVariable UUID documentId) {
        try {
            // Récupérer le chemin du fichier depuis la base de données
            String cheminFichier = demandeAgrementService.getDocumentPath(demandeId, documentId);

            Path filePath = Paths.get(cheminFichier);
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            // Déterminer le type MIME
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            // Retourner le fichier avec inline (affichage dans navigateur)
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Télécharger un document (attachment - force le téléchargement)
     */
    @GetMapping("/{demandeId}/documents/{documentId}/download")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable UUID demandeId,
            @PathVariable UUID documentId) {
        try {
            // Récupérer le chemin du fichier depuis la base de données
            String cheminFichier = demandeAgrementService.getDocumentPath(demandeId, documentId);

            Path filePath = Paths.get(cheminFichier);
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            // Déterminer le type MIME
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            // Retourner le fichier avec attachment (force le téléchargement)
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
