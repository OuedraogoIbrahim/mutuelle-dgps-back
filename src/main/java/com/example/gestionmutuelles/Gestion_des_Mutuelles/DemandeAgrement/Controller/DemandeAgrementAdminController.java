package com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Controller;

import com.example.gestionmutuelles.Entity.DocumentAgrement;
import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Enum.StatutDemandeAgrement;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.ApprouverDemandeRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.DemandeAgrementResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.RejeterDemandeRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Service.DemandeAgrementService;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Controller ADMIN pour la gestion des demandes d'agrément
 * Accessible uniquement aux administrateurs authentifiés
 */
@RestController
@RequestMapping("/api/v1/admin/demandes-agrement")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_DGPS')")
public class DemandeAgrementAdminController {

    private final DemandeAgrementService demandeAgrementService;
    private final UserRepository userRepository;

    public DemandeAgrementAdminController(
            DemandeAgrementService demandeAgrementService,
            UserRepository userRepository) {
        this.demandeAgrementService = demandeAgrementService;
        this.userRepository = userRepository;
    }

    /**
     * Lister toutes les demandes avec pagination et filtres optionnels
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> listerDemandes(
            @RequestParam(required = false) String nom,
            @RequestParam(required = false) String statut,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "dateSoumission") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("asc")
                    ? Sort.by(sortBy).ascending()
                    : Sort.by(sortBy).descending();

            Pageable pageable = PageRequest.of(page, size, sort);

            // Convertir le statut si fourni
            StatutDemandeAgrement statutEnum = null;
            if (statut != null && !statut.isEmpty()) {
                try {
                    statutEnum = StatutDemandeAgrement.valueOf(statut.toUpperCase());
                } catch (IllegalArgumentException e) {
                    Map<String, Object> error = new HashMap<>();
                    error.put("success", false);
                    error.put("message", "Statut invalide: " + statut);
                    error.put("error", "VALIDATION_ERROR");
                    return ResponseEntity.badRequest().body(error);
                }
            }

            Page<DemandeAgrementResponse> demandes = demandeAgrementService.listerDemandes(nom, statutEnum, pageable);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", demandes.getContent());
            result.put("currentPage", demandes.getNumber());
            result.put("totalItems", demandes.getTotalElements());
            result.put("totalPages", demandes.getTotalPages());

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération des demandes");
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Récupérer une demande par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getDemandeById(@PathVariable UUID id) {
        try {
            DemandeAgrementResponse response = demandeAgrementService.getDemandeById(id);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", response);

            return ResponseEntity.ok(result);

        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération de la demande");
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Approuver une demande d'agrément et créer la mutuelle
     */
    @PostMapping("/{id}/approuver")
    public ResponseEntity<Map<String, Object>> approuverDemande(
            @PathVariable UUID id,
            @Valid @RequestBody ApprouverDemandeRequest request) {
        try {
            // Récupérer l'utilisateur connecté depuis le SecurityContext
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User admin = (User) authentication.getPrincipal();

            DemandeAgrementResponse response = demandeAgrementService.approuverDemande(
                    id, admin.getId(), request);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "Demande approuvée avec succès. La mutuelle a été créée.");
            result.put("data", response);

            return ResponseEntity.ok(result);

        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);

        } catch (IllegalStateException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de l'approbation de la demande");
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Rejeter une demande d'agrément
     */
    @PostMapping("/{id}/rejeter")
    public ResponseEntity<Map<String, Object>> rejeterDemande(
            @PathVariable UUID id,
            @Valid @RequestBody RejeterDemandeRequest request) {
        try {
            // Récupérer l'utilisateur connecté depuis le SecurityContext
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User admin = (User) authentication.getPrincipal();

            DemandeAgrementResponse response = demandeAgrementService.rejeterDemande(
                    id, admin.getId(), request);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "Demande rejetée avec succès");
            result.put("data", response);

            return ResponseEntity.ok(result);

        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);

        } catch (IllegalStateException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors du rejet de la demande");
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Visualiser un document (inline - pour iframe/embed)
     * Version admin simplifiée qui ne nécessite que le documentId
     */
    @GetMapping("/documents/{documentId}/view")
    public ResponseEntity<Resource> viewDocument(@PathVariable UUID documentId) {
        try {
            String cheminFichier = demandeAgrementService.getDocumentPathById(documentId);
            DocumentAgrement document = demandeAgrementService.getDocumentById(documentId);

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
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + document.getNomFichier() + "\"")
                    .body(resource);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Télécharger un document (attachment - force le téléchargement)
     * Version admin simplifiée qui ne nécessite que le documentId
     */
    @GetMapping("/documents/{documentId}/download")
    public ResponseEntity<Resource> downloadDocument(@PathVariable UUID documentId) {
        try {
            String cheminFichier = demandeAgrementService.getDocumentPathById(documentId);
            DocumentAgrement document = demandeAgrementService.getDocumentById(documentId);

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
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + document.getNomFichier() + "\"")
                    .body(resource);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
