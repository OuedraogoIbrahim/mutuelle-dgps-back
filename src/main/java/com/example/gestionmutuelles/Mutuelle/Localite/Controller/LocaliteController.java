package com.example.gestionmutuelles.Mutuelle.Localite.Controller;

import com.example.gestionmutuelles.Mutuelle.Localite.DTO.LocaliteCreateDTO;
import com.example.gestionmutuelles.Mutuelle.Localite.DTO.LocaliteDTO;
import com.example.gestionmutuelles.Mutuelle.Localite.DTO.LocaliteUpdateDTO;
import com.example.gestionmutuelles.Mutuelle.Localite.Service.LocaliteService;
import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Service.AuthenticationHelper;
import com.example.gestionmutuelles.exception.ResourceNotFoundException;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Contrôleur REST pour la gestion des localités
 * Routes réservées aux utilisateurs liés à une mutuelle
 */
@RestController("mutuelleLocaliteController")
@RequestMapping("/api/v1/mutuelles/localites")
public class LocaliteController {

    private final LocaliteService localiteService;
    private final AuthenticationHelper authHelper;

    public LocaliteController(LocaliteService localiteService, AuthenticationHelper authHelper) {
        this.localiteService = localiteService;
        this.authHelper = authHelper;
    }

    /**
     * Créer une nouvelle localité
     * POST /api/v1/mutuelles/localites
     */
    @PostMapping
    public ResponseEntity<LocaliteDTO> creerLocalite(@Valid @RequestBody LocaliteCreateDTO dto) {

        // Récupérer et valider que l'utilisateur est lié à une mutuelle
        UUID mutuelleId = authHelper.requireMutuelleId();

        dto.setMutuelleId(mutuelleId);
        LocaliteDTO created = localiteService.creerLocalite(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Lister toutes les localités de la mutuelle de l'utilisateur
     * GET /api/v1/mutuelles/localites?page=0&size=10
     */
    @GetMapping
    public ResponseEntity<Page<LocaliteDTO>> listerLocalites(
            @PageableDefault(size = 10, sort = "code", direction = Sort.Direction.ASC) Pageable pageable) {

        // Récupérer et valider que l'utilisateur est lié à une mutuelle
        UUID mutuelleId = authHelper.requireMutuelleId();

        Page<LocaliteDTO> localites = localiteService.listerLocalitesParMutuelle(mutuelleId, pageable);
        return ResponseEntity.ok(localites);
    }

    /**
     * Récupérer une localité par son ID
     * GET /api/v1/mutuelles/localites/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<LocaliteDTO> getLocalite(@PathVariable UUID id) {

        // Récupérer et valider que l'utilisateur est lié à une mutuelle
        UUID mutuelleId = authHelper.requireMutuelleId();

        LocaliteDTO localite = localiteService.getLocaliteById(id);

        // Vérifier que la localité appartient bien à la mutuelle de l'utilisateur
        if (!localite.getMutuelleId().equals(mutuelleId)) {
            throw new ResourceNotFoundException("Localité non trouvée ou accès refusé");
        }

        return ResponseEntity.ok(localite);
    }

    /**
     * Mettre à jour une localité
     * PUT /api/v1/mutuelles/localites/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<LocaliteDTO> mettreAJourLocalite(
            @PathVariable UUID id,
            @Valid @RequestBody LocaliteUpdateDTO dto) {

        // Récupérer et valider que l'utilisateur est lié à une mutuelle
        UUID mutuelleId = authHelper.requireMutuelleId();

        LocaliteDTO existante = localiteService.getLocaliteById(id);

        // Vérifier que la localité appartient bien à la mutuelle de l'utilisateur
        if (!existante.getMutuelleId().equals(mutuelleId)) {
            throw new ResourceNotFoundException("Localité non trouvée ou accès refusé");
        }

        LocaliteDTO updated = localiteService.mettreAJourLocalite(id, dto);
        return ResponseEntity.ok(updated);
    }

    /**
     * Supprimer une localité
     * DELETE /api/v1/mutuelles/localites/{id}
     * Vérifie qu'aucun adhérent ou personne à charge n'est lié avant de supprimer
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerLocalite(@PathVariable UUID id) {

        // Récupérer et valider que l'utilisateur est lié à une mutuelle
        UUID mutuelleId = authHelper.requireMutuelleId();

        LocaliteDTO existante = localiteService.getLocaliteById(id);

        // Vérifier que la localité appartient bien à la mutuelle de l'utilisateur
        if (!existante.getMutuelleId().equals(mutuelleId)) {
            throw new ResourceNotFoundException("Localité non trouvée ou accès refusé");
        }

        localiteService.supprimerLocalite(id);
        return ResponseEntity.noContent().build();
    }
}
