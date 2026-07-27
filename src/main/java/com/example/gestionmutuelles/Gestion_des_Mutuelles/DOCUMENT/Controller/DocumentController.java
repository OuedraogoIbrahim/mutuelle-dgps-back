package com.example.gestionmutuelles.Gestion_des_Mutuelles.DOCUMENT.Controller;

import com.example.gestionmutuelles.Enum.StatutDocument;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DOCUMENT.DTO.DocumentDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DOCUMENT.Service.DocumentService;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DOCUMENT.Service.FileStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {

    private final DocumentService documentService;
    private final FileStorageService fileStorageService;

    public DocumentController(DocumentService documentService, FileStorageService fileStorageService) {
        this.documentService = documentService;
        this.fileStorageService = fileStorageService;
    }

    /**
     * Récupère l'ID de l'utilisateur connecté depuis le token JWT
     */
    private UUID getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null
                && authentication.getPrincipal() instanceof com.example.gestionmutuelles.Entity.User) {
            com.example.gestionmutuelles.Entity.User user = (com.example.gestionmutuelles.Entity.User) authentication
                    .getPrincipal();
            return user.getId();
        }
        throw new RuntimeException("Utilisateur non authentifié");
    }

    /**
     * Vérifie si le fichier est un PDF
     */
    private boolean isPDF(MultipartFile file) {
        String originalFileName = file.getOriginalFilename();
        String contentType = file.getContentType();

        // Vérifier l'extension du fichier
        if (originalFileName != null) {
            String extension = originalFileName.substring(originalFileName.lastIndexOf(".") + 1).toLowerCase();
            if (!extension.equals("pdf")) {
                return false;
            }
        }

        // Vérifier le type MIME
        if (contentType != null && !contentType.equals("application/pdf")) {
            return false;
        }

        return true;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentDTO> uploadDocument(
            @RequestParam("titre") String titre,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("file") MultipartFile file) {

        try {
            // Vérifier que le fichier est un PDF
            if (!isPDF(file)) {
                throw new IllegalArgumentException("Seuls les fichiers PDF sont autorisés");
            }

            UUID userId = getCurrentUserId();
            DocumentDTO document = documentService.uploadDocument(titre, description, file, userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(document);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de l'upload du document : " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentDTO> getDocument(@PathVariable UUID id) {
        DocumentDTO document = documentService.getDocumentById(id);
        return ResponseEntity.ok(document);
    }

    @GetMapping
    public ResponseEntity<List<DocumentDTO>> getAllDocuments() {
        List<DocumentDTO> documents = documentService.getAllDocuments();
        return ResponseEntity.ok(documents);
    }

    // @GetMapping("/statut/{statut}")
    // public ResponseEntity<List<DocumentDTO>> getDocumentsByStatut(@PathVariable StatutDocument statut) {
    //     List<DocumentDTO> documents = documentService.getDocumentsByStatut(statut);
    //     return ResponseEntity.ok(documents);
    // }

    // @GetMapping("/user/{userId}")
    // public ResponseEntity<List<DocumentDTO>> getDocumentsByUser(@PathVariable UUID userId) {
    //     List<DocumentDTO> documents = documentService.getDocumentsByUser(userId);
    //     return ResponseEntity.ok(documents);
    // }

    // @GetMapping("/search")
    // public ResponseEntity<List<DocumentDTO>> searchDocuments(@RequestParam String titre) {
    //     List<DocumentDTO> documents = documentService.searchDocuments(titre);
    //     return ResponseEntity.ok(documents);
    // }

    @PutMapping("/{id}")
    public ResponseEntity<DocumentDTO> updateDocument(
            @PathVariable UUID id,
            @RequestParam(required = false) String titre,
            @RequestParam(required = false) String description) {

        UUID userId = getCurrentUserId();
        DocumentDTO document = documentService.updateDocument(id, titre, description, userId);
        return ResponseEntity.ok(document);
    }

    @PatchMapping("/{id}/publier")
    public ResponseEntity<DocumentDTO> publierDocument(@PathVariable UUID id) {
        UUID userId = getCurrentUserId();
        DocumentDTO document = documentService.changerStatut(id, StatutDocument.PUBLIE, userId);
        return ResponseEntity.ok(document);
    }

    @PatchMapping("/{id}/archiver")
    public ResponseEntity<DocumentDTO> archiverDocument(@PathVariable UUID id) {
        UUID userId = getCurrentUserId();
        DocumentDTO document = documentService.changerStatut(id, StatutDocument.ARCHIVE, userId);
        return ResponseEntity.ok(document);
    }

    @PatchMapping("/{id}/brouillon")
    public ResponseEntity<DocumentDTO> remettreBrouillon(@PathVariable UUID id) {
        UUID userId = getCurrentUserId();
        DocumentDTO document = documentService.changerStatut(id, StatutDocument.BROUILLON, userId);
        return ResponseEntity.ok(document);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(@PathVariable UUID id) {
        documentService.deleteDocument(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/download/{fileName:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String fileName) {
        Resource resource = fileStorageService.loadFileAsResource(fileName);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}
