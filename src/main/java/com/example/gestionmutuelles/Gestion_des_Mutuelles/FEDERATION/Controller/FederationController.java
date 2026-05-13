package com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.Controller;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.DTO.FederationCreateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.DTO.FederationResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.DTO.FederationUpdateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.FEDERATION.Service.FederationService;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/federations")
public class FederationController {

    private final FederationService service;

    public FederationController(FederationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> creer(
            @Valid @RequestBody FederationCreateRequest request,
            HttpServletRequest httpRequest) {
        System.out.println("\n========================================");
        System.out.println("🔥 DÉBUT ENDPOINT CREATE FEDERATION");
        System.out.println("========================================");
        try {
            System.out.println("=== CREATE FEDERATION REQUEST ===");
            System.out.println("Payload: " + request);

            System.out.println(">>> Tentative de récupération de l'authentification...");

            // Vérification des permissions
            User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

            System.out.println(">>> Utilisateur récupéré: " + currentUser);
            System.out.println(">>> Username: " + currentUser.getUsername());
            System.out.println(">>> Role object: " + currentUser.getRole());

            String roleName = currentUser.getRole().getNom();
            System.out.println(">>> Nom du rôle: " + roleName);

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                System.err.println("❌ ERREUR: Permissions insuffisantes pour créer une fédération. Rôle: " + roleName);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message",
                        "Vous n'avez pas les permissions nécessaires pour créer une fédération. Seuls les SUPER_ADMIN et ADMIN_DGPS peuvent effectuer cette action.",
                        "error", "FORBIDDEN",
                        "currentRole", roleName));
            }

            System.out.println("✅ Permissions validées. Appel du service...");
            FederationResponse response = service.creerFederation(request);
            System.out.println("✅ Fédération créée avec succès: " + response.getNom());
            System.out.println("========================================\n");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (ClassCastException e) {
            System.err.println("❌❌❌ ERREUR ClassCastException dans creerFederation");
            System.err.println("Message: " + e.getMessage());
            System.err.println("Principal type: "
                    + SecurityContextHolder.getContext().getAuthentication().getPrincipal().getClass().getName());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur de cast de l'utilisateur: " + e.getMessage(),
                    "error", "CLASS_CAST_ERROR",
                    "exceptionType", "ClassCastException",
                    "principalType",
                    SecurityContextHolder.getContext().getAuthentication().getPrincipal().getClass().getName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        } catch (NullPointerException e) {
            System.err.println("❌❌❌ ERREUR NullPointerException dans creerFederation");
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur null pointer: " + e.getMessage(),
                    "error", "NULL_POINTER_ERROR",
                    "exceptionType", "NullPointerException",
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        } catch (IllegalArgumentException e) {
            System.err.println("❌ ERREUR VALIDATION creerFederation: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "VALIDATION_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        } catch (Exception e) {
            System.err
                    .println("❌❌❌ ERREUR SERVEUR creerFederation: " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la création de la fédération: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "fullMessage", e.toString(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> modifier(
            @PathVariable UUID id,
            @Valid @RequestBody FederationUpdateRequest request,
            HttpServletRequest httpRequest) {
        try {
            System.out.println("=== UPDATE FEDERATION REQUEST ===");
            System.out.println("Federation ID: " + id);
            System.out.println("Payload: " + request);

            // Vérification des permissions
            User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String roleName = currentUser.getRole().getNom();

            System.out.println("Utilisateur authentifié: " + currentUser.getUsername());
            System.out.println("Rôle: " + roleName);

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                System.err.println("ERREUR: Permissions insuffisantes pour modifier une fédération. Rôle: " + roleName);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message",
                        "Vous n'avez pas les permissions nécessaires pour modifier une fédération. Seuls les SUPER_ADMIN et ADMIN_DGPS peuvent effectuer cette action.",
                        "error", "FORBIDDEN",
                        "currentRole", roleName));
            }

            FederationResponse response = service.modifierFederation(id, request);
            System.out.println("Fédération modifiée avec succès: " + response.getNom());
            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            System.err.println("ERREUR NOT_FOUND modifierFederation: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "NOT_FOUND"));
        } catch (IllegalArgumentException e) {
            System.err.println("ERREUR VALIDATION modifierFederation: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "VALIDATION_ERROR"));
        } catch (Exception e) {
            System.err.println("ERREUR SERVEUR modifierFederation: " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la modification de la fédération: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable UUID id) {
        try {
            System.out.println("=== GET FEDERATION REQUEST ===");
            System.out.println("Federation ID: " + id);

            FederationResponse response = service.getFederation(id);
            System.out.println("Fédération récupérée: " + response.getNom());
            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            System.err.println("ERREUR NOT_FOUND getFederation: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "NOT_FOUND"));
        } catch (Exception e) {
            System.err.println("ERREUR SERVEUR getFederation: " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la récupération de la fédération: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    @GetMapping
    public ResponseEntity<?> lister(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String nom,
            Pageable pageable) {
        try {
            System.out.println("=== GET ALL FEDERATIONS REQUEST ===");
            System.out.println("Filtres - code: " + code + ", nom: " + nom);

            Page<FederationResponse> page = service.listerFederations(code, nom, pageable);
            System.out.println("Nombre de fédérations récupérées: " + page.getTotalElements());
            return ResponseEntity.ok(page);
        } catch (Exception e) {
            System.err.println("ERREUR SERVEUR listerFederations: " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la récupération des fédérations: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimer(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        try {
            System.out.println("=== DELETE FEDERATION REQUEST ===");
            System.out.println("Federation ID: " + id);

            // Vérification des permissions
            User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String roleName = currentUser.getRole().getNom();

            System.out.println("User trouvé: " + currentUser.getUsername() + ", Role: " + roleName);

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                System.err
                        .println("ERREUR: Permissions insuffisantes pour supprimer une fédération. Rôle: " + roleName);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message",
                        "Vous n'avez pas les permissions nécessaires pour supprimer une fédération. Seuls les SUPER_ADMIN et ADMIN_DGPS peuvent effectuer cette action.",
                        "error", "FORBIDDEN",
                        "currentRole", roleName));
            }

            service.supprimerFederation(id);
            System.out.println("Fédération supprimée avec succès: " + id);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Fédération supprimée avec succès"));
        } catch (ResourceNotFoundException e) {
            System.err.println("ERREUR NOT_FOUND supprimerFederation: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "NOT_FOUND"));
        } catch (Exception e) {
            System.err
                    .println("ERREUR SERVEUR supprimerFederation: " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la suppression de la fédération: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }
}
