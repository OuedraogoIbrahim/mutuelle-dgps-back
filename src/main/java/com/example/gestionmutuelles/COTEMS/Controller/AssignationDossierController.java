package com.example.gestionmutuelles.COTEMS.Controller;

import com.example.gestionmutuelles.COTEMS.DTO.*;
import com.example.gestionmutuelles.COTEMS.Service.AssignationDossierService;
import com.example.gestionmutuelles.Config.JwtTokenProvider;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller pour la gestion des assignations de dossiers COTEMS
 * Accessible uniquement au SECRETARIAT_COTEMS
 */
@RestController
@RequestMapping("/api/v1/cotems/demandes-agrement")
@PreAuthorize("hasRole('SECRETARIAT_COTEMS')")
public class AssignationDossierController {

    private final AssignationDossierService assignationService;
    private final JwtTokenProvider jwtTokenProvider;

    public AssignationDossierController(AssignationDossierService assignationService,
            JwtTokenProvider jwtTokenProvider) {
        this.assignationService = assignationService;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    /**
     * Assigner plusieurs utilisateurs COTEMS à un dossier
     * POST /api/v1/cotems/demandes-agrement/{demandeId}/assigner
     */
    @PostMapping("/{demandeId}/assigner")
    public ResponseEntity<List<AssignationDossierResponse>> assignerDossier(
            @PathVariable UUID demandeId,
            @Valid @RequestBody AssignerDossierRequest request,
            @RequestHeader("Authorization") String token) {

        UUID secretariatUserId = jwtTokenProvider.getUserIdFromToken(token.replace("Bearer ", ""));

        List<AssignationDossierResponse> assignations = assignationService.assignerDossier(
                demandeId, request, secretariatUserId);

        return ResponseEntity.ok(assignations);
    }

    /**
     * Modifier les assignations d'un dossier
     * PUT /api/v1/cotems/demandes-agrement/{demandeId}/assigner
     */
    @PutMapping("/{demandeId}/assigner")
    public ResponseEntity<List<AssignationDossierResponse>> modifierAssignations(
            @PathVariable UUID demandeId,
            @Valid @RequestBody AssignerDossierRequest request,
            @RequestHeader("Authorization") String token) {

        UUID secretariatUserId = jwtTokenProvider.getUserIdFromToken(token.replace("Bearer ", ""));

        List<AssignationDossierResponse> assignations = assignationService.modifierAssignations(
                demandeId, request, secretariatUserId);

        return ResponseEntity.ok(assignations);
    }

    /**
     * Lister toutes les assignations d'un dossier
     * GET /api/v1/cotems/demandes-agrement/{demandeId}/assignations
     */
    @GetMapping("/{demandeId}/assignations")
    public ResponseEntity<List<AssignationDossierResponse>> listerAssignations(@PathVariable UUID demandeId) {
        List<AssignationDossierResponse> assignations = assignationService.listerAssignations(demandeId);
        return ResponseEntity.ok(assignations);
    }

    /**
     * Retirer une assignation spécifique
     * DELETE /api/v1/cotems/demandes-agrement/assignations/{assignationId}
     */
    @DeleteMapping("/assignations/{assignationId}")
    public ResponseEntity<Void> retirerAssignation(@PathVariable UUID assignationId) {
        assignationService.retirerAssignation(assignationId);
        return ResponseEntity.noContent().build();
    }
}
