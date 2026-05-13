package com.example.gestionmutuelles.Mutuelle.Pack.controller;

import com.example.gestionmutuelles.Mutuelle.Pack.dto.PackCreateDTO;
import com.example.gestionmutuelles.Mutuelle.Pack.dto.PackDTO;
import com.example.gestionmutuelles.Mutuelle.Pack.dto.PackUpdateDTO;
import com.example.gestionmutuelles.Mutuelle.Pack.service.PackMutuelleService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Contrôleur pour la gestion des packs de services depuis le contexte mutuelle
 */
@RestController
@RequestMapping("/api/v1/mutuelles/packs")
public class PackMutuelleController {

    private final PackMutuelleService packMutuelleService;

    public PackMutuelleController(PackMutuelleService packMutuelleService) {
        this.packMutuelleService = packMutuelleService;
    }

    /**
     * POST /api/v1/mutuelles/packs
     * Créer un pack avec ses services
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE')")
    public ResponseEntity<PackDTO> creerPack(@Valid @RequestBody PackCreateDTO request) {
        PackDTO pack = packMutuelleService.creerPack(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(pack);
    }

    /**
     * GET /api/v1/mutuelles/packs
     * Lister les packs de la mutuelle avec pagination et filtre par statut
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE', 'AGENT_MUTUELLE')")
    public ResponseEntity<Page<PackDTO>> listerPacks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction,
            @RequestParam(value = "statut", required = false) String statut) {

        Sort.Direction sortDirection = direction.equalsIgnoreCase("DESC")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));

        Page<PackDTO> packs = packMutuelleService.listerPacks(pageable, statut);
        return ResponseEntity.ok(packs);
    }

    /**
     * GET /api/v1/mutuelles/packs/{id}
     * Obtenir un pack par ID avec ses services
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE', 'AGENT_MUTUELLE')")
    public ResponseEntity<PackDTO> getPack(@PathVariable UUID id) {
        PackDTO pack = packMutuelleService.getPack(id);
        return ResponseEntity.ok(pack);
    }

    /**
     * PUT /api/v1/mutuelles/packs/{id}
     * Modifier un pack et ses services
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE')")
    public ResponseEntity<PackDTO> modifierPack(
            @PathVariable UUID id,
            @Valid @RequestBody PackUpdateDTO request) {
        PackDTO pack = packMutuelleService.modifierPack(id, request);
        return ResponseEntity.ok(pack);
    }

    /**
     * PUT /api/v1/mutuelles/packs/{id}/toggle-statut
     * Activer/Désactiver un pack
     */
    @PutMapping("/{id}/toggle-statut")
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE')")
    public ResponseEntity<PackDTO> toggleStatutPack(@PathVariable UUID id) {
        PackDTO pack = packMutuelleService.toggleStatutPack(id);
        return ResponseEntity.ok(pack);
    }

    /**
     * DELETE /api/v1/mutuelles/packs/{id}
     * Supprimer un pack (soft delete si a des services, hard delete sinon)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE')")
    public ResponseEntity<Void> supprimerPack(@PathVariable UUID id) {
        packMutuelleService.supprimerPack(id);
        return ResponseEntity.noContent().build();
    }
}
