package com.example.gestionmutuelles.Mutuelle.Dashboard.controller;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.Mutuelle.Dashboard.dto.DashboardMutuelleResponse;
import com.example.gestionmutuelles.Mutuelle.Dashboard.dto.MutuelleStatsResponse;
import com.example.gestionmutuelles.Mutuelle.Dashboard.service.DashboardMutuelleService;
import com.example.gestionmutuelles.Mutuelle.Dashboard.service.MutuelleStatsService;
import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Service.AuthenticationHelper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Contrôleur pour les statistiques du dashboard d'une mutuelle
 */
@RestController
@RequestMapping("/api/v1/mutuelles/dashboard")
public class DashboardMutuelleController {

    private final DashboardMutuelleService dashboardMutuelleService;
    private final MutuelleStatsService mutuelleStatsService;
    private final AuthenticationHelper authHelper;

    public DashboardMutuelleController(
            DashboardMutuelleService dashboardMutuelleService,
            MutuelleStatsService mutuelleStatsService,
            AuthenticationHelper authHelper) {
        this.dashboardMutuelleService = dashboardMutuelleService;
        this.mutuelleStatsService = mutuelleStatsService;
        this.authHelper = authHelper;
    }

    /**
     * Récupère les statistiques du dashboard de la mutuelle connectée
     * Pour les admins sans mutuelleId, retourne des stats vides/globales
     *
     * @return Statistiques du dashboard
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE', 'AGENT_MUTUELLE', 'GESTIONNAIRE_MUTUELLE', 'SUPER_ADMIN', 'ADMIN_DGPS')")
    public ResponseEntity<DashboardMutuelleResponse> getStatistiquesDashboard() {
        User currentUser = authHelper.getCurrentUser();
        UUID mutuelleId = currentUser.getMutuelleId();

        // Si l'utilisateur n'a pas de mutuelleId (admin DGPS par exemple)
        if (mutuelleId == null) {
            // Retourner des statistiques vides pour les admins
            DashboardMutuelleResponse emptyStats = new DashboardMutuelleResponse();
            emptyStats.setNomMutuelle("Tableau de bord global");
            DashboardMutuelleResponse.BeneficiairesStats emptyBenefStats = new DashboardMutuelleResponse.BeneficiairesStats();
            emptyBenefStats.setTotalAdherents(0);
            emptyBenefStats.setTotalBeneficiaires(0);
            emptyBenefStats.setTotalPersonnesACharge(0);
            emptyStats.setBeneficiaires(emptyBenefStats);
            return ResponseEntity.ok(emptyStats);
        }

        DashboardMutuelleResponse stats = dashboardMutuelleService.getStatistiquesMutuelle(mutuelleId);
        return ResponseEntity.ok(stats);
    }

    /**
     * Récupère les statistiques mensuelles d'une mutuelle pour une année donnée
     * Onglet de statistiques détaillées: cotisations, adhésions, remboursements,
     * bénéficiaires par mois
     * 
     * @param annee Année (optionnelle, année en cours par défaut)
     * @return Statistiques mensuelles
     */
    @GetMapping("/stats-mensuelles")
    @PreAuthorize("hasAnyRole('RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE', 'AGENT_MUTUELLE', 'GESTIONNAIRE_MUTUELLE', 'SUPER_ADMIN', 'ADMIN_DGPS')")
    public ResponseEntity<MutuelleStatsResponse> getStatistiquesMenuelles(
            @RequestParam(required = false) Integer annee) {
        User currentUser = authHelper.getCurrentUser();
        UUID mutuelleId = currentUser.getMutuelleId();

        // Si l'utilisateur n'a pas de mutuelleId (admin DGPS par exemple), retourner
        // une erreur
        if (mutuelleId == null) {
            return ResponseEntity.badRequest().build();
        }

        MutuelleStatsResponse stats = mutuelleStatsService.getStatistiquesMenuelles(mutuelleId, annee);
        return ResponseEntity.ok(stats);
    }
}
