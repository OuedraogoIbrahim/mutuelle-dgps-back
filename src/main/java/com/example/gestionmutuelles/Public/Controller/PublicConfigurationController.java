package com.example.gestionmutuelles.Public.Controller;

import com.example.gestionmutuelles.Public.DTO.PublicConfigurationDTO;
import com.example.gestionmutuelles.Public.Service.PublicConfigurationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller public pour récupérer les configurations de l'application
 * Accessible sans authentification
 * Exclut le numero_ordre_immatriculation pour des raisons de sécurité
 */
@RestController
@RequestMapping("/api/public/configurations")
@CrossOrigin(origins = "*")
public class PublicConfigurationController {

    private final PublicConfigurationService configurationService;

    public PublicConfigurationController(PublicConfigurationService configurationService) {
        this.configurationService = configurationService;
    }

    /**
     * Récupère toutes les configurations publiques
     * GET /api/public/configurations
     * 
     * Exclut automatiquement la clé "numero_ordre_immatriculation"
     */
    @GetMapping
    public ResponseEntity<List<PublicConfigurationDTO>> getAllConfigurations() {
        List<PublicConfigurationDTO> configurations = configurationService.getAllPublicConfigurations();
        return ResponseEntity.ok(configurations);
    }
}
