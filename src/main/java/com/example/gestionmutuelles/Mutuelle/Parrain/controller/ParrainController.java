package com.example.gestionmutuelles.Mutuelle.Parrain.controller;

import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Service.AuthenticationHelper;
import com.example.gestionmutuelles.Mutuelle.Parrain.dto.AjouterFilleulDTO;
import com.example.gestionmutuelles.Mutuelle.Parrain.dto.ParrainCreateDTO;
import com.example.gestionmutuelles.Mutuelle.Parrain.dto.ParrainDTO;
import com.example.gestionmutuelles.Mutuelle.Parrain.dto.ParrainUpdateDTO;
import com.example.gestionmutuelles.Mutuelle.Parrain.dto.RetirerFilleulsDTO;
import com.example.gestionmutuelles.Mutuelle.Parrain.service.ParrainService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
 * Controller pour gérer les parrains des mutuelles
 */
@RestController
@RequestMapping("/api/v1/mutuelles/parrains")
public class ParrainController {

    private static final Logger logger = LoggerFactory.getLogger(ParrainController.class);

    private final ParrainService parrainService;
    private final AuthenticationHelper authenticationHelper;

    public ParrainController(ParrainService parrainService, AuthenticationHelper authenticationHelper) {
        this.parrainService = parrainService;
        this.authenticationHelper = authenticationHelper;
    }

    /**
     * Récupère tous les parrains de la mutuelle
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE', 'AGENT_MUTUELLE', 'GESTIONNAIRE_MUTUELLE')")
    public ResponseEntity<Page<ParrainDTO>> getParrains(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        UUID mutuelleId = authenticationHelper.requireMutuelleId();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<ParrainDTO> parrains = parrainService.getParrains(mutuelleId, pageable);
        return ResponseEntity.ok(parrains);
    }

    /**
     * Récupère un parrain par ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE', 'AGENT_MUTUELLE', 'GESTIONNAIRE_MUTUELLE')")
    public ResponseEntity<ParrainDTO> getParrain(@PathVariable UUID id) {
        UUID mutuelleId = authenticationHelper.requireMutuelleId();
        ParrainDTO parrain = parrainService.getParrain(mutuelleId, id);
        return ResponseEntity.ok(parrain);
    }

    /**
     * Crée un nouveau parrain
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE', 'GESTIONNAIRE_MUTUELLE')")
    public ResponseEntity<ParrainDTO> createParrain(@Valid @RequestBody ParrainCreateDTO createDTO) {
        UUID mutuelleId = authenticationHelper.requireMutuelleId();
        ParrainDTO created = parrainService.createParrain(mutuelleId, createDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Met à jour un parrain
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE', 'GESTIONNAIRE_MUTUELLE')")
    public ResponseEntity<ParrainDTO> updateParrain(
            @PathVariable UUID id,
            @Valid @RequestBody ParrainUpdateDTO updateDTO) {

        UUID mutuelleId = authenticationHelper.requireMutuelleId();
        ParrainDTO updated = parrainService.updateParrain(mutuelleId, id, updateDTO);
        return ResponseEntity.ok(updated);
    }

    /**
     * Supprime un parrain (soft delete)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE', 'GESTIONNAIRE_MUTUELLE')")
    public ResponseEntity<Void> deleteParrain(@PathVariable UUID id) {
        UUID mutuelleId = authenticationHelper.requireMutuelleId();
        parrainService.deleteParrain(mutuelleId, id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Ajoute un filleul (adhérent ou personne à charge) à un parrain
     */
    @PostMapping("/{id}/filleuls")
    @PreAuthorize("hasAnyRole('RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE', 'GESTIONNAIRE_MUTUELLE')")
    public ResponseEntity<Void> ajouterFilleul(
            @PathVariable UUID id,
            @Valid @RequestBody AjouterFilleulDTO dto) {

        logger.info(">>> [ParrainController] POST /filleuls - ParrainId: {}, Type: {}, FilleulId: {}",
                id, dto.getType(), dto.getFilleulId());

        UUID mutuelleId = authenticationHelper.requireMutuelleId();
        logger.info(">>> [ParrainController] MutuelleId extraite du token: {}", mutuelleId);

        parrainService.ajouterFilleul(mutuelleId, id, dto);

        logger.info(">>> [ParrainController] Filleul ajouté avec succès");
        return ResponseEntity.ok().build();
    }

    /**
     * Retire un ou plusieurs filleuls d'un parrain
     */
    @PostMapping("/{id}/filleuls/retirer")
    @PreAuthorize("hasAnyRole('RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE', 'GESTIONNAIRE_MUTUELLE')")
    public ResponseEntity<Void> retirerFilleuls(
            @PathVariable UUID id,
            @Valid @RequestBody RetirerFilleulsDTO dto) {

        logger.info(">>> [ParrainController] POST /filleuls/retirer - ParrainId: {}, Nombre de filleuls: {}",
                id, dto.getFilleuls().size());

        UUID mutuelleId = authenticationHelper.requireMutuelleId();
        logger.info(">>> [ParrainController] MutuelleId extraite du token: {}", mutuelleId);

        parrainService.retirerFilleuls(mutuelleId, id, dto);

        logger.info(">>> [ParrainController] {} filleul(s) retiré(s) avec succès", dto.getFilleuls().size());
        return ResponseEntity.ok().build();
    }
}
