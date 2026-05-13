package com.example.gestionmutuelles.Mutuelle.TypeService.controller;

import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Service.AuthenticationHelper;
import com.example.gestionmutuelles.Mutuelle.TypeService.dto.TypeServiceCreateDTO;
import com.example.gestionmutuelles.Mutuelle.TypeService.dto.TypeServiceDTO;
import com.example.gestionmutuelles.Mutuelle.TypeService.dto.TypeServiceUpdateDTO;
import com.example.gestionmutuelles.Mutuelle.TypeService.service.TypeServiceMutuelleService;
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
 * Contrôleur pour la gestion des types de service depuis le contexte mutuelle
 * Les mutuelles peuvent créer, modifier et supprimer leurs propres types de
 * service
 */
@RestController
@RequestMapping("/api/v1/mutuelles/types-services")
public class TypeServiceMutuelleController {

    private final TypeServiceMutuelleService typeServiceMutuelleService;
    private final AuthenticationHelper authenticationHelper;

    public TypeServiceMutuelleController(TypeServiceMutuelleService typeServiceMutuelleService,
            AuthenticationHelper authenticationHelper) {
        this.typeServiceMutuelleService = typeServiceMutuelleService;
        this.authenticationHelper = authenticationHelper;
    }

    /**
     * POST /api/v1/mutuelles/types-services
     * Créer un type de service pour la mutuelle
     * Le code est généré automatiquement au format TS-XXX
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE', 'AGENT_MUTUELLE')")
    public ResponseEntity<TypeServiceDTO> creerTypeService(@Valid @RequestBody TypeServiceCreateDTO request) {
        UUID mutuelleId = authenticationHelper.getCurrentUserMutuelleId();
        TypeServiceDTO typeService = typeServiceMutuelleService.creerTypeService(request, mutuelleId);
        return new ResponseEntity<>(typeService, HttpStatus.CREATED);
    }

    /**
     * GET /api/v1/mutuelles/types-services
     * Lister tous les types de service de la mutuelle
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE', 'AGENT_MUTUELLE')")
    public ResponseEntity<Page<TypeServiceDTO>> listerTypesServices(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort) {

        String[] sortParams = sort.split(",");
        String sortField = sortParams[0];
        Sort.Direction direction = sortParams.length > 1 && sortParams[1].equalsIgnoreCase("asc")
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));
        UUID mutuelleId = authenticationHelper.getCurrentUserMutuelleId();

        Page<TypeServiceDTO> typesServices = typeServiceMutuelleService.listerTypesServices(mutuelleId, pageable);
        return ResponseEntity.ok(typesServices);
    }

    /**
     * GET /api/v1/mutuelles/types-services/{id}
     * Consulter un type de service
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE', 'AGENT_MUTUELLE')")
    public ResponseEntity<TypeServiceDTO> getTypeService(@PathVariable UUID id) {
        UUID mutuelleId = authenticationHelper.getCurrentUserMutuelleId();
        TypeServiceDTO typeService = typeServiceMutuelleService.getTypeService(id, mutuelleId);
        return ResponseEntity.ok(typeService);
    }

    /**
     * PUT /api/v1/mutuelles/types-services/{id}
     * Modifier un type de service
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE', 'AGENT_MUTUELLE')")
    public ResponseEntity<TypeServiceDTO> modifierTypeService(
            @PathVariable UUID id,
            @Valid @RequestBody TypeServiceUpdateDTO request) {

        UUID mutuelleId = authenticationHelper.getCurrentUserMutuelleId();
        TypeServiceDTO typeService = typeServiceMutuelleService.modifierTypeService(id, request, mutuelleId);
        return ResponseEntity.ok(typeService);
    }

    /**
     * DELETE /api/v1/mutuelles/types-services/{id}
     * Supprimer un type de service
     * - Bloque la suppression si des services actifs y sont liés
     * - Hard delete si aucun service n'y est lié
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE')")
    public ResponseEntity<Void> supprimerTypeService(@PathVariable UUID id) {
        UUID mutuelleId = authenticationHelper.getCurrentUserMutuelleId();
        typeServiceMutuelleService.supprimerTypeService(id, mutuelleId);
        return ResponseEntity.noContent().build();
    }
}
