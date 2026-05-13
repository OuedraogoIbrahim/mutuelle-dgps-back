package com.example.gestionmutuelles.centre_sante;

import com.example.gestionmutuelles.Enum.StatutCentreSante;
import com.example.gestionmutuelles.Enum.TypeCentreSante;
import com.example.gestionmutuelles.centre_sante.dto.CentreSanteRequest;
import com.example.gestionmutuelles.centre_sante.dto.CentreSanteResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/centres-sante")
public class CentreSanteController {

    private final CentreSanteService centreSanteService;

    public CentreSanteController(CentreSanteService centreSanteService) {
        this.centreSanteService = centreSanteService;
    }

    // Créer un centre de santé
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_DGPS')")
    public ResponseEntity<CentreSanteResponse> createCentreSante(@Valid @RequestBody CentreSanteRequest request) {
        CentreSanteResponse response = centreSanteService.createCentreSante(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Récupérer tous les centres de santé avec filtres optionnels
    @GetMapping
    public ResponseEntity<Page<CentreSanteResponse>> getAllCentresSante(
            @RequestParam(required = false) TypeCentreSante type,
            @RequestParam(required = false) StatutCentreSante statut,
            @RequestParam(required = false) UUID regionId,
            @RequestParam(required = false) String nom,
            @PageableDefault(size = 20, sort = "nom", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<CentreSanteResponse> page = centreSanteService.searchCentresSante(type, statut, regionId, nom, pageable);
        return ResponseEntity.ok(page);
    }

    // Récupérer un centre de santé par ID
    @GetMapping("/{id}")
    public ResponseEntity<CentreSanteResponse> getCentreSanteById(@PathVariable UUID id) {
        CentreSanteResponse response = centreSanteService.getCentreSanteById(id);
        return ResponseEntity.ok(response);
    }

    // Mettre à jour un centre de santé
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_DGPS')")
    public ResponseEntity<CentreSanteResponse> updateCentreSante(
            @PathVariable UUID id,
            @Valid @RequestBody CentreSanteRequest request) {
        CentreSanteResponse response = centreSanteService.updateCentreSante(id, request);
        return ResponseEntity.ok(response);
    }

    // Supprimer un centre de santé (soft delete)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_DGPS')")
    public ResponseEntity<Void> deleteCentreSante(@PathVariable UUID id) {
        centreSanteService.deleteCentreSante(id);
        return ResponseEntity.noContent().build();
    }
}
