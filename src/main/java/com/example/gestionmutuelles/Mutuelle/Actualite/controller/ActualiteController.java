package com.example.gestionmutuelles.Mutuelle.Actualite.controller;

import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Service.AuthenticationHelper;
import com.example.gestionmutuelles.Enum.StatutActualite;
import com.example.gestionmutuelles.Mutuelle.Actualite.dto.ActualiteCreateDTO;
import com.example.gestionmutuelles.Mutuelle.Actualite.dto.ActualiteDTO;
import com.example.gestionmutuelles.Mutuelle.Actualite.dto.ActualiteUpdateDTO;
import com.example.gestionmutuelles.Mutuelle.Actualite.service.ActualiteService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/**
 * Controller pour gérer les actualités des mutuelles
 */
@RestController
@RequestMapping("/api/v1/mutuelles/actualites")
public class ActualiteController {

    private final ActualiteService actualiteService;
    private final AuthenticationHelper authenticationHelper;

    public ActualiteController(
            ActualiteService actualiteService,
            AuthenticationHelper authenticationHelper) {
        this.actualiteService = actualiteService;
        this.authenticationHelper = authenticationHelper;
    }

    /**
     * Récupère toutes les actualités de la mutuelle
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE', 'AGENT_MUTUELLE')")
    public ResponseEntity<Page<ActualiteDTO>> getActualites(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) StatutActualite statut) {

        UUID mutuelleId = authenticationHelper.requireMutuelleId();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<ActualiteDTO> actualites = statut != null
                ? actualiteService.getActualitesByStatut(mutuelleId, statut, pageable)
                : actualiteService.getActualites(mutuelleId, pageable);

        return ResponseEntity.ok(actualites);
    }

    /**
     * Récupère une actualité par ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE', 'AGENT_MUTUELLE')")
    public ResponseEntity<ActualiteDTO> getActualite(@PathVariable UUID id) {
        UUID mutuelleId = authenticationHelper.requireMutuelleId();
        ActualiteDTO actualite = actualiteService.getActualite(mutuelleId, id);
        return ResponseEntity.ok(actualite);
    }

    /**
     * Crée une nouvelle actualité avec image
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE')")
    public ResponseEntity<ActualiteDTO> createActualite(
            @RequestPart("actualite") String actualiteJson,
            @RequestPart(value = "image", required = false) MultipartFile image) {

        try {
            UUID mutuelleId = authenticationHelper.requireMutuelleId();

            // Convertir le JSON en DTO
            ObjectMapper objectMapper = new ObjectMapper();
            ActualiteCreateDTO createDTO = objectMapper.readValue(actualiteJson, ActualiteCreateDTO.class);

            ActualiteDTO created = actualiteService.createActualite(mutuelleId, createDTO, image);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la création de l'actualité: " + e.getMessage(), e);
        }
    }

    /**
     * Met à jour une actualité (sans changer l'image)
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE')")
    public ResponseEntity<ActualiteDTO> updateActualite(
            @PathVariable UUID id,
            @Valid @RequestBody ActualiteUpdateDTO updateDTO) {

        UUID mutuelleId = authenticationHelper.requireMutuelleId();
        ActualiteDTO updated = actualiteService.updateActualite(mutuelleId, id, updateDTO);
        return ResponseEntity.ok(updated);
    }

    /**
     * Met à jour l'image d'une actualité
     */
    @PutMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE')")
    public ResponseEntity<ActualiteDTO> updateActualiteImage(
            @PathVariable UUID id,
            @RequestPart("image") MultipartFile image) {

        UUID mutuelleId = authenticationHelper.requireMutuelleId();
        ActualiteDTO updated = actualiteService.updateActualiteImage(mutuelleId, id, image);
        return ResponseEntity.ok(updated);
    }

    /**
     * Supprime une actualité
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE')")
    public ResponseEntity<Void> deleteActualite(@PathVariable UUID id) {
        UUID mutuelleId = authenticationHelper.requireMutuelleId();
        actualiteService.deleteActualite(mutuelleId, id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Soumet une actualité (change le statut de BROUILLON à SOUMIS)
     */
    @PostMapping("/{id}/soumettre")
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE')")
    public ResponseEntity<ActualiteDTO> soumettreActualite(@PathVariable UUID id) {
        UUID mutuelleId = authenticationHelper.requireMutuelleId();
        ActualiteDTO soumise = actualiteService.soumettreActualite(mutuelleId, id);
        return ResponseEntity.ok(soumise);
    }
}
