package com.example.gestionmutuelles.Gestion_des_Mutuelles.structure_accompagnement.controller;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.structure_accompagnement.dto.StructureAccompagnementCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.structure_accompagnement.dto.StructureAccompagnementResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.structure_accompagnement.dto.StructureAccompagnementUpdateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.structure_accompagnement.service.StructureAccompagnementService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/structures-accompagnement")
public class StructureAccompagnementController {

    private final StructureAccompagnementService structureService;

    public StructureAccompagnementController(StructureAccompagnementService structureService) {
        this.structureService = structureService;
    }

    @PostMapping
    public ResponseEntity<?> creerStructure(@Valid @RequestBody StructureAccompagnementCreateRequest request,
            HttpServletRequest httpRequest) {
        try {
            User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String roleName = currentUser.getRole().getNom();

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message", "Vous n'avez pas les permissions nécessaires pour créer une structure.",
                        "error", "FORBIDDEN"));
            }

            StructureAccompagnementResponse response = structureService.creerStructure(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "VALIDATION_ERROR"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la création de la structure: " + e.getMessage(),
                    "error", "INTERNAL_SERVER_ERROR"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> modifierStructure(@PathVariable String id,
            @Valid @RequestBody StructureAccompagnementUpdateRequest request,
            HttpServletRequest httpRequest) {
        try {
            User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String roleName = currentUser.getRole().getNom();

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message", "Vous n'avez pas les permissions nécessaires pour modifier une structure.",
                        "error", "FORBIDDEN"));
            }

            StructureAccompagnementResponse response = structureService.modifierStructure(id, request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "VALIDATION_ERROR"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la modification de la structure: " + e.getMessage(),
                    "error", "INTERNAL_SERVER_ERROR"));
        }
    }

    @PutMapping("/{id}/toggle-statut")
    public ResponseEntity<?> toggleStatutStructure(@PathVariable String id,
            HttpServletRequest httpRequest) {
        try {
            User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String roleName = currentUser.getRole().getNom();

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message",
                        "Vous n'avez pas les permissions nécessaires pour changer le statut d'une structure.",
                        "error", "FORBIDDEN"));
            }

            StructureAccompagnementResponse response = structureService.toggleStatutStructure(id);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Statut de la structure modifié avec succès",
                    "data", response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "VALIDATION_ERROR"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors du changement de statut: " + e.getMessage(),
                    "error", "INTERNAL_SERVER_ERROR"));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getStructure(@PathVariable String id) {
        try {
            StructureAccompagnementResponse response = structureService.getStructure(id);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Erreur lors de la récupération de la structure",
                            "error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> listerStructures(Pageable pageable) {
        try {
            Page<StructureAccompagnementResponse> structures = structureService.listerStructures(pageable);
            return ResponseEntity.ok(structures);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Erreur lors de la récupération des structures",
                            "error", e.getMessage()));
        }
    }

    @GetMapping("/all")
    public ResponseEntity<?> listerToutesStructures() {
        try {
            List<StructureAccompagnementResponse> structures = structureService.listerToutesStructures();
            return ResponseEntity.ok(structures);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Erreur lors de la récupération des structures",
                            "error", e.getMessage()));
        }
    }
}
