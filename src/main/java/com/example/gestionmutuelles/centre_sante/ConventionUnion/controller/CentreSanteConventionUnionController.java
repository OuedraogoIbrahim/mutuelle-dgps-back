package com.example.gestionmutuelles.centre_sante.ConventionUnion.controller;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.centre_sante.ConventionUnion.dto.ConventionUnionCentreSanteResponse;
import com.example.gestionmutuelles.centre_sante.ConventionUnion.service.CentreSanteConventionUnionService;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Controller pour la gestion des conventions union côté centre de santé
 */
@RestController
@RequestMapping("/api/v1/centre-sante/conventions-union")
@PreAuthorize("hasRole('AGENT_CENTRE')")
public class CentreSanteConventionUnionController {

    private final CentreSanteConventionUnionService conventionUnionService;

    public CentreSanteConventionUnionController(CentreSanteConventionUnionService conventionUnionService) {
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
     * Récupérer les conventions union du centre de santé connecté
     * GET /api/v1/centre-sante/conventions-union
     * 
     * Filtres optionnels :
     * - reference : référence de la convention
     * - unionId : ID de l'union
     * - dateDebutMin : date de début minimum (>=)
     * - dateDebutMax : date de début maximum (<=)
     * - estActif : statut actif (true/false)
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getConventionsUnion(
            @RequestParam(required = false) String reference,
            @RequestParam(required = false) UUID unionId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebutMin,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebutMax,
            @RequestParam(required = false) Boolean estActif,
            @PageableDefault(size = 20, sort = "dateDebut", direction = Sort.Direction.DESC) Pageable pageable) {

        try {
            UUID centreSanteId = getCurrentCentreSanteId();

            Page<ConventionUnionCentreSanteResponse> conventions = conventionUnionService
                    .getConventionsUnionCentreSante(
                            centreSanteId,
                            reference,
                            unionId,
                            dateDebutMin,
                            dateDebutMax,
                            estActif,
                            pageable);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Conventions union récupérées avec succès");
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
     * Télécharger le fichier d'une convention union
     * GET /api/v1/centre-sante/conventions-union/{conventionId}/fichier
     */
    @GetMapping("/{conventionId}/fichier")
    public ResponseEntity<?> downloadFichierConvention(@PathVariable UUID conventionId) {
        try {
            UUID centreSanteId = getCurrentCentreSanteId();
            Resource resource = conventionUnionService.downloadFichierConvention(centreSanteId, conventionId);

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"convention_union_" + conventionId + ".pdf\"")
                    .body(resource);

        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(404).body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors du téléchargement du fichier: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }
}
