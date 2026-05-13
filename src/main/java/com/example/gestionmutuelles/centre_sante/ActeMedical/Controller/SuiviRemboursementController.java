package com.example.gestionmutuelles.centre_sante.ActeMedical.Controller;

import com.example.gestionmutuelles.centre_sante.ActeMedical.Service.SuiviRemboursementService;
import com.example.gestionmutuelles.centre_sante.ActeMedical.dto.SuiviRemboursementMutuelleResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller pour le suivi des remboursements des mutuelles
 * Permet au centre de santé de suivre les paiements de chaque mutuelle
 */
@RestController
@RequestMapping("/api/v1/centre-sante/suivi-remboursements")
@PreAuthorize("hasAnyRole('GESTIONNAIRE_CENTRE_SANTE', 'AGENT_CENTRE')")
public class SuiviRemboursementController {

    private final SuiviRemboursementService suiviRemboursementService;

    public SuiviRemboursementController(SuiviRemboursementService suiviRemboursementService) {
        this.suiviRemboursementService = suiviRemboursementService;
    }

    /**
     * Récupère le suivi des remboursements pour toutes les mutuelles
     * 
     * @return Liste des statistiques de remboursement par mutuelle
     */
    @GetMapping
    public ResponseEntity<List<SuiviRemboursementMutuelleResponse>> getSuiviRemboursements() {
        List<SuiviRemboursementMutuelleResponse> suivi = suiviRemboursementService.getSuiviRemboursements();
        return ResponseEntity.ok(suivi);
    }

    /**
     * Récupère le suivi des remboursements pour une mutuelle spécifique
     * 
     * @param mutuelleId ID de la mutuelle
     * @return Statistiques de remboursement pour la mutuelle
     */
    @GetMapping("/{mutuelleId}")
    public ResponseEntity<SuiviRemboursementMutuelleResponse> getSuiviRemboursementMutuelle(
            @PathVariable UUID mutuelleId) {
        SuiviRemboursementMutuelleResponse suivi = suiviRemboursementService.getSuiviRemboursementMutuelle(mutuelleId);
        return ResponseEntity.ok(suivi);
    }
}
