package com.example.gestionmutuelles.Gestion_des_Mutuelles.configuration.controller;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.configuration.dto.ConfigurationResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.configuration.dto.ConfigurationUpdateRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.configuration.service.ConfigurationApplicationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller pour gérer la configuration globale de l'application
 */
@RestController
@RequestMapping("/api/v1/configuration")
public class ConfigurationApplicationController {

    private final ConfigurationApplicationService configurationService;

    public ConfigurationApplicationController(ConfigurationApplicationService configurationService) {
        this.configurationService = configurationService;
    }

    /**
     * Récupère la configuration globale de l'application
     * Accessible par tous les utilisateurs authentifiés
     */
    @GetMapping
    public ResponseEntity<ConfigurationResponse> getConfiguration() {
        ConfigurationResponse configuration = configurationService.getConfiguration();
        return ResponseEntity.ok(configuration);
    }

    /**
     * Met à jour la configuration globale de l'application
     * Accessible uniquement par les administrateurs
     */
    @PutMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_DGPS')")
    public ResponseEntity<ConfigurationResponse> updateConfiguration(
            @RequestBody ConfigurationUpdateRequest request) {
        ConfigurationResponse updated = configurationService.updateConfiguration(request);
        return ResponseEntity.ok(updated);
    }
}
