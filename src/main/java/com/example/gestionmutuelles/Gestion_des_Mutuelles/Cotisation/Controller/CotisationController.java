package com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.Controller;

import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.Service.CotisationService;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.dto.CotisationBatchRequest;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.dto.CotisationBatchResponse;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.dto.CotisationCreateDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.dto.CotisationDTO;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.Cotisation.dto.CotisationParrainBatchRequest;
import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Service.AuthenticationHelper;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController("mutuelleCotisationController")
@RequestMapping("/api/v1/mutuelles/cotisations")
// @PreAuthorize("hasAnyRole('GESTIONNAIRE_MUTUELLE')")
public class CotisationController {

    @Autowired
    private CotisationService cotisationService;

    @Autowired
    private AuthenticationHelper authHelper;

    @PostMapping
    public ResponseEntity<CotisationDTO> creerCotisation(@Valid @RequestBody CotisationCreateDTO dto) {
        UUID mutuelleId = authHelper.requireMutuelleId();
        CotisationDTO created = cotisationService.creerCotisation(mutuelleId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Créer plusieurs cotisations en batch
     * 
     * @param request Liste des cotisations à créer
     * @return Réponse avec cotisations créées et erreurs
     */
    @PostMapping("/batch")
    public ResponseEntity<CotisationBatchResponse> creerCotisationsBatch(
            @Valid @RequestBody CotisationBatchRequest request) {
        UUID mutuelleId = authHelper.requireMutuelleId();
        CotisationBatchResponse response = cotisationService.creerCotisationsBatch(mutuelleId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Créer plusieurs cotisations payées par des parrains en batch
     * 
     * @param request Liste des cotisations parrain à créer
     * @return Réponse avec cotisations créées et erreurs
     */
    @PostMapping("/parrain/batch")
    public ResponseEntity<CotisationBatchResponse> creerCotisationsParrainBatch(
            @Valid @RequestBody CotisationParrainBatchRequest request) {
        UUID mutuelleId = authHelper.requireMutuelleId();
        CotisationBatchResponse response = cotisationService.creerCotisationsParrainBatch(mutuelleId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<CotisationDTO>> listerCotisations(
            @RequestParam(required = false) Integer annee,
            @RequestParam(required = false) UUID adherentId,
            @RequestParam(required = false) UUID personneAChargeId,
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) Boolean avecParrain,
            @RequestParam(required = false) UUID parrainId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "annee,desc") String[] sort) {
        UUID mutuelleId = authHelper.requireMutuelleId();

        // Construire le tri
        Sort.Direction direction = sort.length > 1 && sort[1].equalsIgnoreCase("asc")
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));

        Page<CotisationDTO> cotisations = cotisationService.listerCotisations(
                mutuelleId, annee, adherentId, personneAChargeId, statut, avecParrain, parrainId, pageable);
        return ResponseEntity.ok(cotisations);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CotisationDTO> getCotisation(@PathVariable UUID id) {
        UUID mutuelleId = authHelper.requireMutuelleId();
        CotisationDTO cotisation = cotisationService.getCotisationById(mutuelleId, id);
        return ResponseEntity.ok(cotisation);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerCotisation(@PathVariable UUID id) {
        UUID mutuelleId = authHelper.requireMutuelleId();
        cotisationService.supprimerCotisation(mutuelleId, id);
        return ResponseEntity.noContent().build();
    }
}
