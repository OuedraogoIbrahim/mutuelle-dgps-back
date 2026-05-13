package com.example.gestionmutuelles.centre_sante;

import com.example.gestionmutuelles.Entity.User;
import com.example.gestionmutuelles.centre_sante.dto.CentreSanteRequest;
import com.example.gestionmutuelles.centre_sante.dto.CentreSanteResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/centre/parametres")
@PreAuthorize("hasRole('AGENT_CENTRE')")
public class CentreSanteParametresController {

    private final CentreSanteService centreSanteService;

    public CentreSanteParametresController(CentreSanteService centreSanteService) {
        this.centreSanteService = centreSanteService;
    }

    /**
     * Récupère l'utilisateur connecté
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (User) authentication.getPrincipal();
    }

    /**
     * Récupère l'ID du centre de santé de l'utilisateur connecté
     */
    private UUID getCurrentCentreSanteId() {
        User user = getCurrentUser();
        if (user.getCentreSanteId() == null) {
            throw new RuntimeException("Aucun centre de santé associé à ce compte");
        }
        return user.getCentreSanteId();
    }

    /**
     * Récupérer les informations du centre de santé connecté
     * GET /api/v1/centre/parametres
     */
    @GetMapping
    public ResponseEntity<CentreSanteResponse> getMyCentreSante() {
        UUID centreSanteId = getCurrentCentreSanteId();
        CentreSanteResponse response = centreSanteService.getCentreSanteById(centreSanteId);
        return ResponseEntity.ok(response);
    }

    /**
     * Mettre à jour les informations du centre de santé connecté
     * PUT /api/v1/centre/parametres
     */
    @PutMapping
    public ResponseEntity<CentreSanteResponse> updateMyCentreSante(
            @Valid @RequestBody CentreSanteRequest request) {
        UUID centreSanteId = getCurrentCentreSanteId();
        CentreSanteResponse response = centreSanteService.updateCentreSante(centreSanteId, request);
        return ResponseEntity.ok(response);
    }
}
