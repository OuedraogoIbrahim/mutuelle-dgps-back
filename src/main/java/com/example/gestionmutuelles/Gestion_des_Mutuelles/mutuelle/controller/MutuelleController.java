package com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.controller;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.dto.MutuelleCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.dto.MutuelleResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.dto.MutuelleUpdateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.dto.MutuellesListResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.mutuelle.service.MutuelleService;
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
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/mutuelles")
public class MutuelleController {

    private final MutuelleService mutuelleService;

    public MutuelleController(MutuelleService mutuelleService) {
        this.mutuelleService = mutuelleService;
    }

    @PostMapping
    public ResponseEntity<?> creerMutuelle(@Valid @RequestBody MutuelleCreateRequest request,
            HttpServletRequest httpRequest) {
        try {
            User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String roleName = currentUser.getRole().getNom();

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message", "Vous n'avez pas les permissions nécessaires pour créer une mutuelle.",
                        "error", "FORBIDDEN",
                        "currentRole", roleName));
            }

            MutuelleResponse response = mutuelleService.creerMutuelle(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "VALIDATION_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la création de la mutuelle: " + e.getMessage(),
                    "error", "INTERNAL_SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> modifierMutuelle(@PathVariable String id,
            @Valid @RequestBody MutuelleUpdateRequest request,
            HttpServletRequest httpRequest) {
        try {
            User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String roleName = currentUser.getRole().getNom();

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message", "Vous n'avez pas les permissions nécessaires pour modifier une mutuelle.",
                        "error", "FORBIDDEN",
                        "currentRole", roleName));
            }

            MutuelleResponse response = mutuelleService.modifierMutuelle(id, request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "VALIDATION_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la modification de la mutuelle: " + e.getMessage(),
                    "error", "INTERNAL_SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    @PutMapping("/{id}/toggle-statut")
    public ResponseEntity<?> toggleStatutMutuelle(@PathVariable String id,
            HttpServletRequest httpRequest) {
        try {
            User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String roleName = currentUser.getRole().getNom();

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message", "Vous n'avez pas les permissions nécessaires pour changer le statut d'une mutuelle.",
                        "error", "FORBIDDEN",
                        "currentRole", roleName));
            }

            MutuelleResponse response = mutuelleService.toggleStatutMutuelle(id);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Statut de la mutuelle modifié avec succès",
                    "data", response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "VALIDATION_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors du changement de statut de la mutuelle: " + e.getMessage(),
                    "error", "INTERNAL_SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getMutuelle(@PathVariable String id) {
        try {
            MutuelleResponse response = mutuelleService.getMutuelle(id);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Erreur lors de la récupération de la mutuelle",
                            "error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> listerMutuelles(
            @RequestParam(required = false) UUID regionId,
            @RequestParam(required = false) UUID unionId,
            @RequestParam(required = false) String estAgreee,
            @RequestParam(required = false) UUID structureId,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String nom,
            @RequestParam(required = false) String type,
            Pageable pageable) {
        try {
            MutuellesListResponse response = mutuelleService.listerMutuelles(regionId, unionId, estAgreee,
                    structureId, code, nom, type, pageable);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Erreur lors de la récupération des mutuelles",
                            "error", e.getMessage()));
        }
    }

    @GetMapping("/all")
    public ResponseEntity<?> listerToutesMutuelles() {
        try {
            List<MutuelleResponse> mutuelles = mutuelleService.listerToutesMutuelles();
            return ResponseEntity.ok(mutuelles);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Erreur lors de la récupération des mutuelles",
                            "error", e.getMessage()));
        }
    }
}
