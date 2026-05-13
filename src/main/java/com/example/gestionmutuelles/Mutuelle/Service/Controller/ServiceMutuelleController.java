package com.example.gestionmutuelles.Mutuelle.Service.Controller;

import com.example.gestionmutuelles.Enum.StatutMutuelle;
import com.example.gestionmutuelles.Mutuelle.Service.Service.ServiceMutuelleService;
import com.example.gestionmutuelles.Mutuelle.Service.dto.ServiceMutuelleCreateDTO;
import com.example.gestionmutuelles.Mutuelle.Service.dto.ServiceMutuelleDTO;
import com.example.gestionmutuelles.Mutuelle.Service.dto.ServiceMutuelleUpdateDTO;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Contrôleur pour la gestion des services depuis le contexte mutuelle
 * Les mutuelles peuvent :
 * - Créer leurs propres services personnalisés
 * - Voir les services standards + leurs propres services
 * - Modifier/Supprimer uniquement leurs propres services
 */
@RestController
@RequestMapping("/api/v1/mutuelles/services")
public class ServiceMutuelleController {

    private final ServiceMutuelleService serviceMutuelleService;

    public ServiceMutuelleController(ServiceMutuelleService serviceMutuelleService) {
        this.serviceMutuelleService = serviceMutuelleService;
    }

    /**
     * POST /api/v1/mutuelles/services
     * Créer un service personnalisé pour la mutuelle
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE')")
    public ResponseEntity<Map<String, Object>> creerService(@Valid @RequestBody ServiceMutuelleCreateDTO request) {
        try {
            // Log pour déboguer
            System.out.println("🔍 DEBUG - Request reçue:");
            System.out.println("  - libelle: " + request.getLibelle());
            System.out.println("  - description: " + request.getDescription());
            System.out.println("  - typeServiceId: " + request.getTypeServiceId());

            ServiceMutuelleDTO service = serviceMutuelleService.creerService(request);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Service créé avec succès");
            response.put("data", service);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        } catch (IllegalStateException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        }
    }

    /**
     * PUT /api/v1/mutuelles/services/{id}
     * Modifier un service de la mutuelle
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE')")
    public ResponseEntity<Map<String, Object>> modifierService(
            @PathVariable UUID id,
            @Valid @RequestBody ServiceMutuelleUpdateDTO request) {
        try {
            ServiceMutuelleDTO service = serviceMutuelleService.modifierService(id, request);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Service modifié avec succès");
            response.put("data", service);

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * PUT /api/v1/mutuelles/services/{id}/toggle-statut
     * Activer/Désactiver un service de la mutuelle
     */
    @PutMapping("/{id}/toggle-statut")
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE')")
    public ResponseEntity<Map<String, Object>> toggleStatutService(@PathVariable UUID id) {
        try {
            ServiceMutuelleDTO service = serviceMutuelleService.toggleStatutService(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Statut du service modifié avec succès");
            response.put("data", service);

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * GET /api/v1/mutuelles/services/{id}
     * Obtenir un service par ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE', 'AGENT_MUTUELLE')")
    public ResponseEntity<Map<String, Object>> getService(@PathVariable UUID id) {
        try {
            ServiceMutuelleDTO service = serviceMutuelleService.getService(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", service);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    /**
     * GET /api/v1/mutuelles/services
     * Lister les services de la mutuelle (avec filtres optionnels par type et
     * statut)
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE', 'AGENT_MUTUELLE')")
    public ResponseEntity<Map<String, Object>> listerServices(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "libelle") String sortBy,
            @RequestParam(defaultValue = "ASC") String direction,
            @RequestParam(required = false) UUID typeServiceId,
            @RequestParam(required = false) StatutMutuelle statut) {

        Sort.Direction sortDirection = direction.equalsIgnoreCase("DESC")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));

        Page<ServiceMutuelleDTO> services = serviceMutuelleService.listerServices(pageable, typeServiceId, statut);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", services.getContent());
        response.put("currentPage", services.getNumber());
        response.put("totalItems", services.getTotalElements());
        response.put("totalPages", services.getTotalPages());

        return ResponseEntity.ok(response);
    }

    /**
     * DELETE /api/v1/mutuelles/services/{id}
     * Supprimer (soft delete) un service de la mutuelle
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE')")
    public ResponseEntity<Map<String, Object>> supprimerService(@PathVariable UUID id) {
        try {
            serviceMutuelleService.supprimerService(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Service supprimé avec succès");

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
