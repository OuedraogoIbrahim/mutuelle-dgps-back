package com.example.gestionmutuelles.Gestion_des_Mutuelles.Dashboard.Controller;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.Dashboard.DTO.DashboardStatsResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Dashboard.DTO.RepartitionGeographiqueResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Dashboard.DTO.StatsFinancieresResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Dashboard.Service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller pour les endpoints du dashboard administrateur
 * Accessible uniquement aux administrateurs
 */
@RestController
@RequestMapping("/api/v1/dashboard")
@PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * GET /api/v1/dashboard/stats
     * Retourne les statistiques globales du dashboard
     * 
     * @return Snapshot complet des statistiques principales
     */
    // @GetMapping("/stats")
    // public ResponseEntity<DashboardStatsResponse> getStatistiquesGlobales() {
    //     DashboardStatsResponse stats = dashboardService.getStatistiquesGlobales();
    //     return ResponseEntity.ok(stats);
    // }

    /**
     * GET /api/v1/dashboard/repartition-geographique
     * Retourne la répartition géographique des mutuelles
     * 
     * @return Répartition par région, province et commune
     */
    // @GetMapping("/repartition-geographique")
    // public ResponseEntity<RepartitionGeographiqueResponse> getRepartitionGeographique() {
    //     RepartitionGeographiqueResponse repartition = dashboardService.getRepartitionGeographique();
    //     return ResponseEntity.ok(repartition);
    // }

    /**
     * GET /api/v1/dashboard/stats-financieres
     * Retourne les statistiques financières liées aux cotisations
     * 
     * @return Statistiques financières complètes
     */
    // @GetMapping("/stats-financieres")
    // public ResponseEntity<StatsFinancieresResponse> getStatistiquesFinancieres() {
    //     StatsFinancieresResponse stats = dashboardService.getStatistiquesFinancieres();
    //     return ResponseEntity.ok(stats);
    // }
}
