package com.example.gestionmutuelles.Gestion_des_Mutuelles.statistiques.controller;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.statistiques.dto.StatistiquesMutuelleResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.statistiques.service.StatistiquesMutuelleService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Controller pour les statistiques détaillées d'une mutuelle
 * Accessible aux administrateurs
 */
@RestController
@RequestMapping("/api/v1/admin/statistiques/mutuelles")
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_DGPS')")
public class StatistiquesMutuelleController {

    private final StatistiquesMutuelleService statistiquesService;

    public StatistiquesMutuelleController(StatistiquesMutuelleService statistiquesService) {
        this.statistiquesService = statistiquesService;
    }

    /**
     * Récupère toutes les statistiques détaillées d'une mutuelle
     * GET /api/v1/admin/statistiques/mutuelles/{mutuelleId}
     */
    @GetMapping("/{mutuelleId}")
    public ResponseEntity<StatistiquesMutuelleResponse> getStatistiquesMutuelle(
            @PathVariable UUID mutuelleId) {

        StatistiquesMutuelleResponse statistiques = statistiquesService.getStatistiquesMutuelle(mutuelleId);
        return ResponseEntity.ok(statistiques);
    }
}
