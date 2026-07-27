package com.example.gestionmutuelles.Mutuelle.Actualite.controller;

import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Service.AuthenticationHelper;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Controller pour gérer l'upload et le téléchargement des images d'actualités
 */
@RestController
@RequestMapping("/api/v1/mutuelles/actualites/images")
public class ActualiteImageController {

    private final AuthenticationHelper authenticationHelper;
    private static final String UPLOAD_DIR = "uploads/actualites";

    public ActualiteImageController(AuthenticationHelper authenticationHelper) {
        this.authenticationHelper = authenticationHelper;
    }

    /**
     * Upload une image pour une actualité
     */
    // @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    // @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE')")
    // public ResponseEntity<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
    //     try {
    //         UUID mutuelleId = authenticationHelper.requireMutuelleId();

    //         // Validation du fichier
    //         if (file.isEmpty()) {
    //             return ResponseEntity.badRequest().body(Map.of("error", "Le fichier est vide"));
    //         }

    //         // Validation du type de fichier
    //         String contentType = file.getContentType();
    //         if (contentType == null || !contentType.startsWith("image/")) {
    //             return ResponseEntity.badRequest().body(Map.of("error", "Le fichier doit être une image"));
    //         }

    //         // Validation de la taille (max 5MB)
    //         if (file.getSize() > 5 * 1024 * 1024) {
    //             return ResponseEntity.badRequest()
    //                     .body(Map.of("error", "La taille de l'image ne doit pas dépasser 5MB"));
    //         }

    //         // Créer le dossier de destination
    //         Path uploadPath = Paths.get(UPLOAD_DIR, mutuelleId.toString());
    //         if (!Files.exists(uploadPath)) {
    //             Files.createDirectories(uploadPath);
    //         }

    //         // Générer un nom de fichier unique
    //         String originalFilename = file.getOriginalFilename();
    //         String extension = originalFilename != null && originalFilename.contains(".")
    //                 ? originalFilename.substring(originalFilename.lastIndexOf("."))
    //                 : "";
    //         String filename = UUID.randomUUID().toString() + extension;

    //         // Sauvegarder le fichier
    //         Path filePath = uploadPath.resolve(filename);
    //         Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

    //         // Construire l'URL de l'image
    //         String imageUrl = "/" + UPLOAD_DIR + "/" + mutuelleId + "/" + filename;

    //         Map<String, String> response = new HashMap<>();
    //         response.put("url", imageUrl);
    //         response.put("filename", filename);

    //         return ResponseEntity.status(HttpStatus.CREATED).body(response);

    //     } catch (IOException e) {
    //         return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
    //                 .body(Map.of("error", "Erreur lors de l'upload de l'image: " + e.getMessage()));
    //     }
    // }

    /**
     * Télécharge une image d'actualité
     */
    // @GetMapping("/{mutuelleId}/{filename}")
    // public ResponseEntity<Resource> downloadImage(
    //         @PathVariable String mutuelleId,
    //         @PathVariable String filename) {
    //     try {
    //         Path filePath = Paths.get(UPLOAD_DIR, mutuelleId, filename);
    //         Resource resource = new UrlResource(filePath.toUri());

    //         if (resource.exists() && resource.isReadable()) {
    //             // Déterminer le type de contenu
    //             String contentType = Files.probeContentType(filePath);
    //             if (contentType == null) {
    //                 contentType = "application/octet-stream";
    //             }

    //             return ResponseEntity.ok()
    //                     .contentType(MediaType.parseMediaType(contentType))
    //                     .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
    //                     .body(resource);
    //         } else {
    //             return ResponseEntity.notFound().build();
    //         }
    //     } catch (IOException e) {
    //         return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    //     }
    // }

    /**
     * Supprime une image d'actualité
     */
    // @DeleteMapping("/{filename}")
    // @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE')")
    // public ResponseEntity<Void> deleteImage(@PathVariable String filename) {
    //     try {
    //         UUID mutuelleId = authenticationHelper.requireMutuelleId();
    //         Path filePath = Paths.get(UPLOAD_DIR, mutuelleId.toString(), filename);

    //         if (Files.exists(filePath)) {
    //             Files.delete(filePath);
    //             return ResponseEntity.noContent().build();
    //         } else {
    //             return ResponseEntity.notFound().build();
    //         }
    //     } catch (IOException e) {
    //         return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    //     }
    // }
}
