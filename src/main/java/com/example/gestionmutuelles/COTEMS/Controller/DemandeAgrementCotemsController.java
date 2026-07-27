package com.example.gestionmutuelles.COTEMS.Controller;

import com.example.gestionmutuelles.COTEMS.DTO.ApprouverDemandeRequest;
import com.example.gestionmutuelles.COTEMS.DTO.RejeterDemandeRequest;
import com.example.gestionmutuelles.Entity.DocumentAgrement;
import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Enum.StatutDemandeAgrement;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.DemandeAgrementResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Service.DemandeAgrementService;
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
 * Controller COTEMS pour la gestion des demandes d'agrément
 * Accessible uniquement au rôle SECRETARIAT_COTEMS
 */
@RestController
@RequestMapping("/api/v1/cotems/demandes-agrement")
@PreAuthorize("hasRole('SECRETARIAT_COTEMS')")
public class DemandeAgrementCotemsController {

    private final DemandeAgrementService demandeAgrementService;

    public DemandeAgrementCotemsController(
            DemandeAgrementService demandeAgrementService) {
        this.demandeAgrementService = demandeAgrementService;
    }

    /**
     * Lister toutes les demandes avec filtres optionnels et pagination
     * GET
     * /api/v1/cotems/demandes-agrement?nom=mutuelle&statut=EN_ATTENTE&page=0&size=10
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> listerDemandes(
            @RequestParam(required = false) String nom,
            @RequestParam(required = false) StatutDemandeAgrement statut,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "dateSoumission") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("asc")
                    ? Sort.by(sortBy).ascending()
                    : Sort.by(sortBy).descending();

            Pageable pageable = PageRequest.of(page, size, sort);
            Page<DemandeAgrementResponse> demandes = demandeAgrementService.listerDemandes(nom, statut, pageable);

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
    @PreAuthorize("hasAnyRole('SECRETARIAT_COTEMS', 'VALIDATEUR_AGREMENT')")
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
     * Réservé au SECRETARIAT_COTEMS uniquement
     */
    // @PostMapping("/{id}/approuver")
    // @PreAuthorize("hasRole('SECRETARIAT_COTEMS')")
    // public ResponseEntity<Map<String, Object>> approuverDemande(
    //         @PathVariable UUID id,
    //         @Valid @RequestBody ApprouverDemandeRequest request) {
    //     try {
    //         // Récupérer l'utilisateur connecté depuis le SecurityContext
    //         Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    //         User cotemsUser = (User) authentication.getPrincipal();

    //         // Convertir le DTO COTEMS en DTO DemandeAgrement
    //         com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.ApprouverDemandeRequest serviceRequest = new com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.ApprouverDemandeRequest();
    //         serviceRequest.setCommentaireAdmin(request.getCommentaireAdmin());

    //         DemandeAgrementResponse response = demandeAgrementService.approuverDemande(
    //                 id, cotemsUser.getId(), serviceRequest);

    //         Map<String, Object> result = new HashMap<>();
    //         result.put("success", true);
    //         result.put("message", "Demande approuvée avec succès. La mutuelle a été créée.");
    //         result.put("data", response);

    //         return ResponseEntity.ok(result);

    //     } catch (IllegalArgumentException e) {
    //         Map<String, Object> error = new HashMap<>();
    //         error.put("success", false);
    //         error.put("message", e.getMessage());
    //         return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);

    //     } catch (IllegalStateException e) {
    //         Map<String, Object> error = new HashMap<>();
    //         error.put("success", false);
    //         error.put("message", e.getMessage());
    //         return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);

    //     } catch (Exception e) {
    //         Map<String, Object> error = new HashMap<>();
    //         error.put("success", false);
    //         error.put("message", "Erreur lors de l'approbation de la demande");
    //         error.put("error", e.getMessage());
    //         return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    //     }
    // }

    /**
     * Rejeter une demande d'agrément
     * Réservé au SECRETARIAT_COTEMS uniquement
     */
    // @PostMapping("/{id}/rejeter")
    // @PreAuthorize("hasRole('SECRETARIAT_COTEMS')")
    // public ResponseEntity<Map<String, Object>> rejeterDemande(
    //         @PathVariable UUID id,
    //         @Valid @RequestBody RejeterDemandeRequest request) {
    //     try {
    //         // Récupérer l'utilisateur connecté depuis le SecurityContext
    //         Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    //         User cotemsUser = (User) authentication.getPrincipal();

    //         // Convertir le DTO COTEMS en DTO DemandeAgrement
    //         com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.RejeterDemandeRequest serviceRequest = new com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.RejeterDemandeRequest();
    //         serviceRequest.setMotifRejet(request.getMotifRejet());
    //         serviceRequest.setCommentaireAdmin(request.getCommentaireAdmin());

    //         DemandeAgrementResponse response = demandeAgrementService.rejeterDemande(
    //                 id, cotemsUser.getId(), serviceRequest);

    //         Map<String, Object> result = new HashMap<>();
    //         result.put("success", true);
    //         result.put("message", "Demande rejetée avec succès");
    //         result.put("data", response);

    //         return ResponseEntity.ok(result);

    //     } catch (IllegalArgumentException e) {
    //         Map<String, Object> error = new HashMap<>();
    //         error.put("success", false);
    //         error.put("message", e.getMessage());
    //         return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);

    //     } catch (IllegalStateException e) {
    //         Map<String, Object> error = new HashMap<>();
    //         error.put("success", false);
    //         error.put("message", e.getMessage());
    //         return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);

    //     } catch (Exception e) {
    //         Map<String, Object> error = new HashMap<>();
    //         error.put("success", false);
    //         error.put("message", "Erreur lors du rejet de la demande");
    //         error.put("error", e.getMessage());
    //         return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    //     }
    // }

    /**
     * Lister toutes les demandes d'agrément des FÉDÉRATIONS avec filtres optionnels
     * et pagination
     * GET
     * /api/v1/cotems/demandes-agrement/federations?nom=federation&statut=EN_ATTENTE&page=0&size=10
     */
    @GetMapping("/federations")
    public ResponseEntity<Map<String, Object>> listerDemandesFederations(
            @RequestParam(required = false) String nom,
            @RequestParam(required = false) StatutDemandeAgrement statut,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "dateSoumission") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("asc")
                    ? Sort.by(sortBy).ascending()
                    : Sort.by(sortBy).descending();

            Pageable pageable = PageRequest.of(page, size, sort);
            Page<DemandeAgrementResponse> demandes = demandeAgrementService.listerDemandesFederations(nom, statut,
                    pageable);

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
            error.put("message", "Erreur lors de la récupération des demandes de fédérations");
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Récupérer une demande d'agrément d'une FÉDÉRATION par ID
     */
    @GetMapping("/federations/{id}")
    @PreAuthorize("hasAnyRole('SECRETARIAT_COTEMS', 'VALIDATEUR_AGREMENT')")
    public ResponseEntity<Map<String, Object>> getDemandeFederationById(@PathVariable UUID id) {
        try {
            DemandeAgrementResponse response = demandeAgrementService.getDemandeFederationById(id);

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
            error.put("message", "Erreur lors de la récupération de la demande de fédération");
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Lister toutes les demandes d'agrément des UNIONS avec filtres optionnels et
     * pagination
     * GET
     * /api/v1/cotems/demandes-agrement/unions?nom=union&statut=EN_ATTENTE&page=0&size=10
     */
    @GetMapping("/unions")
    public ResponseEntity<Map<String, Object>> listerDemandesUnions(
            @RequestParam(required = false) String nom,
            @RequestParam(required = false) StatutDemandeAgrement statut,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "dateSoumission") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("asc")
                    ? Sort.by(sortBy).ascending()
                    : Sort.by(sortBy).descending();

            Pageable pageable = PageRequest.of(page, size, sort);
            Page<DemandeAgrementResponse> demandes = demandeAgrementService.listerDemandesUnions(nom, statut, pageable);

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
            error.put("message", "Erreur lors de la récupération des demandes d'unions");
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Récupérer une demande d'agrément d'une UNION par ID
     */
    @GetMapping("/unions/{id}")
    @PreAuthorize("hasAnyRole('SECRETARIAT_COTEMS', 'VALIDATEUR_AGREMENT')")
    public ResponseEntity<Map<String, Object>> getDemandeUnionById(@PathVariable UUID id) {
        try {
            DemandeAgrementResponse response = demandeAgrementService.getDemandeUnionById(id);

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
            error.put("message", "Erreur lors de la récupération de la demande d'union");
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Visualiser un document (inline - pour iframe/embed)
     * Version COTEMS simplifiée qui ne nécessite que le documentId
     */
    @GetMapping("/documents/{documentId}/view")
    @PreAuthorize("hasAnyRole('SECRETARIAT_COTEMS', 'VALIDATEUR_AGREMENT')")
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
     * Version COTEMS simplifiée qui ne nécessite que le documentId
     */
    @GetMapping("/documents/{documentId}/download")
    @PreAuthorize("hasAnyRole('SECRETARIAT_COTEMS', 'VALIDATEUR_AGREMENT')")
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
