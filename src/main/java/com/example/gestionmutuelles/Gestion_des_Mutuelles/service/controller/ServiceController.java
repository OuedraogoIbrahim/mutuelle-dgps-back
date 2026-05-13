package com.example.gestionmutuelles.Gestion_des_Mutuelles.service.controller;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.service.dto.ServiceCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.service.dto.ServiceUpdateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.service.dto.ServiceResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.service.service.ServiceService;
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
 * Contrôleur pour la gestion des services standards (Admin uniquement)
 * Les administrateurs peuvent :
 * - Créer des services standards (estStandard=true)
 * - Voir TOUS les services (standards + services mutuelles)
 * - Modifier/Supprimer uniquement les services standards
 */
@RestController
@RequestMapping("/api/v1/admin/services")
public class ServiceController {

    private final ServiceService serviceService;

    public ServiceController(ServiceService serviceService) {
        this.serviceService = serviceService;
    }

    /**
     * POST /api/v1/admin/services
     * Créer un service standard
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_DGPS')")
    public ResponseEntity<Map<String, Object>> creerService(@Valid @RequestBody ServiceCreateRequest request) {
        try {
            // Pour l'admin, mutuelleId = null, isAdmin = true
            ServiceResponse response = serviceService.creerService(request, null, true);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "Service standard créé avec succès");
            result.put("data", response);

            return ResponseEntity.status(HttpStatus.CREATED).body(result);
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            error.put("error", "VALIDATION_ERROR");
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur serveur lors de la création du service: " + e.getMessage());
            error.put("error", "INTERNAL_SERVER_ERROR");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * PUT /api/v1/admin/services/{id}
     * Modifier un service standard
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_DGPS')")
    public ResponseEntity<Map<String, Object>> modifierService(
            @PathVariable UUID id,
            @Valid @RequestBody ServiceUpdateRequest request) {
        try {
            ServiceResponse response = serviceService.modifierService(id, request, null, true);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "Service standard modifié avec succès");
            result.put("data", response);

            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            error.put("error", "VALIDATION_ERROR");
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur serveur lors de la modification du service: " + e.getMessage());
            error.put("error", "INTERNAL_SERVER_ERROR");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * PUT /api/v1/admin/services/{id}/toggle-statut
     * Activer/Désactiver un service standard
     */
    @PutMapping("/{id}/toggle-statut")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_DGPS')")
    public ResponseEntity<Map<String, Object>> toggleStatutService(@PathVariable UUID id) {
        try {
            ServiceResponse response = serviceService.toggleStatutService(id, null, true);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "Statut du service modifié avec succès");
            result.put("data", response);

            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            error.put("error", "VALIDATION_ERROR");
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur serveur lors du changement de statut: " + e.getMessage());
            error.put("error", "INTERNAL_SERVER_ERROR");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * GET /api/v1/admin/services/{id}
     * Obtenir un service par ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_DGPS')")
    public ResponseEntity<Map<String, Object>> getService(@PathVariable UUID id) {
        try {
            ServiceResponse response = serviceService.getService(id);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", response);

            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération du service");
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * GET /api/v1/admin/services
     * Lister TOUS les services (standards + mutuelles)
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_DGPS')")
    public ResponseEntity<Map<String, Object>> listerServices(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "libelle") String sortBy,
            @RequestParam(defaultValue = "ASC") String direction) {
        try {
            Sort.Direction sortDirection = direction.equalsIgnoreCase("DESC")
                    ? Sort.Direction.DESC
                    : Sort.Direction.ASC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));

            // Admin voit tous les services
            Page<ServiceResponse> services = serviceService.listerServices(pageable, null, true);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", services.getContent());
            result.put("currentPage", services.getNumber());
            result.put("totalItems", services.getTotalElements());
            result.put("totalPages", services.getTotalPages());

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération des services");
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * DELETE /api/v1/admin/services/{id}
     * Supprimer (soft delete) un service standard
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_DGPS')")
    public ResponseEntity<Map<String, Object>> supprimerService(@PathVariable UUID id) {
        try {
            serviceService.supprimerService(id, null, true);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "Service standard supprimé avec succès");

            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            error.put("error", "VALIDATION_ERROR");
            return ResponseEntity.badRequest().body(error);
        } catch (IllegalStateException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            error.put("error", "CONFLICT");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur serveur lors de la suppression du service: " + e.getMessage());
            error.put("error", "INTERNAL_SERVER_ERROR");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
