package com.example.gestionmutuelles.centre_sante.Convention.controller;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.centre_sante.Convention.dto.ConventionCentreSanteResponse;
import com.example.gestionmutuelles.centre_sante.Convention.service.CentreSanteConventionService;
import com.example.gestionmutuelles.exception.GlobalExceptionHandler;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Controller pour la gestion des conventions côté centre de santé
 */
@RestController
@RequestMapping("/api/v1/centre-sante/conventions")
@PreAuthorize("hasRole('AGENT_CENTRE')")
public class CentreSanteConventionController {

    private final CentreSanteConventionService conventionService;

    public CentreSanteConventionController(CentreSanteConventionService conventionService) {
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
     * Récupère l'ID du centre de santé de l'utilisateur connecté
     */
    private UUID getCurrentCentreSanteId() {
        User user = getCurrentUser();
        if (user.getCentreSanteId() == null) {
            throw new RuntimeException("Aucun centre de santé associé à ce compte");
        }
        return user.getCentreSanteId();
    }

    /**
     * GET /api/v1/centre-sante/conventions
     * Récupère la liste des conventions du centre de santé connecté
     * 
     * Par défaut : conventions actives uniquement
     * 
     * Filtres disponibles :
     * - statut : ACTIVE (défaut), EXPIREE, A_VENIR, ou ALL (toutes)
     * - reference : Recherche partielle sur la référence
     * - mutuelleId : Filtrer par mutuelle
     * - dateDebutMin/Max : Filtrer par date de début
     * 
     * @param reference    Référence de la convention (recherche partielle)
     * @param mutuelleId   ID de la mutuelle
     * @param dateDebutMin Date de début minimum
     * @param dateDebutMax Date de début maximum
     * @param estActif     Statut actif (true/false) - défaut: true
     * @param page         Numéro de la page (défaut: 0)
     * @param size         Taille de la page (défaut: 10)
     * @return Page de conventions avec métadonnées de pagination
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getMesConventions(
            @RequestParam(required = false) String reference,
            @RequestParam(required = false) UUID mutuelleId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebutMin,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebutMax,
            @RequestParam(required = false) Boolean estActif,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        try {
            UUID centreSanteId = getCurrentCentreSanteId();

            Page<ConventionCentreSanteResponse> conventions = conventionService.getConventionsCentreSante(
                    centreSanteId,
                    reference,
                    mutuelleId,
                    dateDebutMin,
                    dateDebutMax,
                    estActif,
                    page,
                    size);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", conventions.getContent());
            response.put("currentPage", conventions.getNumber());
            response.put("totalItems", conventions.getTotalElements());
            response.put("totalPages", conventions.getTotalPages());
            response.put("pageSize", conventions.getSize());
            response.put("hasNext", conventions.hasNext());
            response.put("hasPrevious", conventions.hasPrevious());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération des conventions: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    /**
     * GET /api/v1/centre-sante/conventions/{conventionId}/document
     * Télécharge le document PDF d'une convention
     * 
     * @param conventionId ID de la convention
     * @return Le fichier PDF de la convention
     */
    @GetMapping("/{conventionId}/document")
    public ResponseEntity<?> telechargerDocumentConvention(@PathVariable UUID conventionId) {
        try {
            UUID centreSanteId = getCurrentCentreSanteId();

            Map<String, Object> result = conventionService.telechargerDocumentConvention(centreSanteId, conventionId);

            Resource resource = (Resource) result.get("resource");
            String filename = (String) result.get("filename");
            String contentType = (String) result.get("contentType");

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .body(resource);

        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors du téléchargement du document: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    /**
     * PUT /api/v1/centre-sante/conventions/{conventionId}/toggle-actif
     * Active/Désactive une convention
     * 
     * @param conventionId ID de la convention
     * @return La convention mise à jour
     */
    @PutMapping("/{conventionId}/toggle-actif")
    public ResponseEntity<?> toggleActifConvention(@PathVariable UUID conventionId) {
        try {
            UUID centreSanteId = getCurrentCentreSanteId();
            ConventionCentreSanteResponse response = conventionService.toggleActifConvention(centreSanteId, conventionId);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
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
}
