package com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Controller;

import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.DTO.SystemeAdhesionCreateDTO;
import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.DTO.SystemeAdhesionDTO;
import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.DTO.SystemeAdhesionUpdateDTO;
import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Service.AuthenticationHelper;
import com.example.gestionmutuelles.Mutuelle.SystemeAdhesion.Service.SystemeAdhesionService;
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
 * Contrôleur REST pour la gestion des systèmes d'adhésion
 * Endpoints protégés (nécessite authentification)
 * Utilise le token JWT pour identifier automatiquement la mutuelle de
 * l'utilisateur
 */
@RestController
@RequestMapping("/api/v1/mutuelles/systemes-adhesion")
public class SystemeAdhesionController {

    private final SystemeAdhesionService systemeAdhesionService;
    private final AuthenticationHelper authHelper;

    public SystemeAdhesionController(SystemeAdhesionService systemeAdhesionService,
            AuthenticationHelper authHelper) {
        this.systemeAdhesionService = systemeAdhesionService;
        this.authHelper = authHelper;
    }

    /**
     * Créer un nouveau système d'adhésion
     * POST /api/v1/mutuelles/systemes-adhesion
     * Utilise l'ID de la mutuelle extraite du token JWT
     */
    @PostMapping
    public ResponseEntity<SystemeAdhesionDTO> creerSystemeAdhesion(
            @Valid @RequestBody SystemeAdhesionCreateDTO dto) {

        // Récupérer et valider que l'utilisateur est lié à une mutuelle
        UUID mutuelleId = authHelper.requireMutuelleId();

        dto.setMutuelleId(mutuelleId);
        SystemeAdhesionDTO created = systemeAdhesionService.creerSystemeAdhesion(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);

    }

    /**
     * Lister tous les systèmes d'adhésion de la mutuelle de l'utilisateur connecté
     * GET /api/v1/mutuelles/systemes-adhesion?page=0&size=10&statut=ACTIF
     * Utilise l'ID de la mutuelle extraite du token JWT
     * 
     * @param statut Filtre optionnel par statut (ACTIF ou INACTIF)
     */
    @GetMapping
    public ResponseEntity<Page<SystemeAdhesionDTO>> listerSystemesAdhesion(
            @PageableDefault(size = 10, sort = "code", direction = Sort.Direction.ASC) Pageable pageable,
            @RequestParam(value = "statut", required = false) String statut) {

        // Récupérer et valider que l'utilisateur est lié à une mutuelle
        UUID mutuelleId = authHelper.requireMutuelleId();

        Page<SystemeAdhesionDTO> systemes = systemeAdhesionService.listerSystemesParMutuelle(mutuelleId, statut,
                pageable);
        return ResponseEntity.ok(systemes);
    }

    /**
     * Récupérer un système d'adhésion par son ID
     * GET /api/v1/mutuelles/systemes-adhesion/{id}
     * Vérifie que le système appartient à la mutuelle de l'utilisateur
     */
    @GetMapping("/{id}")
    public ResponseEntity<SystemeAdhesionDTO> getSystemeAdhesion(
            @PathVariable UUID id) {

        // Récupérer et valider que l'utilisateur est lié à une mutuelle
        UUID mutuelleId = authHelper.requireMutuelleId();

        SystemeAdhesionDTO systeme = systemeAdhesionService.getSystemeAdhesionById(id);

        // Vérifier que le système appartient bien à la mutuelle de l'utilisateur
        if (!systeme.getMutuelleId().equals(mutuelleId)) {
            throw new ResourceNotFoundException("Système d'adhésion non trouvé ou accès refusé");
        }

        return ResponseEntity.ok(systeme);
    }

    /**
     * Mettre à jour un système d'adhésion
     * PUT /api/v1/mutuelles/systemes-adhesion/{id}
     * Vérifie que le système appartient à la mutuelle de l'utilisateur
     */
    @PutMapping("/{id}")
    public ResponseEntity<SystemeAdhesionDTO> mettreAJourSystemeAdhesion(
            @PathVariable UUID id,
            @Valid @RequestBody SystemeAdhesionUpdateDTO dto) {

        // Récupérer et valider que l'utilisateur est lié à une mutuelle
        UUID mutuelleId = authHelper.requireMutuelleId();

        SystemeAdhesionDTO existant = systemeAdhesionService.getSystemeAdhesionById(id);

        // Vérifier que le système appartient bien à la mutuelle de l'utilisateur
        if (!existant.getMutuelleId().equals(mutuelleId)) {
            throw new ResourceNotFoundException("Système d'adhésion non trouvé ou accès refusé");
        }

        SystemeAdhesionDTO updated = systemeAdhesionService.mettreAJourSystemeAdhesion(id, dto);
        return ResponseEntity.ok(updated);
    }

    /**
     * Désactiver un système d'adhésion (mise à jour du statut à INACTIF)
     * PUT /api/v1/mutuelles/systemes-adhesion/{id}/desactivate
     * Vérifie que le système appartient à la mutuelle de l'utilisateur
     */
    @PutMapping("/{id}/desactivate")
    public ResponseEntity<Void> desactiverSystemeAdhesion(
            @PathVariable UUID id) {

        // Récupérer et valider que l'utilisateur est lié à une mutuelle
        UUID mutuelleId = authHelper.requireMutuelleId();

        // Vérifier que le système appartient bien à la mutuelle de l'utilisateur
        SystemeAdhesionDTO existant = systemeAdhesionService.getSystemeAdhesionById(id);
        if (!existant.getMutuelleId().equals(mutuelleId)) {
            throw new ResourceNotFoundException("Système d'adhésion non trouvé ou accès refusé");
        }

        systemeAdhesionService.supprimerSystemeAdhesion(id);
        return ResponseEntity.noContent().build();
    }
}
