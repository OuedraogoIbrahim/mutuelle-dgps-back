package com.example.gestionmutuelles.Union.Convention.Controller;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Union.Convention.Service.ConventionUnionService;
import com.example.gestionmutuelles.Union.Convention.dto.ConventionUnionRequest;
import com.example.gestionmutuelles.Union.Convention.dto.ConventionUnionResponse;
import com.example.gestionmutuelles.exception.GlobalExceptionHandler;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Controller pour la gestion des conventions par les unions
 */
@RestController
@RequestMapping("/api/v1/union/conventions")
@PreAuthorize("hasRole('UTILISATEUR_UNION')")
public class ConventionUnionController {

    private final ConventionUnionService conventionUnionService;

    public ConventionUnionController(ConventionUnionService conventionUnionService) {
        this.conventionUnionService = conventionUnionService;
    }

    /**
     * Récupère l'utilisateur connecté
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (User) authentication.getPrincipal();
    }

    /**
     * Récupère l'ID de l'union de l'utilisateur connecté
     */
    private UUID getCurrentUnionId() {
        User user = getCurrentUser();
        if (user.getUnionId() == null) {
            throw new RuntimeException("Aucune union associée à ce compte");
        }
        return user.getUnionId();
    }

    /**
     * Créer une convention
     * POST /api/v1/union/conventions
     */
    @PostMapping(consumes = { "multipart/form-data" })
    public ResponseEntity<?> createConvention(
            @Valid @RequestPart("convention") ConventionUnionRequest request,
            @RequestPart(value = "fichier", required = false) MultipartFile fichier) {
        try {
            UUID unionId = getCurrentUnionId();
            ConventionUnionResponse response = conventionUnionService.createConvention(unionId, request, fichier);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            // Vérifier si c'est un conflit de convention active
            if (e.getMessage() != null
                    && e.getMessage().contains("Les centres de santé suivants ont déjà une convention active")) {
                GlobalExceptionHandler.ErrorResponse errorResponse = new GlobalExceptionHandler.ErrorResponse(
                        LocalDateTime.now(),
                        409,
                        e.getMessage());
                return ResponseEntity.status(409).body(errorResponse); // 409 Conflict
            }
            throw e;
        }
    }

    /**
     * Récupérer toutes les conventions de l'union connectée
     * GET /api/v1/union/conventions
     * Filtres optionnels :
     * - reference : référence de la convention
     * - dateDebut : date de début (>=)
     * - centreSanteId : ID du centre de santé
     * - federationId : ID de la fédération
     */
    @GetMapping
    public ResponseEntity<Page<ConventionUnionResponse>> getMyConventions(
            @RequestParam(required = false) String reference, @RequestParam(required = false) LocalDate dateDebut,
            @RequestParam(required = false) UUID centreSanteId, @RequestParam(required = false) UUID federationId,
            @PageableDefault(size = 20, sort = "dateDebut", direction = Sort.Direction.DESC) Pageable pageable) {
        UUID unionId = getCurrentUnionId();
        Page<ConventionUnionResponse> page = conventionUnionService.getConventionsByUnion(
                unionId, reference, dateDebut, centreSanteId, federationId, pageable);
        return ResponseEntity.ok(page);
    }

    /**
     * Récupérer une convention par ID
     * GET /api/v1/union/conventions/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ConventionUnionResponse> getConventionById(@PathVariable UUID id) {
        UUID unionId = getCurrentUnionId();
        ConventionUnionResponse response = conventionUnionService.getConventionById(unionId, id);
        return ResponseEntity.ok(response);
    }

    /**
     * Mettre à jour une convention
     * PUT /api/v1/union/conventions/{id}
     */
    @PutMapping(value = "/{id}", consumes = { "multipart/form-data" })
    public ResponseEntity<ConventionUnionResponse> updateConvention(
            @PathVariable UUID id,
            @Valid @RequestPart("convention") ConventionUnionRequest request,
            @RequestPart(value = "fichier", required = false) MultipartFile fichier) {
        UUID unionId = getCurrentUnionId();
        ConventionUnionResponse response = conventionUnionService.updateConvention(unionId, id, request, fichier);
        return ResponseEntity.ok(response);
    }

    /**
     * Télécharger le fichier d'une convention
     * GET /api/v1/union/conventions/{id}/fichier
     */
    @GetMapping("/{id}/fichier")
    public ResponseEntity<Resource> downloadFichierConvention(@PathVariable UUID id) {
        UUID unionId = getCurrentUnionId();
        Resource resource = conventionUnionService.downloadFichierConvention(unionId, id);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"convention_" + id + ".pdf\"")
                .body(resource);
    }

    /**
     * Activer/Désactiver une convention
     * PUT /api/v1/union/conventions/{id}/toggle-actif
     */
    @PutMapping("/{id}/toggle-actif")
    public ResponseEntity<?> toggleActifConvention(@PathVariable UUID id) {
        UUID unionId = getCurrentUnionId();
        try {
            ConventionUnionResponse response = conventionUnionService.toggleActifConvention(unionId, id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            // Vérifier si c'est un conflit d'activation
            if (e.getMessage() != null && e.getMessage().contains("Impossible d'activer")) {
                GlobalExceptionHandler.ErrorResponse errorResponse = new GlobalExceptionHandler.ErrorResponse(
                        LocalDateTime.now(),
                        409,
                        e.getMessage());
                return ResponseEntity.status(409).body(errorResponse); // 409 Conflict avec détails
            }
            throw e;
        }
    }

    /**
     * Supprimer une convention
     * DELETE /api/v1/union/conventions/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteConvention(@PathVariable UUID id) {
        UUID unionId = getCurrentUnionId();
        conventionUnionService.deleteConvention(unionId, id);
        return ResponseEntity.noContent().build();
    }
}
