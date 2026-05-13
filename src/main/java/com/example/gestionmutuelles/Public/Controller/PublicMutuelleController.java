package com.example.gestionmutuelles.Public.Controller;

import com.example.gestionmutuelles.Enum.TypeMutuelle;
import com.example.gestionmutuelles.Public.DTO.PublicMutuelleDTO;
import com.example.gestionmutuelles.Public.Service.PublicMutuelleService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Controller PUBLIC pour l'accès aux informations des mutuelles
 * Ces endpoints sont accessibles SANS authentification
 * Préfixe: /api/public/mutuelles
 */
@RestController
@RequestMapping("/api/public/mutuelles")
public class PublicMutuelleController {

    private final PublicMutuelleService publicMutuelleService;

    public PublicMutuelleController(PublicMutuelleService publicMutuelleService) {
        this.publicMutuelleService = publicMutuelleService;
    }

    /**
     * 1. Récupérer toutes les mutuelles avec pagination et filtres
     * GET /api/public/mutuelles
     * Filtres disponibles: unionId, federationId, regionId, provinceId, communeId,
     * type, agreee, nom, structureAccompagnementId
     */
    @GetMapping
    public ResponseEntity<Page<PublicMutuelleDTO>> getAllMutuelles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) UUID unionId,
            @RequestParam(required = false) UUID federationId,
            @RequestParam(required = false) UUID regionId,
            @RequestParam(required = false) UUID provinceId,
            @RequestParam(required = false) UUID communeId,
            @RequestParam(required = false) TypeMutuelle type,
            @RequestParam(required = false) Boolean agreee,
            @RequestParam(required = false) String nom,
            @RequestParam(required = false) UUID structureAccompagnementId) {

        Page<PublicMutuelleDTO> mutuelles = publicMutuelleService.getAllMutuelles(
                page, size, unionId, federationId, regionId, provinceId, communeId,
                type, agreee, nom, structureAccompagnementId);
        return ResponseEntity.ok(mutuelles);
    }

    /**
     * 2. Récupérer les détails d'une mutuelle par ID
     * GET /api/public/mutuelles/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<PublicMutuelleDTO> getMutuelleById(@PathVariable UUID id) {
        PublicMutuelleDTO mutuelle = publicMutuelleService.getMutuelleById(id);
        return ResponseEntity.ok(mutuelle);
    }

    /**
     * 3. Obtenir le nombre total de mutuelles actives
     * GET /api/public/mutuelles/stats/total
     */
    @GetMapping("/stats/total")
    public ResponseEntity<Long> getTotalMutuellesActives() {
        long total = publicMutuelleService.getTotalMutuellesActives();
        return ResponseEntity.ok(total);
    }
}
