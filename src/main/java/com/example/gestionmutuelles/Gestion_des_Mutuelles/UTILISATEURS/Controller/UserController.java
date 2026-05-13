package com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Controller;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.DTO.UserDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service.UserService;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service.AuditService;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;
    private final AuditService auditService;

    public UserController(UserService userService, AuditService auditService) {
        this.userService = userService;
        this.auditService = auditService;
    }

    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody User user, HttpServletRequest request) {
        try {
            // Vérification des permissions
            User currentUser = (User) org.springframework.security.core.context.SecurityContextHolder
                    .getContext().getAuthentication().getPrincipal();
            String roleName = currentUser.getRole().getNom();

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message",
                        "Vous n'avez pas les permissions nécessaires pour créer un utilisateur. Seuls les SUPER_ADMIN et ADMIN_DGPS peuvent effectuer cette action.",
                        "error", "FORBIDDEN"));
            }

            User created = userService.createUser(user, request.getRemoteAddr());
            return ResponseEntity.ok(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(400).body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "VALIDATION_ERROR"));
        } catch (com.example.gestionmutuelles.exception.ResourceNotFoundException e) {
            return ResponseEntity.status(404).body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "RESOURCE_NOT_FOUND"));
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            String message = "Une erreur s'est produite lors de la création";
            String field = "unknown";
            String errorMsg = e.getMessage() != null ? e.getMessage().toLowerCase() : "";

            if (errorMsg.contains("duplicate entry")) {
                // Extraire la valeur en double et le nom de la contrainte
                if (errorMsg.contains("uk6dotkott2kjsp8vw4d0m25fb7")) {
                    message = "Cet email est déjà utilisé par un autre utilisateur";
                    field = "email";
                } else if (errorMsg.contains("ukr43af9ap4edm43mmtq01oddj6")) {
                    message = "Ce nom d'utilisateur est déjà pris";
                    field = "username";
                } else {
                    // Tentative de détection générique
                    message = "Ces informations sont déjà utilisées. Veuillez vérifier l'email et le nom d'utilisateur.";
                }
            } else if (errorMsg.contains("cannot be null")) {
                message = "Tous les champs obligatoires doivent être renseignés";
                field = "required";
            }

            return ResponseEntity.status(400).body(Map.of(
                    "success", false,
                    "message", message,
                    "error", "DUPLICATE_ENTRY",
                    "field", field));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "message", "Une erreur technique s'est produite. Veuillez réessayer.",
                    "error", "INTERNAL_ERROR",
                    "details", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUser(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getUserDTOById(id));
    }

    @GetMapping
    public ResponseEntity<Page<UserDTO>> getAllUsers(
            @RequestParam(required = false) String nom,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) String role,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(userService.getAllUsers(nom, email, statut, role, pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable UUID id, @RequestBody User user, HttpServletRequest request) {
        try {
            System.out.println("=== UPDATE USER REQUEST ===");
            System.out.println("User ID: " + id);
            System.out.println("Payload: " + user);

            // Vérifier les permissions
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = (User) authentication.getPrincipal();
            if (!currentUser.getRole().getNom().equals("SUPER_ADMIN")
                    && !currentUser.getRole().getNom().equals("ADMIN_DGPS")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message", "Vous n'avez pas les permissions nécessaires pour modifier un utilisateur.",
                        "error", "FORBIDDEN"));
            }

            User updated = userService.updateUser(id, user, request.getRemoteAddr());
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            System.err.println("ERREUR VALIDATION: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "VALIDATION_ERROR"));
        } catch (DataIntegrityViolationException e) {
            System.err.println("ERREUR CONTRAINTE BD: " + e.getMessage());
            e.printStackTrace();
            String message = e.getMessage();
            String field = "inconnu";

            if (message.contains("ukr43af9ap4edm43mmtq01oddj6")) {
                field = "username";
                message = "Ce nom d'utilisateur existe déjà.";
            } else if (message.contains("uk6dotkott2kjsp8vw4d0m25fb7")) {
                field = "email";
                message = "Cet email est déjà utilisé.";
            } else {
                message = "Cette valeur existe déjà dans le système.";
            }

            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", message,
                    "error", "DUPLICATE_ENTRY",
                    "field", field));
        } catch (Exception e) {
            System.err.println("ERREUR INCONNUE: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Une erreur est survenue lors de la modification de l'utilisateur: " + e.getMessage(),
                    "error", "SERVER_ERROR"));
        }
    }

    @PutMapping("/{id}/statut")
    public ResponseEntity<?> changeUserStatut(@PathVariable UUID id, HttpServletRequest request) {
        System.out.println("========================================");
        System.out.println("✅ CONTROLLER ATTEINT - CHANGE USER STATUS");
        System.out.println("Request URI complet: " + request.getRequestURI());
        System.out.println("Method: " + request.getMethod());
        try {
            System.out.println("CHANGE USER STATUS - DEBUT");
            System.out.println("User ID: " + id);
            System.out.println("Headers Authorization: " + request.getHeader("Authorization"));

            // Vérification des permissions
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = (User) authentication.getPrincipal();
            String roleName = currentUser.getRole().getNom();

            System.out.println("Utilisateur authentifié: " + currentUser.getUsername());
            System.out.println("Rôle: " + roleName);

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                System.err.println("ERREUR: Permissions insuffisantes pour changer le statut. Rôle: " + roleName);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message",
                        "Vous n'avez pas les permissions nécessaires pour modifier le statut d'un utilisateur. Seuls les SUPER_ADMIN et ADMIN_DGPS peuvent effectuer cette action.",
                        "error", "FORBIDDEN",
                        "currentRole", roleName));
            }

            System.out.println("Permissions validées. Inversion automatique du statut");
            User updated = userService.changeUserStatut(id, request.getRemoteAddr());
            System.out.println("Statut changé avec succès pour l'utilisateur: " + updated.getUsername() + " -> "
                    + updated.getStatut());
            System.out.println("CHANGE USER STATUS - FIN - SUCCESS");
            System.out.println("========================================");
            return ResponseEntity.ok(updated);
        } catch (ResourceNotFoundException e) {
            System.err.println("ERREUR NOT_FOUND: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "NOT_FOUND"));
        } catch (Exception e) {
            System.err.println("ERREUR SERVEUR changeUserStatut: " + e.getClass().getName() + " - " + e.getMessage());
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
    public ResponseEntity<?> deleteUser(@PathVariable UUID id, HttpServletRequest request) {
        try {
            System.out.println("=== DELETE USER REQUEST ===");
            System.out.println("User ID to delete: " + id);

            // Vérifier les permissions
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            System.out.println("Authentication: " + authentication);
            System.out.println("Authentication Principal: " + authentication.getPrincipal());

            User currentUser = (User) authentication.getPrincipal();
            System.out.println("Current User: " + currentUser.getUsername());
            System.out.println("Current User Role: " + currentUser.getRole());
            System.out.println("Current User Role Name: "
                    + (currentUser.getRole() != null ? currentUser.getRole().getNom() : "NULL"));

            if (currentUser.getRole() == null || currentUser.getRole().getNom() == null) {
                System.err.println("ERREUR: Le rôle de l'utilisateur est null!");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message", "Erreur: Votre rôle n'est pas défini.",
                        "error", "ROLE_NULL"));
            }

            if (!currentUser.getRole().getNom().equals("SUPER_ADMIN")
                    && !currentUser.getRole().getNom().equals("ADMIN_DGPS")) {
                System.err.println("ERREUR: Permissions insuffisantes. Rôle actuel: " + currentUser.getRole().getNom());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message",
                        "Vous n'avez pas les permissions nécessaires. Seuls les SUPER_ADMIN et ADMIN_DGPS peuvent supprimer un utilisateur.",
                        "error", "FORBIDDEN",
                        "currentRole", currentUser.getRole().getNom()));
            }

            System.out.println("Permissions validées. Suppression en cours...");

            userService.deleteUser(id, request.getRemoteAddr());
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Utilisateur supprimé avec succès."));
        } catch (ResourceNotFoundException e) {
            System.err.println("ERREUR NOT_FOUND deleteUser: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "NOT_FOUND"));
        } catch (Exception e) {
            System.err.println("ERREUR SERVEUR deleteUser: " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la suppression: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    @PostMapping("/{id}/reset-password")
    public ResponseEntity<?> resetPassword(@PathVariable UUID id, HttpServletRequest request) {
        System.out.println("========================================");
        System.out.println("✅ CONTROLLER ATTEINT - RESET PASSWORD");
        System.out.println("User ID: " + id);
        try {
            // Vérification des permissions
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = (User) authentication.getPrincipal();
            String roleName = currentUser.getRole().getNom();

            System.out.println("Utilisateur authentifié: " + currentUser.getUsername());
            System.out.println("Rôle: " + roleName);

            if (!"SUPER_ADMIN".equals(roleName) && !"ADMIN_DGPS".equals(roleName)) {
                System.err.println(
                        "ERREUR: Permissions insuffisantes pour réinitialiser le mot de passe. Rôle: " + roleName);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message",
                        "Vous n'avez pas les permissions nécessaires pour réinitialiser un mot de passe. Seuls les SUPER_ADMIN et ADMIN_DGPS peuvent effectuer cette action.",
                        "error", "FORBIDDEN",
                        "currentRole", roleName));
            }

            System.out.println("Permissions validées. Réinitialisation du mot de passe...");
            User updated = userService.resetPassword(id, request.getRemoteAddr());
            System.out.println("Mot de passe réinitialisé avec succès pour l'utilisateur: " + updated.getUsername());
            System.out.println("Email envoyé à: " + updated.getEmail());
            System.out.println("RESET PASSWORD - FIN - SUCCESS");
            System.out.println("========================================");

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message",
                    "Le mot de passe a été réinitialisé avec succès. Un email contenant le nouveau mot de passe a été envoyé à "
                            + updated.getEmail(),
                    "email", updated.getEmail()));
        } catch (ResourceNotFoundException e) {
            System.err.println("ERREUR NOT_FOUND resetPassword: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "NOT_FOUND"));
        } catch (Exception e) {
            System.err.println("ERREUR SERVEUR resetPassword: " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Erreur serveur lors de la réinitialisation du mot de passe: " + e.getMessage(),
                    "error", "SERVER_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }
}
