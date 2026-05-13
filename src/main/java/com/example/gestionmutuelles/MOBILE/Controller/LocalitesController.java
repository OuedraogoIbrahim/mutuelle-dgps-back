package com.example.gestionmutuelles.MOBILE.Controller;

import com.example.gestionmutuelles.Config.JwtTokenProvider;
import com.example.gestionmutuelles.MOBILE.DTO.LocaliteDTO;
import com.example.gestionmutuelles.MOBILE.Service.BeneficiariesService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Contrôleur pour les localités du mobile
 * Récupère les localités de la mutuelle de l'adhérent connecté
 */
@RestController
@RequestMapping("/api/v1/mobile/localites")
public class LocalitesController {

    @Autowired
    private BeneficiariesService beneficiariesService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    /**
     * Récupérer les localités de la mutuelle de l'adhérent
     * 
     * @param adherentId UUID de l'adhérent (query param)
     * @param request    HttpServletRequest pour valider le token JWT
     * @return Liste des localités
     */
    @GetMapping
    public ResponseEntity<?> getLocalites(
            @org.springframework.web.bind.annotation.RequestParam(required = false) UUID adherentId,
            HttpServletRequest request) {
        try {
            // Vérifier que adherentId est fourni
            if (adherentId == null) {
                return ResponseEntity.status(400).body(Map.of(
                        "success", false,
                        "error", "MISSING_ADHERENT_ID",
                        "message", "Le paramètre 'adherentId' est obligatoire."));
            }

            // Valider le token
            String token = getJwtFromRequest(request);

            if (token == null || token.isEmpty()) {
                return ResponseEntity.status(401).body(Map.of(
                        "success", false,
                        "error", "TOKEN_MISSING",
                        "message", "Token JWT manquant. Veuillez vous connecter."));
            }

            // Valider le token
            String validationError = jwtTokenProvider.validateTokenWithReason(token);
            if (validationError != null) {
                return ResponseEntity.status(401).body(Map.of(
                        "success", false,
                        "error", "TOKEN_INVALID",
                        "message", validationError));
            }

            // Récupérer les localités avec l'adherentId du query param
            List<LocaliteDTO> localites = beneficiariesService.getLocalitesForAdherent(adherentId);
            return ResponseEntity.ok(localites);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(400).body(Map.of(
                    "success", false,
                    "error", "INVALID_REQUEST",
                    "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "error", "INTERNAL_ERROR",
                    "message", e.getMessage()));
        }
    }

    /**
     * Extrait le JWT token du header Authorization
     * Format attendu: "Bearer <token>"
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
