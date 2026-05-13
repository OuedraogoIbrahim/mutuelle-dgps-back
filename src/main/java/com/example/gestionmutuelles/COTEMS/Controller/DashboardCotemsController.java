package com.example.gestionmutuelles.COTEMS.Controller;

import com.example.gestionmutuelles.Enum.StatutDemandeAgrement;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Repository.DemandeAgrementRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Repository.FederationDemandeAgrementRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.DemandeAgrement.Repository.UnionDemandeAgrementRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller pour le dashboard COTEMS
 * Accessible uniquement au rôle SECRETARIAT_COTEMS
 */
@RestController
@RequestMapping("/api/v1/cotems")
@PreAuthorize("hasRole('SECRETARIAT_COTEMS')")
public class DashboardCotemsController {

    private final DemandeAgrementRepository demandeAgrementRepository;
    private final FederationDemandeAgrementRepository federationDemandeAgrementRepository;
    private final UnionDemandeAgrementRepository unionDemandeAgrementRepository;

    public DashboardCotemsController(
            DemandeAgrementRepository demandeAgrementRepository,
            FederationDemandeAgrementRepository federationDemandeAgrementRepository,
            UnionDemandeAgrementRepository unionDemandeAgrementRepository) {
        this.demandeAgrementRepository = demandeAgrementRepository;
        this.federationDemandeAgrementRepository = federationDemandeAgrementRepository;
        this.unionDemandeAgrementRepository = unionDemandeAgrementRepository;
    }

    /**
     * Obtenir les statistiques du dashboard COTEMS
     * GET /api/v1/cotems/dashboard
     * 
     * Retourne les stats séparées pour:
     * - mutuelles: Demandes d'agrément de mutuelles
     * - federations: Demandes d'agrément de fédérations
     * - unions: Demandes d'agrément d'unions
     * - globales: Stats globales tous types confondus
     */
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        try {
            // Stats pour les MUTUELLES
            Map<String, Object> statsMutuelles = new HashMap<>();
            statsMutuelles.put("nombreTotal", demandeAgrementRepository.count());
            statsMutuelles.put("nombreEnAttente",
                    demandeAgrementRepository.countByStatut(StatutDemandeAgrement.EN_ATTENTE));
            statsMutuelles.put("nombreApprobation",
                    demandeAgrementRepository.countByStatut(StatutDemandeAgrement.TERMINEE));
            statsMutuelles.put("nombreRejetees",
                    demandeAgrementRepository.countByStatut(StatutDemandeAgrement.REJETEE));

            // Stats pour les FÉDÉRATIONS
            Map<String, Object> statsFederations = new HashMap<>();
            statsFederations.put("nombreTotal", federationDemandeAgrementRepository.count());
            statsFederations.put("nombreEnAttente",
                    federationDemandeAgrementRepository.countByStatut(StatutDemandeAgrement.EN_ATTENTE));
            statsFederations.put("nombreApprobation",
                    federationDemandeAgrementRepository.countByStatut(StatutDemandeAgrement.TERMINEE));
            statsFederations.put("nombreRejetees",
                    federationDemandeAgrementRepository.countByStatut(StatutDemandeAgrement.REJETEE));

            // Stats pour les UNIONS
            Map<String, Object> statsUnions = new HashMap<>();
            statsUnions.put("nombreTotal", unionDemandeAgrementRepository.count());
            statsUnions.put("nombreEnAttente",
                    unionDemandeAgrementRepository.countByDemandeStatut(StatutDemandeAgrement.EN_ATTENTE));
            statsUnions.put("nombreApprobation",
                    unionDemandeAgrementRepository.countByDemandeStatut(StatutDemandeAgrement.TERMINEE));
            statsUnions.put("nombreRejetees",
                    unionDemandeAgrementRepository.countByDemandeStatut(StatutDemandeAgrement.REJETEE));

            // STATS GLOBALES (Total de tout)
            Map<String, Object> statsGlobales = new HashMap<>();
            long totalMutuelles = (long) statsMutuelles.get("nombreTotal");
            long totalFederations = (long) statsFederations.get("nombreTotal");
            long totalUnions = (long) statsUnions.get("nombreTotal");
            statsGlobales.put("nombreTotal", totalMutuelles + totalFederations + totalUnions);
            statsGlobales.put("nombreEnAttente",
                    (long) statsMutuelles.get("nombreEnAttente") +
                            (long) statsFederations.get("nombreEnAttente") +
                            (long) statsUnions.get("nombreEnAttente"));
            statsGlobales.put("nombreApprobation",
                    (long) statsMutuelles.get("nombreApprobation") +
                            (long) statsFederations.get("nombreApprobation") +
                            (long) statsUnions.get("nombreApprobation"));
            statsGlobales.put("nombreRejetees",
                    (long) statsMutuelles.get("nombreRejetees") +
                            (long) statsFederations.get("nombreRejetees") +
                            (long) statsUnions.get("nombreRejetees"));

            // Construction de la réponse
            Map<String, Object> dashboard = new HashMap<>();
            dashboard.put("mutuelles", statsMutuelles);
            dashboard.put("federations", statsFederations);
            dashboard.put("unions", statsUnions);
            dashboard.put("globales", statsGlobales);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", dashboard);

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur lors de la récupération des statistiques du dashboard COTEMS");
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
