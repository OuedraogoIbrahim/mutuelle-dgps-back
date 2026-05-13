package com.example.gestionmutuelles.Mutuelle.Convention.Controller;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Mutuelle.Convention.Service.ConventionService;
import com.example.gestionmutuelles.Mutuelle.Convention.dto.ConventionRequest;
import com.example.gestionmutuelles.Mutuelle.Convention.dto.ConventionResponse;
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
 * Controller pour la gestion des conventions par les mutuelles
 */
@RestController
@RequestMapping("/api/v1/mutuelle/conventions")
@PreAuthorize("hasRole('GESTIONNAIRE_MUTUELLE')")
public class ConventionController {

    private final ConventionService conventionService;

    public ConventionController(ConventionService conventionService) {
        this.conventionService = conventionService;
    }

    /**
     * Récupère l'utilisateur connecté
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (User) authentication.getPrincipal();
    }

    /**
     * Récupère l'ID de la mutuelle de l'utilisateur connecté
     */
    private UUID getCurrentMutuelleId() {
        User user = getCurrentUser();
        if (user.getMutuelleId() == null) {
            throw new RuntimeException("Aucune mutuelle associée à ce compte");
        }
        return user.getMutuelleId();
    }

    /**
     * Créer une convention
     * POST /api/v1/mutuelle/conventions
     */
    @PostMapping(consumes = { "multipart/form-data" })
    public ResponseEntity<ConventionResponse> createConvention(
            @Valid @RequestPart("convention") ConventionRequest request,
            @RequestPart(value = "fichier", required = false) MultipartFile fichier) {
        UUID mutuelleId = getCurrentMutuelleId();
        ConventionResponse response = conventionService.createConvention(mutuelleId, request, fichier);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Récupérer toutes les conventions de la mutuelle connectée
     * GET /api/v1/mutuelle/conventions
     * Filtres optionnels :
     * - reference : référence de la convention
     * - dateDebut : date de début (>=)
     * - dateFin : date de fin (<=)
     * - centreSanteId : ID du centre de santé
     * - taux : taux maximum de couverture (<=)
     */
    @GetMapping
    public ResponseEntity<Page<ConventionResponse>> getMyConventions(
            @RequestParam(required = false) String reference,
            @RequestParam(required = false) LocalDate dateDebut,
            @RequestParam(required = false) UUID centreSanteId,
            @RequestParam(required = false) Double taux,
            @PageableDefault(size = 20, sort = "dateDebut", direction = Sort.Direction.DESC) Pageable pageable) {
        UUID mutuelleId = getCurrentMutuelleId();
        Page<ConventionResponse> page = conventionService.getConventionsByMutuelle(
                mutuelleId, reference, dateDebut, centreSanteId, taux, pageable);
        return ResponseEntity.ok(page);
    }

    /**
     * Récupérer une convention par ID
     * GET /api/v1/mutuelle/conventions/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ConventionResponse> getConventionById(@PathVariable UUID id) {
        UUID mutuelleId = getCurrentMutuelleId();
        ConventionResponse response = conventionService.getConventionById(mutuelleId, id);
        return ResponseEntity.ok(response);
    }

    /**
     * Mettre à jour une convention
     * PUT /api/v1/mutuelle/conventions/{id}
     */
    @PutMapping(value = "/{id}", consumes = { "multipart/form-data" })
    public ResponseEntity<ConventionResponse> updateConvention(
            @PathVariable UUID id,
            @Valid @RequestPart("convention") ConventionRequest request,
            @RequestPart(value = "fichier", required = false) MultipartFile fichier) {
        UUID mutuelleId = getCurrentMutuelleId();
        ConventionResponse response = conventionService.updateConvention(mutuelleId, id, request, fichier);
        return ResponseEntity.ok(response);
    }

    /**
     * Télécharger le fichier d'une convention
     * GET /api/v1/mutuelle/conventions/{id}/fichier
     */
    @GetMapping("/{id}/fichier")
    public ResponseEntity<Resource> downloadFichierConvention(@PathVariable UUID id) {
        UUID mutuelleId = getCurrentMutuelleId();
        Resource resource = conventionService.downloadFichierConvention(mutuelleId, id);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"convention_" + id + ".pdf\"")
                .body(resource);
    }

    /**
     * Activer/Désactiver une convention
     * PUT /api/v1/mutuelle/conventions/{id}/toggle-actif
     */
    @PutMapping("/{id}/toggle-actif")
    public ResponseEntity<?> toggleActifConvention(@PathVariable UUID id) {
        UUID mutuelleId = getCurrentMutuelleId();
        try {
            ConventionResponse response = conventionService.toggleActifConvention(mutuelleId, id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            // Vérifier si c'est un conflit d'activation
            if (e.getMessage() != null && e.getMessage().contains("Impossible d'activer")) {
                GlobalExceptionHandler.ErrorResponse errorResponse = new GlobalExceptionHandler.ErrorResponse(
                    LocalDateTime.now(),
                    409,
                    e.getMessage()
                );
                return ResponseEntity.status(409).body(errorResponse);  // 409 Conflict avec détails
            }
            throw e;
        }
    }

    /**
     * Supprimer une convention
     * DELETE /api/v1/mutuelle/conventions/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteConvention(@PathVariable UUID id) {
        UUID mutuelleId = getCurrentMutuelleId();
        conventionService.deleteConvention(mutuelleId, id);
        return ResponseEntity.noContent().build();
    }
}
