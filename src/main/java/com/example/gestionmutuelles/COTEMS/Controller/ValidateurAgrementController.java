package com.example.gestionmutuelles.COTEMS.Controller;

import com.example.gestionmutuelles.COTEMS.DTO.ApprouverDemandeRequest;
import com.example.gestionmutuelles.COTEMS.DTO.MutuelleAgreeeResponse;
import com.example.gestionmutuelles.COTEMS.DTO.RejeterDemandeRequest;
import com.example.gestionmutuelles.COTEMS.Service.ValidateurAgrementService;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.DTO.DemandeAgrementResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Controller pour la validation finale des demandes d'agrément
 * Chaque endpoint a ses propres règles d'accès
 */
@RestController
@RequestMapping("/api/v1/validateur-agrement")
public class ValidateurAgrementController {

    private final ValidateurAgrementService validateurService;

    public ValidateurAgrementController(ValidateurAgrementService validateurService) {
        this.validateurService = validateurService;
    }

    /**
     * Lister toutes les mutuelles agréées (table mutuelle + demandes approuvées)
     * GET /api/v1/validateur-agrement/mutuelles-agreees
     * Accessible par: SUPER_ADMIN, ADMIN_DGPS, VALIDATEUR_AGREMENT,
     * SECRETARIAT_COTEMS,
     * UTILISATEUR_COTEMS
     */
    @GetMapping("/mutuelles-agreees")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_DGPS', 'SECRETARIAT_COTEMS', 'UTILISATEUR_COTEMS')")
    public ResponseEntity<Map<String, Object>> listerMutuellesAgreees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<MutuelleAgreeeResponse> mutuelles = validateurService.listerToutesMutuellesAgreees(pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", mutuelles.getContent());
        response.put("currentPage", mutuelles.getNumber());
        response.put("totalItems", mutuelles.getTotalElements());
        response.put("totalPages", mutuelles.getTotalPages());

        return ResponseEntity.ok(response);
    }

    /**
     * Lister toutes les demandes approuvées en attente de validation finale
     * GET /api/v1/validateur-agrement/demandes-approuvees
     * Accessible par: VALIDATEUR_AGREMENT, ADMIN_DGPS, UTILISATEUR_COTEMS
     */
    @GetMapping("/demandes-approuvees")
    @PreAuthorize("hasAnyRole('ADMIN_DGPS', 'UTILISATEUR_COTEMS')")
    public ResponseEntity<Map<String, Object>> listerDemandesApprouvees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "dateSoumission") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort.Direction direction = sortDir.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        Page<DemandeAgrementResponse> demandes = validateurService.listerDemandesApprouvees(pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", demandes.getContent());
        response.put("currentPage", demandes.getNumber());
        response.put("totalItems", demandes.getTotalElements());
        response.put("totalPages", demandes.getTotalPages());

        return ResponseEntity.ok(response);
    }

    /**
     * Valider définitivement une demande approuvée (statut TERMINEE avec
     * immatriculation)
     * Fonctionne pour les mutuelles, fédérations et unions
     * POST /api/v1/validateur-agrement/valider/{id}
     * Accessible par: VALIDATEUR_AGREMENT, ADMIN_DGPS, UTILISATEUR_COTEMS
     */
    @PostMapping("/valider/{id}")
    @PreAuthorize("hasAnyRole('ADMIN_DGPS', 'UTILISATEUR_COTEMS')")
    public ResponseEntity<Map<String, Object>> validerDemande(
            @PathVariable UUID id,
            @RequestBody ApprouverDemandeRequest request) {
        try {
            // Vérifier que le domaine d'activité est fourni
            if (request.getDomaineActivite() == null) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Le domaine d'activité est obligatoire");
                return ResponseEntity.badRequest().body(error);
            }

            // Valider la demande de manière polymorphe (fonctionne pour tous les types)
            validateurService.validerDemandePolymorphe(id, request);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Demande validée avec succès. Un email de confirmation a été envoyé.");
            response.put("demandeId", id);

            return ResponseEntity.ok(response);

        } catch (IllegalStateException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la validation : " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    /**
     * Rejeter définitivement une demande approuvée
     * Fonctionne pour les mutuelles, fédérations et unions
     * POST /api/v1/validateur-agrement/rejeter/{id}
     * Accessible par: VALIDATEUR_AGREMENT, ADMIN_DGPS, UTILISATEUR_COTEMS
     */
    @PostMapping("/rejeter/{id}")
    @PreAuthorize("hasAnyRole('ADMIN_DGPS', 'UTILISATEUR_COTEMS')")
    public ResponseEntity<Map<String, Object>> rejeterDemande(
            @PathVariable UUID id,
            @RequestBody RejeterDemandeRequest request) {
        try {
            // Vérifier que les champs obligatoires sont fournis
            if (request.getMotifRejet() == null || request.getMotifRejet().trim().isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Le motif de rejet est obligatoire");
                return ResponseEntity.badRequest().body(error);
            }

            // Rejeter la demande de manière polymorphe (fonctionne pour tous les types)
            validateurService.rejeterDemandePolymorphe(id, request);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Demande rejetée. Un email a été envoyé.");
            response.put("demandeId", id);

            return ResponseEntity.ok(response);

        } catch (IllegalStateException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors du rejet : " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }
}
