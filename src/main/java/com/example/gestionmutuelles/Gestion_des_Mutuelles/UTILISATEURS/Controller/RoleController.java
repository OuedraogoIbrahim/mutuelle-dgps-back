package com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Controller;

import com.example.gestionmutuelles.Entity.Role;
import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service.RoleService;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service.AuditService;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/roles")
public class RoleController {

    private final RoleService roleService;
    private final AuditService auditService;

    public RoleController(RoleService roleService, AuditService auditService) {
        this.roleService = roleService;
        this.auditService = auditService;
    }

    @PostMapping
    public ResponseEntity<?> createRole(@RequestBody Role role, HttpServletRequest request) {
        try {
            System.out.println("=== CREATE ROLE REQUEST ===");
            System.out.println("Payload: " + role);

            // Vérification des permissions
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = (User) authentication.getPrincipal();
            String roleName = currentUser.getRole().getNom();

            System.out.println("Utilisateur authentifié: " + currentUser.getUsername());
            System.out.println("Rôle: " + roleName);

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                System.err.println("ERREUR: Permissions insuffisantes pour créer un rôle. Rôle: " + roleName);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message",
                        "Vous n'avez pas les permissions nécessaires pour créer un rôle. Seuls les SUPER_ADMIN et ADMIN_DGPS peuvent effectuer cette action.",
                        "error", "FORBIDDEN",
                        "currentRole", roleName));
            }

            Role saved = roleService.createRole(role, request.getRemoteAddr());
            System.out.println("Rôle créé avec succès: " + saved.getNom());
            return ResponseEntity.ok(saved);
        } catch (IllegalArgumentException e) {
            System.err.println("ERREUR VALIDATION createRole: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "VALIDATION_ERROR"));
        } catch (Exception e) {
            System.err.println("ERREUR SERVEUR createRole: " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la création du rôle: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getRole(@PathVariable UUID id) {
        try {
            System.out.println("=== GET ROLE REQUEST ===");
            System.out.println("Role ID: " + id);

            Role role = roleService.getRoleById(id);
            System.out.println("Rôle récupéré: " + role.getNom());
            return ResponseEntity.ok(role);
        } catch (ResourceNotFoundException e) {
            System.err.println("ERREUR NOT_FOUND getRole: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "NOT_FOUND"));
        } catch (Exception e) {
            System.err.println("ERREUR SERVEUR getRole: " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la récupération du rôle: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllRoles() {
        try {
            System.out.println("=== GET ALL ROLES REQUEST ===");

            List<Role> roles = roleService.getAllRoles();
            System.out.println("Nombre de rôles récupérés: " + roles.size());
            return ResponseEntity.ok(roles);
        } catch (Exception e) {
            System.err.println("ERREUR SERVEUR getAllRoles: " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la récupération des rôles: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateRole(@PathVariable UUID id, @RequestBody Role role, HttpServletRequest request) {
        try {
            System.out.println("=== UPDATE ROLE REQUEST ===");
            System.out.println("Role ID: " + id);
            System.out.println("Payload: " + role);

            // Vérification des permissions
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = (User) authentication.getPrincipal();
            String roleName = currentUser.getRole().getNom();

            System.out.println("Utilisateur authentifié: " + currentUser.getUsername());
            System.out.println("Rôle: " + roleName);

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                System.err.println("ERREUR: Permissions insuffisantes pour modifier un rôle. Rôle: " + roleName);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message",
                        "Vous n'avez pas les permissions nécessaires pour modifier un rôle. Seuls les SUPER_ADMIN et ADMIN_DGPS peuvent effectuer cette action.",
                        "error", "FORBIDDEN",
                        "currentRole", roleName));
            }

            Role updated = roleService.updateRole(id, role, request.getRemoteAddr());
            System.out.println("Rôle modifié avec succès: " + updated.getNom());
            return ResponseEntity.ok(updated);
        } catch (ResourceNotFoundException e) {
            System.err.println("ERREUR NOT_FOUND updateRole: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "NOT_FOUND"));
        } catch (IllegalArgumentException e) {
            System.err.println("ERREUR VALIDATION updateRole: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "VALIDATION_ERROR"));
        } catch (Exception e) {
            System.err.println("ERREUR SERVEUR updateRole: " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la modification du rôle: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    @PutMapping("/{id}/statut")
    public ResponseEntity<?> changeRoleStatut(@PathVariable UUID id, HttpServletRequest request) {
        System.out.println("========================================");
        System.out.println("✅ CONTROLLER ATTEINT - CHANGE ROLE STATUS");
        System.out.println("Role ID: " + id);
        try {
            // Vérification des permissions
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = (User) authentication.getPrincipal();
            String roleName = currentUser.getRole().getNom();

            System.out.println("Utilisateur authentifié: " + currentUser.getUsername());
            System.out.println("Rôle: " + roleName);

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                System.err.println(
                        "ERREUR: Permissions insuffisantes pour changer le statut d'un rôle. Rôle: " + roleName);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message",
                        "Vous n'avez pas les permissions nécessaires pour modifier le statut d'un rôle. Seuls les SUPER_ADMIN et ADMIN_DGPS peuvent effectuer cette action.",
                        "error", "FORBIDDEN",
                        "currentRole", roleName));
            }

            System.out.println("Permissions validées. Inversion automatique du statut");
            Role updated = roleService.changeRoleStatut(id, request.getRemoteAddr());
            System.out.println(
                    "Statut changé avec succès pour le rôle: " + updated.getNom() + " -> actif=" + updated.getActif());
            System.out.println("========================================");
            return ResponseEntity.ok(updated);
        } catch (ResourceNotFoundException e) {
            System.err.println("ERREUR NOT_FOUND changeRoleStatut: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "NOT_FOUND"));
        } catch (Exception e) {
            System.err.println("ERREUR SERVEUR changeRoleStatut: " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRole(@PathVariable UUID id, HttpServletRequest request) {
        try {
            roleService.deleteRole(id, request.getRemoteAddr());
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Rôle supprimé avec succès."));
        } catch (ResourceNotFoundException e) {
            System.err.println("ERREUR NOT_FOUND deleteRole: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "NOT_FOUND"));
        } catch (Exception e) {
            System.err.println("ERREUR SERVEUR deleteRole: " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la suppression: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }
}
