package com.example.gestionmutuelles.Public.Controller;

import com.example.gestionmutuelles.Public.DTO.PublicDashboardStatsDTO;
import com.example.gestionmutuelles.Public.Service.PublicDashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller PUBLIC pour les statistiques du portail
 * Accessible sans authentification
 */
@RestController
@RequestMapping("/api/public/statistics")
public class PublicDashboardController {

    private final PublicDashboardService dashboardService;

    public PublicDashboardController(PublicDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * Récupère les statistiques du portail public
     * 
     * @return PublicDashboardStatsDTO contenant:
     *         - mutuellesCommunautairesAgreees
     *         - mutuellesCommunautairesNonAgreees
     *         - mutuellesProfessionnellesAgreees
     *         - mutuellesProfessionnellesNonAgreees
     *         - federationsAgreees
     *         - unionsAgreees
     *         - structuresAppui
     *         - centresSante
     *         - documentation
     */
    @GetMapping
    public ResponseEntity<PublicDashboardStatsDTO> getStatistics() {
        PublicDashboardStatsDTO stats = dashboardService.getStatistics();
        return ResponseEntity.ok(stats);
    }
}
