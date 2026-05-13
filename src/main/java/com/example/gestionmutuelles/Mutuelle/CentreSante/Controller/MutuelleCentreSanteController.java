package com.example.gestionmutuelles.Mutuelle.CentreSante.Controller;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Mutuelle.CentreSante.Service.MutuelleCentreSanteService;
import com.example.gestionmutuelles.Mutuelle.CentreSante.dto.AssocierCentresSanteRequest;
import com.example.gestionmutuelles.Mutuelle.CentreSante.dto.AssocierCentresSanteResponse;
import com.example.gestionmutuelles.Mutuelle.CentreSante.dto.MutuelleCentreSanteRequest;
import com.example.gestionmutuelles.Mutuelle.CentreSante.dto.MutuelleCentreSanteResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Controller pour la gestion des centres de santé par les mutuelles
 */
@RestController
@RequestMapping("/api/v1/mutuelle/centres-sante")
@PreAuthorize("hasRole('GESTIONNAIRE_MUTUELLE')")
public class MutuelleCentreSanteController {

    private final MutuelleCentreSanteService mutuelleCentreSanteService;

    public MutuelleCentreSanteController(MutuelleCentreSanteService mutuelleCentreSanteService) {
        this.mutuelleCentreSanteService = mutuelleCentreSanteService;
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
     * Créer un centre de santé pour la mutuelle connectée
     * POST /api/v1/mutuelle/centres-sante
     * Statut automatiquement défini à INACTIF
     */
    @PostMapping
    public ResponseEntity<MutuelleCentreSanteResponse> createCentreSante(
            @Valid @RequestBody MutuelleCentreSanteRequest request) {
        UUID mutuelleId = getCurrentMutuelleId();
        MutuelleCentreSanteResponse response = mutuelleCentreSanteService.createCentreSanteForMutuelle(mutuelleId,
                request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Récupérer tous les centres de santé de la mutuelle connectée
     * GET /api/v1/mutuelle/centres-sante
     */
    @GetMapping
    public ResponseEntity<Page<MutuelleCentreSanteResponse>> getMyCentresSante(
            @PageableDefault(size = 20, sort = "nom", direction = Sort.Direction.ASC) Pageable pageable) {
        UUID mutuelleId = getCurrentMutuelleId();
        Page<MutuelleCentreSanteResponse> page = mutuelleCentreSanteService.getCentresSanteByMutuelle(mutuelleId,
                pageable);
        return ResponseEntity.ok(page);
    }

    /**
     * Récupérer un centre de santé par ID
     * GET /api/v1/mutuelle/centres-sante/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<MutuelleCentreSanteResponse> getCentreSanteById(@PathVariable UUID id) {
        UUID mutuelleId = getCurrentMutuelleId();
        MutuelleCentreSanteResponse response = mutuelleCentreSanteService.getCentreSanteById(mutuelleId, id);
        return ResponseEntity.ok(response);
    }

    /**
     * Mettre à jour un centre de santé
     * PUT /api/v1/mutuelle/centres-sante/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<MutuelleCentreSanteResponse> updateCentreSante(
            @PathVariable UUID id,
            @Valid @RequestBody MutuelleCentreSanteRequest request) {
        UUID mutuelleId = getCurrentMutuelleId();
        MutuelleCentreSanteResponse response = mutuelleCentreSanteService.updateCentreSante(mutuelleId, id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Supprimer l'association entre la mutuelle et le centre de santé
     * DELETE /api/v1/mutuelle/centres-sante/{id}
     * Supprime uniquement la ligne dans la table pivot
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCentreSanteAssociation(@PathVariable UUID id) {
        UUID mutuelleId = getCurrentMutuelleId();
        mutuelleCentreSanteService.deleteCentreSanteAssociation(mutuelleId, id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Récupérer les centres de santé disponibles (non encore associés à la
     * mutuelle)
     * GET /api/v1/mutuelle/centres-sante/disponibles
     * 
     * @param nom      Filtre par nom (recherche partielle insensible à la casse)
     * @param code     Filtre par code (recherche partielle insensible à la casse)
     * @param pageable Configuration de pagination et tri
     * @return Page de centres de santé non associés
     */
    @GetMapping("/disponibles")
    public ResponseEntity<Page<MutuelleCentreSanteResponse>> getCentresSanteDisponibles(
            @RequestParam(required = false) String nom,
            @RequestParam(required = false) String code,
            @PageableDefault(size = 20, sort = "nom", direction = Sort.Direction.ASC) Pageable pageable) {
        UUID mutuelleId = getCurrentMutuelleId();
        Page<MutuelleCentreSanteResponse> page = mutuelleCentreSanteService.getCentresSanteDisponibles(
                mutuelleId, nom, code, pageable);
        return ResponseEntity.ok(page);
    }

    /**
     * Associer plusieurs centres de santé à la mutuelle en une seule fois
     * POST /api/v1/mutuelle/centres-sante/associer-multiple
     * 
     * @param request Liste des IDs de centres de santé à associer
     * @return Résumé des associations créées
     */
    @PostMapping("/associer-multiple")
    public ResponseEntity<AssocierCentresSanteResponse> associerPlusieursCentres(
            @Valid @RequestBody AssocierCentresSanteRequest request) {
        UUID mutuelleId = getCurrentMutuelleId();
        AssocierCentresSanteResponse response = mutuelleCentreSanteService
                .associerPlusieursCentresSante(mutuelleId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
