package com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.Controller;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.DTO.ConventionInterMutuelleCreateRequest;
import com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.DTO.ConventionInterMutuelleCreateResponse;
import com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.DTO.ConventionInterMutuelleDTO;
import com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.DTO.ConventionInterMutuelleUpdateRequest;
import com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.DTO.CentresParMutuelleParteInfo;
import com.example.gestionmutuelles.Mutuelle.ConventionInterMutuelle.Service.ConventionInterMutuelleService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller pour gérer les conventions inter-mutuelles
 * Base path: /api/v1/mutuelle/conventions-intermutuelle
 */
@RestController
@RequestMapping("/api/v1/mutuelle/conventions-intermutuelle")
@PreAuthorize("hasRole('GESTIONNAIRE_MUTUELLE')")
public class ConventionInterMutuelleController {

    private final ConventionInterMutuelleService conventionInterMutuelleService;

    public ConventionInterMutuelleController(ConventionInterMutuelleService conventionInterMutuelleService) {
        this.conventionInterMutuelleService = conventionInterMutuelleService;
    }

    /**
     * Créer des conventions avec plusieurs mutuelles en batch
     * POST /api/v1/mutuelle/conventions
     */
    @PostMapping
    public ResponseEntity<ConventionInterMutuelleCreateResponse> creerConventions(
            @RequestBody ConventionInterMutuelleCreateRequest request) {
        UUID mutuelleActuelle = getCurrentMutuelleId();
        ConventionInterMutuelleCreateResponse response = conventionInterMutuelleService
                .creerConventionsMultiples(mutuelleActuelle, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Obtenir les détails d'une convention
     * GET /api/v1/mutuelle/conventions/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ConventionInterMutuelleDTO> obtenirConvention(@PathVariable UUID id) {
        UUID mutuelleActuelle = getCurrentMutuelleId();
        ConventionInterMutuelleDTO convention = conventionInterMutuelleService.obtenirConvention(id, mutuelleActuelle);
        return ResponseEntity.ok(convention);
    }

    /**
     * Lister les conventions d'une mutuelle avec pagination
     * GET /api/v1/mutuelle/conventions
     */
    @GetMapping
    public ResponseEntity<Page<ConventionInterMutuelleDTO>> listerConventions(Pageable pageable) {
        UUID mutuelleActuelle = getCurrentMutuelleId();
        Page<ConventionInterMutuelleDTO> page = conventionInterMutuelleService.listerConventions(mutuelleActuelle,
                pageable);
        return ResponseEntity.ok(page);
    }

    /**
     * Modifier une convention inter-mutuelle
     * Seul le créateur peut le faire
     * PUT /api/v1/mutuelle/conventions/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ConventionInterMutuelleDTO> modifierConvention(
            @PathVariable UUID id,
            @RequestBody ConventionInterMutuelleUpdateRequest request) {
        UUID mutuelleActuelle = getCurrentMutuelleId();
        ConventionInterMutuelleDTO convention = conventionInterMutuelleService.modifierConvention(id, mutuelleActuelle,
                request);
        return ResponseEntity.ok(convention);
    }

    /**
     * Toggle le statut d'une convention (ACTIVE <-> INACTIVE)
     * Les deux parties peuvent le faire
     * PUT /api/v1/mutuelle/conventions/{id}/toggle
     */
    @PutMapping("/{id}/toggle")
    public ResponseEntity<ConventionInterMutuelleDTO> toggleStatutConvention(@PathVariable UUID id) {
        UUID mutuelleActuelle = getCurrentMutuelleId();
        ConventionInterMutuelleDTO convention = conventionInterMutuelleService.toggleStatutConvention(id,
                mutuelleActuelle);
        return ResponseEntity.ok(convention);
    }

    /**
     * Récupérer les centres de santé des mutuelles partenaires
     * Retourne la liste des centres des mutuelles avec lesquelles on a une
     * convention intermutuelle active, groupée par mutuelle partenaire
     * GET /api/v1/mutuelle/conventions-intermutuelle/partenaires
     */
    @GetMapping("/partenaires")
    public ResponseEntity<List<CentresParMutuelleParteInfo>> obtenirCentresPartenaires() {
        UUID mutuelleActuelle = getCurrentMutuelleId();
        List<CentresParMutuelleParteInfo> centres = conventionInterMutuelleService
                .obtenirCentresDesMutuelsPartners(mutuelleActuelle);
        return ResponseEntity.ok(centres);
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
}
