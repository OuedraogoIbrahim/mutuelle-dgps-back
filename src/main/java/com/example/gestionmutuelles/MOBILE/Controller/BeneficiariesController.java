package com.example.gestionmutuelles.MOBILE.Controller;

import com.example.gestionmutuelles.Config.JwtTokenProvider;
import com.example.gestionmutuelles.MOBILE.DTO.BeneficiaryDTO;
import com.example.gestionmutuelles.MOBILE.DTO.CreatePersonneAChargeDTO;
import com.example.gestionmutuelles.MOBILE.DTO.CotisationHistoriqueDTO;
import com.example.gestionmutuelles.MOBILE.Service.BeneficiariesService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/mobile/beneficiaires")
public class BeneficiariesController {

    @Autowired
    private BeneficiariesService beneficiariesService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    /**
     * Liste tous les bénéficiaires (adhérent + personnes à charge) pour un adhérent
     * 
     * @param adherentId UUID de l'adhérent (query param)
     * @param request    HttpServletRequest pour valider le token JWT
     * @return Liste des bénéficiaires avec leurs informations respectives
     */
    @GetMapping
    public ResponseEntity<?> getBeneficiaries(
            @RequestParam(required = false) UUID adherentId,
            HttpServletRequest request) {
        try {
            // Vérifier que adherentId est fourni
            if (adherentId == null) {
                return ResponseEntity.status(400).body(Map.of(
                        "success", false,
                        "error", "MISSING_ADHERENT_ID",
                        "message", "Le paramètre 'adherentId' est obligatoire."));
            }

            // Valider le token (vérifier que l'utilisateur est authentifié)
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

            System.out.println("✅ [GET /beneficiaires] Récupération pour adhérent: " + adherentId);

            // Récupérer les bénéficiaires avec l'adherentId du query param
            List<BeneficiaryDTO> beneficiaries = beneficiariesService.getBeneficiariesForAdherent(adherentId);
            return ResponseEntity.ok(beneficiaries);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(401).body(Map.of(
                    "success", false,
                    "error", "TOKEN_INVALID",
                    "message", "Token invalide: " + e.getMessage()));
        } catch (Exception e) {
            System.err.println("❌ Exception: " + e.getMessage());
            e.printStackTrace();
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

    /**
     * Créer une personne à charge pour l'adhérent
     * 
     * @param adherentId UUID de l'adhérent (query param)
     * @param dto        Données de la personne à charge
     * @param photo      Photo de la personne à charge
     * @param request    HttpServletRequest pour valider le token JWT
     * @return BeneficiaryDTO de la personne à charge créée
     */
    @PostMapping(consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> creerPersonneACharge(
            @RequestParam(required = false) UUID adherentId,
            @Valid @RequestPart("data") CreatePersonneAChargeDTO dto,
            @RequestPart("photo") org.springframework.web.multipart.MultipartFile photo,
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

            String validationError = jwtTokenProvider.validateTokenWithReason(token);
            if (validationError != null) {
                return ResponseEntity.status(401).body(Map.of(
                        "success", false,
                        "error", "TOKEN_INVALID",
                        "message", validationError));
            }

            // Créer la personne à charge avec l'adherentId du query param
            BeneficiaryDTO personne = beneficiariesService.creerPersonneACharge(dto, photo, adherentId);
            return ResponseEntity.status(HttpStatus.CREATED).body(personne);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(400).body(Map.of(
                    "success", false,
                    "error", "INVALID_DATA",
                    "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "error", "INTERNAL_ERROR",
                    "message", e.getMessage()));
        }
    }

    /**
     * Supprimer une personne à charge (soft delete)
     * 
     * @param adherentId        UUID de l'adhérent (query param)
     * @param personneAChargeId UUID de la personne à charge à supprimer (path
     *                          param)
     * @param request           HttpServletRequest pour valider le token JWT
     */
    @DeleteMapping("/{personneAChargeId}")
    public ResponseEntity<?> supprimerPersonneACharge(
            @RequestParam(required = false) UUID adherentId,
            @PathVariable UUID personneAChargeId,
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

            String validationError = jwtTokenProvider.validateTokenWithReason(token);
            if (validationError != null) {
                return ResponseEntity.status(401).body(Map.of(
                        "success", false,
                        "error", "TOKEN_INVALID",
                        "message", validationError));
            }

            // Supprimer la personne à charge avec l'adherentId du query param
            beneficiariesService.supprimerPersonneACharge(personneAChargeId, adherentId);
            return ResponseEntity.noContent().build();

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
     * Récupérer l'historique de cotisation de l'adhérent et ses personnes à charge
     * 
     * @param adherentId UUID de l'adhérent (query param)
     * @param request    HttpServletRequest pour valider le token JWT
     * @return Historique des cotisations trié par date de paiement (plus récente
     *         d'abord)
     */
    @GetMapping("/historique")
    public ResponseEntity<?> getCotisationsHistory(
            @RequestParam(required = false) UUID adherentId,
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

            // Récupérer l'historique de cotisation avec l'adherentId du query param
            List<CotisationHistoriqueDTO> historique = beneficiariesService
                    .getCotisationsHistoryForAdherent(adherentId);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", historique,
                    "count", historique.size()));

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
}
