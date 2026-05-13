package com.example.gestionmutuelles.Gestion_des_Mutuelles.Profile.Controller;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Profile.DTO.ChangePasswordRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Profile.DTO.ProfileResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Profile.DTO.UpdateProfileRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Profile.Service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    /**
     * GET /api/v1/profile
     * Récupère le profil de l'utilisateur connecté
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getProfile() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = (User) authentication.getPrincipal();

            ProfileResponse profile = profileService.getProfile(currentUser.getId());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Profil récupéré avec succès",
                    "data", profile));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "NOT_FOUND"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Une erreur est survenue lors de la récupération du profil",
                    "error", "SERVER_ERROR"));
        }
    }

    /**
     * PUT /api/v1/profile
     * Met à jour le profil de l'utilisateur connecté
     */
    @PutMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = (User) authentication.getPrincipal();

            ProfileResponse updatedProfile = profileService.updateProfile(currentUser.getId(), request);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Profil mis à jour avec succès",
                    "data", updatedProfile));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "VALIDATION_ERROR"));
        } catch (DataIntegrityViolationException e) {
            String message = e.getMessage();
            String field = "inconnu";

            if (message.contains("email") || message.contains("Cet email est déjà utilisé")) {
                field = "email";
                message = "Cet email est déjà utilisé par un autre utilisateur";
            }

            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                    "success", false,
                    "message", message,
                    "error", "DUPLICATE_ENTRY",
                    "field", field));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Une erreur est survenue lors de la mise à jour du profil",
                    "error", "SERVER_ERROR"));
        }
    }

    /**
     * POST /api/v1/profile/change-password
     * Change le mot de passe de l'utilisateur connecté
     */
    @PostMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = (User) authentication.getPrincipal();

            profileService.changePassword(currentUser.getId(), request);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Mot de passe modifié avec succès"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "success", false,
                    "message", e.getMessage(),
                    "error", "VALIDATION_ERROR"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "Une erreur est survenue lors du changement de mot de passe",
                    "error", "SERVER_ERROR"));
        }
    }
}
