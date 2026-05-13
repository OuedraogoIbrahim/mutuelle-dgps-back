package com.example.gestionmutuelles.Admin.Dashboard.controller;

import com.example.gestionmutuelles.Admin.Dashboard.dto.DashboardAdminResponse;
import com.example.gestionmutuelles.Admin.Dashboard.service.DashboardAdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Controller pour le dashboard administrateur
 */
@RestController
@RequestMapping("/api/v1/admin/dashboard")
public class DashboardAdminController {

    private final DashboardAdminService dashboardAdminService;

    public DashboardAdminController(DashboardAdminService dashboardAdminService) {
        this.dashboardAdminService = dashboardAdminService;
    }

    /**
     * Récupère toutes les statistiques du dashboard admin
     * 
     * @param annee         Année pour les statistiques de cotisations (optionnel,
     *                      par défaut année en cours)
     * @param centreSanteId Identifiant du centre de santé pour filtrer (optionnel)
     * @param mutuelleId    Identifiant de la mutuelle pour filtrer (optionnel)
     * @return Statistiques globales et données pour les graphiques
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_DGPS')")
    public ResponseEntity<DashboardAdminResponse> getStatistiquesDashboard(
            @RequestParam(required = false) Integer annee,
            @RequestParam(required = false) UUID centreSanteId,
            @RequestParam(required = false) UUID mutuelleId) {
        DashboardAdminResponse response = dashboardAdminService.getStatistiquesDashboard(annee, centreSanteId,
                mutuelleId);
        return ResponseEntity.ok(response);
    }
}
