package com.example.gestionmutuelles.Mutuelle.Parametres.controller;

import com.example.gestionmutuelles.Mutuelle.Parametres.dto.ParametresMutuelleDTO;
import com.example.gestionmutuelles.Mutuelle.Parametres.dto.ParametresMutuelleUpdateDTO;
import com.example.gestionmutuelles.Mutuelle.Parametres.service.ParametresMutuelleService;
import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Service.AuthenticationHelper;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Contrôleur pour la gestion des paramètres d'une mutuelle
 */
@RestController
@RequestMapping("/api/v1/mutuelles/parametres")
public class ParametresMutuelleController {

    private final ParametresMutuelleService parametresMutuelleService;
    private final AuthenticationHelper authHelper;

    public ParametresMutuelleController(
            ParametresMutuelleService parametresMutuelleService,
            AuthenticationHelper authHelper) {
        this.parametresMutuelleService = parametresMutuelleService;
        this.authHelper = authHelper;
    }

    /**
     * Récupère les paramètres de la mutuelle connectée
     * 
     * @return Paramètres de la mutuelle
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE', 'AGENT_MUTUELLE')")
    public ResponseEntity<ParametresMutuelleDTO> getParametres() {
        UUID mutuelleId = authHelper.requireMutuelleId();
        ParametresMutuelleDTO parametres = parametresMutuelleService.getParametres(mutuelleId);
        return ResponseEntity.ok(parametres);
    }

    /**
     * Met à jour les paramètres de la mutuelle connectée
     * 
     * @param request Données de mise à jour
     * @return Paramètres mis à jour
     */
    @PutMapping
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE', 'RESPONSABLE_MUTUELLE', 'ADMIN_MUTUELLE')")
    public ResponseEntity<ParametresMutuelleDTO> updateParametres(
            @Valid @RequestBody ParametresMutuelleUpdateDTO request) {
        UUID mutuelleId = authHelper.requireMutuelleId();
        ParametresMutuelleDTO parametres = parametresMutuelleService.updateParametres(mutuelleId, request);
        return ResponseEntity.ok(parametres);
    }
}
