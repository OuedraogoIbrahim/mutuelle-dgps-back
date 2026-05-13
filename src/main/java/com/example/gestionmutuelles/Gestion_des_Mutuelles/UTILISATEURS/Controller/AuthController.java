package com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Controller;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.DTO.AuthLoginRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.DTO.AuthLoginResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.DTO.AdherentLoginRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.DTO.AdherentLoginResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service.AuditService;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final AuditService auditService;

    public AuthController(AuthService authService, AuditService auditService) {
        this.authService = authService;
        this.auditService = auditService;
    }

    /**
     * Connexion pour les administrateurs (DGPS, ADMIN)
     * POST /api/v1/auth/admin/login
     */
    @PostMapping("/admin/login")
    public ResponseEntity<?> adminLogin(
            @RequestBody AuthLoginRequest request,
            HttpServletRequest httpRequest) {
        return handleLogin(request, httpRequest, "ADMIN");
    }

    /**
     * Connexion pour les mutuelles (RESPONSABLE_MUTUELLE, ADMIN_MUTUELLE,
     * SECRETAIRE_MUTUELLE)
     * POST /api/v1/auth/mutuelle/login
     */
    @PostMapping("/mutuelle/login")
    public ResponseEntity<?> mutuelleLogin(
            @RequestBody AuthLoginRequest request,
            HttpServletRequest httpRequest) {
        return handleLogin(request, httpRequest, "MUTUELLE");
    }

    /**
     * Connexion pour les centres de santé (AGENT_CENTRE)
     * POST /api/v1/auth/centre/login
     */
    @PostMapping("/centre/login")
    public ResponseEntity<?> centreLogin(
            @RequestBody AuthLoginRequest request,
            HttpServletRequest httpRequest) {
        return handleLogin(request, httpRequest, "CENTRE");
    }

    /**
     * Connexion pour les utilisateurs COTEMS (SECRETARIAT_COTEMS,
     * UTILISATEUR_COTEMS)
     * POST /api/v1/auth/cotems/login
     */
    @PostMapping("/cotems/login")
    public ResponseEntity<?> cotemsLogin(
            @RequestBody AuthLoginRequest request,
            HttpServletRequest httpRequest) {
        return handleLogin(request, httpRequest, "COTEMS");
    }

    /**
     * Connexion pour les utilisateurs Fédération (UTILISATEUR_FEDERATION)
     * POST /api/v1/auth/federation/login
     */
    @PostMapping("/federation/login")
    public ResponseEntity<?> federationLogin(
            @RequestBody AuthLoginRequest request,
            HttpServletRequest httpRequest) {
        return handleLogin(request, httpRequest, "FEDERATION");
    }

    /**
     * Connexion pour les utilisateurs Union (UTILISATEUR_UNION)
     * POST /api/v1/auth/union/login
     */
    @PostMapping("/union/login")
    public ResponseEntity<?> unionLogin(
            @RequestBody AuthLoginRequest request,
            HttpServletRequest httpRequest) {
        return handleLogin(request, httpRequest, "UNION");
    }

    /**
     * Connexion pour les utilisateurs Structure Faitière
     * (UTILISATEUR_STRUCTURE_APPUI)
     * POST /api/v1/auth/structure/login
     */
    @PostMapping("/structure/login")
    public ResponseEntity<?> structureLogin(
            @RequestBody AuthLoginRequest request,
            HttpServletRequest httpRequest) {
        return handleLogin(request, httpRequest, "STRUCTURE");
    }

    /**
     * Connexion pour les adhérents mobiles
     * POST /api/v1/auth/adherent/login
     * Requiert: nom, prenom, matricule (pas de mot de passe)
     */
    @PostMapping("/adherent/login")
    public ResponseEntity<?> adherentLogin(
            @RequestBody AdherentLoginRequest request,
            HttpServletRequest httpRequest) {
        try {
            AdherentLoginResponse response = authService.loginAdherent(request, httpRequest.getRemoteAddr());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return handleLoginError(e);
        }
    }

    /**
     * Gère la connexion avec vérification du type d'utilisateur
     */
    private ResponseEntity<?> handleLogin(AuthLoginRequest request, HttpServletRequest httpRequest, String userType) {
        try {
            AuthLoginResponse response = authService.login(request, httpRequest.getRemoteAddr(), userType);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return handleLoginError(e);
        }
    }

    /**
     * Gère les erreurs de connexion
     */
    private ResponseEntity<?> handleLoginError(Exception e) {
        System.err.println("ERREUR LOGIN: " + e.getClass().getName() + " - " + e.getMessage());
        e.printStackTrace();
        String errorMessage = e.getMessage();

        // Déterminer le code d'erreur approprié
        if (errorMessage.contains("Email ou mot de passe incorrect") ||
                errorMessage.contains("Les informations sont invalides") ||
                errorMessage.contains("Les informations d'adhérent sont invalides")) {
            return ResponseEntity.status(403).body(Map.of(
                    "success", false,
                    "message", "Les informations sont invalides",
                    "error", "INVALID_CREDENTIALS"));
        } else if (errorMessage.contains("Compte désactivé") || 
                errorMessage.contains("n'est pas actif")) {
            return ResponseEntity.status(403).body(Map.of(
                    "success", false,
                    "message", "Votre compte a été désactivé. Veuillez contacter l'administrateur.",
                    "error", "ACCOUNT_DISABLED"));
        } else {
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "message", "Erreur de connexion: " + errorMessage,
                    "error", "LOGIN_ERROR",
                    "exceptionType", e.getClass().getSimpleName(),
                    "stackTrace", e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : "N/A"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletRequest request) {
        return ResponseEntity.ok("Déconnexion réussie");
    }
}
